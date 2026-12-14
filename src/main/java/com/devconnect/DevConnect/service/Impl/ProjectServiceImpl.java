package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectSummaryDTO> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectMapper::toSummary).toList();
    }

    @Override
    public Optional<ProjectResponse> getProjectById(Long id) {
        return projectRepository.findById(id).map(ProjectMapper::toResponse);
    }

    @Override
    public List<ProjectSummaryDTO> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findDistinctBySkill(skill.trim()).stream()
                .map(ProjectMapper::toSummary)
                .toList();
    }

    @Override
    public Optional<List<ProjectSummaryDTO>> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            return Optional.empty();
        }
        List<ProjectSummaryDTO> projects = projectRepository.findForDeveloper(developerId).stream()
                .map(ProjectMapper::toSummary)
                .toList();
        return Optional.of(projects);
    }

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequestDTO request) {
        if (request == null) {
            throw badRequest("Project request body is required");
        }
        validateCreateRequest(request);

        Developer owner = findDeveloper(request.getOwnerId());
        ensureTitleAvailable(owner.getDeveloperId(), request.getProjectTitle(), null);

        Project project = ProjectMapper.toNewEntity(request);
        project.setOwner(owner);
        project.setTechStack(resolveSkills(request.getSkills()));
        project.setMembers(resolveMembers(project, request.getMembers()));
        return ProjectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    @Transactional
    public Optional<ProjectResponse> replaceProject(Long id, ReplaceProjectRequestDTO request) {
        Optional<Project> existing = projectRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        if (request == null) {
            throw badRequest("Project request body is required");
        }
        validateReplaceRequest(request);

        Project project = existing.get();
        ensureTitleAvailable(
                project.getOwner().getDeveloperId(),
                request.getProjectTitle(),
                project.getProjectId());
        ProjectMapper.replace(project, request);
        project.setTechStack(resolveSkills(request.getSkills()));
        project.setMembers(resolveMembers(project, request.getMembers()));
        return Optional.of(ProjectMapper.toResponse(projectRepository.save(project)));
    }

    @Override
    @Transactional
    public Optional<ProjectResponse> patchProject(Long id, ProjectPatchRequestDTO request) {
        Optional<Project> existing = projectRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        if (request == null || request.isEmpty()) {
            throw badRequest("PATCH request must include at least one field");
        }

        Project project = existing.get();
        if (request.hasField("projectTitle")) {
            validateTitle(request.getProjectTitle());
            ensureTitleAvailable(
                    project.getOwner().getDeveloperId(),
                    request.getProjectTitle(),
                    project.getProjectId());
        }
        if (request.hasField("description")) {
            validateDescription(request.getDescription());
        }
        if (request.hasField("githubUrl")) {
            validateGithubUrl(request.getGithubUrl());
        }
        if (request.hasField("skills")) {
            validateSkills(request.getSkills());
        }
        if (request.hasField("members")) {
            validateMembers(request.getMembers());
        }

        ProjectMapper.patch(project, request);
        if (request.hasField("skills")) {
            project.setTechStack(resolveSkills(request.getSkills()));
        }
        if (request.hasField("members")) {
            project.setMembers(resolveMembers(project, request.getMembers()));
        }
        return Optional.of(ProjectMapper.toResponse(projectRepository.save(project)));
    }

    private void validateCreateRequest(CreateProjectRequestDTO request) {
        validateTitle(request.getProjectTitle());
        validateDescription(request.getDescription());
        validateSkills(request.getSkills());
        validateGithubUrl(request.getGithubUrl());
        validateMembers(request.getMembers());
    }

    private void validateReplaceRequest(ReplaceProjectRequestDTO request) {
        validateTitle(request.getProjectTitle());
        validateDescription(request.getDescription());
        validateSkills(request.getSkills());
        validateGithubUrl(request.getGithubUrl());
        validateMembers(request.getMembers());
    }

    private Developer findDeveloper(Long developerId) {
        if (developerId == null || developerId <= 0) {
            throw badRequest("ownerId must be a positive value");
        }
        return developerRepository.findById(developerId)
                .orElseThrow(() -> badRequest("Developer " + developerId + " does not exist"));
    }

    private List<ProjectMember> resolveMembers(Project project, List<Long> memberIds) {
        if (project.getOwner() == null) {
            throw badRequest("ownerId is required");
        }
        Set<Long> uniqueIds = new LinkedHashSet<>();
        if (memberIds != null) {
            uniqueIds.addAll(memberIds);
        }
        uniqueIds.remove(project.getOwner().getDeveloperId());
        Map<Long, Developer> developersById = developerRepository.findAllById(uniqueIds).stream()
                .collect(Collectors.toMap(Developer::getDeveloperId, Function.identity()));
        if (developersById.size() != uniqueIds.size()) {
            throw badRequest("One or more member IDs do not identify an existing developer");
        }

        List<ProjectMember> members = new ArrayList<>();
        members.add(new ProjectMember(project.getOwner(), project, ProjectMemberRole.OWNER));
        for (Long developerId : uniqueIds) {
            members.add(new ProjectMember(
                    developersById.get(developerId), project, ProjectMemberRole.CONTRIBUTOR));
        }
        Map<Long, ProjectMember> existingMembers = project.getMembers().stream()
                .collect(Collectors.toMap(
                        member -> member.getDeveloper().getDeveloperId(),
                        Function.identity()));
        return members.stream().map(member -> {
            ProjectMember existingMember =
                    existingMembers.get(member.getDeveloper().getDeveloperId());
            if (existingMember == null) {
                return member;
            }
            existingMember.setRole(member.getRole());
            return existingMember;
        }).toList();
    }

    private List<Skill> resolveSkills(List<String> skillNames) {
        if (skillNames == null || skillNames.isEmpty()) {
            return List.of();
        }
        Map<String, Skill> skillsByNormalizedName = new LinkedHashMap<>();
        for (String name : skillNames) {
            String normalizedName = name.trim();
            String key = normalizedName.toLowerCase(Locale.ROOT);
            Skill skill = skillsByNormalizedName.computeIfAbsent(key, ignored ->
                    skillRepository.findByNameIgnoreCase(normalizedName)
                            .orElseGet(() -> skillRepository.save(new Skill(normalizedName, "General"))));
            skillsByNormalizedName.put(key, skill);
        }
        return List.copyOf(skillsByNormalizedName.values());
    }

    private void ensureTitleAvailable(Long ownerId, String title, Long excludedProjectId) {
        boolean duplicate = excludedProjectId == null
                ? projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(ownerId, title)
                : projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                        ownerId, title, excludedProjectId);
        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This owner already has a project titled '" + title + "'");
        }
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank() || title.length() > 150) {
            throw badRequest("Project title is required and must not exceed 150 characters");
        }
    }

    private void validateDescription(String description) {
        if (description != null && description.length() > 2000) {
            throw badRequest("Description must not exceed 2000 characters");
        }
    }

    private void validateSkills(List<String> skills) {
        if (skills != null && (skills.size() > 50 || skills.stream()
                .anyMatch(skill -> skill == null || skill.isBlank() || skill.length() > 100))) {
            throw badRequest("Skills must contain at most 50 non-blank values of at most 100 characters");
        }
    }

    private void validateMembers(List<Long> members) {
        if (members != null && (members.size() > 100 || members.stream()
                .anyMatch(id -> id == null || id <= 0))) {
            throw badRequest("Member IDs must be positive values and at most 100");
        }
    }

    private void validateGithubUrl(String githubUrl) {
        if (githubUrl != null && !githubUrl.isBlank()
                && !githubUrl.matches("^https?://[^\\s]+$")) {
            throw badRequest("GitHub URL must be a valid HTTP or HTTPS URL");
        }
        if (githubUrl != null && githubUrl.length() > 2048) {
            throw badRequest("GitHub URL must not exceed 2048 characters");
        }
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
