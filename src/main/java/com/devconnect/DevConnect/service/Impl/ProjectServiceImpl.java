package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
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
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream().map(ProjectResponse::fromEntity).toList();
    }

    @Override
    public Optional<ProjectResponse> getProjectById(Long id) {
        return projectRepository.findById(id).map(ProjectResponse::fromEntity);
    }

    @Override
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return projectRepository.findDistinctBySkill(skill.trim()).stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Override
    public Optional<List<ProjectResponse>> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            return Optional.empty();
        }
        List<ProjectResponse> projects = projectRepository.findForDeveloper(developerId).stream()
                .map(ProjectResponse::fromEntity)
                .toList();
        return Optional.of(projects);
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {
        if (request == null) {
            throw badRequest("Project request body is required");
        }
        Project project = new Project();
        applyRequest(project, request);
        return ProjectResponse.fromEntity(projectRepository.save(project));
    }

    @Override
    @Transactional
    public Optional<ProjectResponse> replaceProject(Long id, ProjectRequest request) {
        Optional<Project> existing = projectRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        if (request == null) {
            throw badRequest("Project request body is required");
        }
        Project project = existing.get();
        applyRequest(project, request);
        return Optional.of(ProjectResponse.fromEntity(projectRepository.save(project)));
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
        applyPatch(project, request);
        return Optional.of(ProjectResponse.fromEntity(projectRepository.save(project)));
    }

    private void applyRequest(Project project, ProjectRequest request) {
        validateTitle(request.getProjectTitle());
        validateDescription(request.getDescription());
        validateSkills(request.getSkills());
        validateGithubUrl(request.getGithubUrl());
        project.setProjectTitle(request.getProjectTitle().trim());
        project.setDescription(request.getDescription());
        project.setTechStack(resolveSkills(request.getSkills()));
        project.setOwner(findDeveloper(request.getOwnerId()));
        project.setGithubUrl(request.getGithubUrl());
        project.setMembers(resolveMembers(project, request.getMembers()));
    }

    private void applyPatch(Project project, ProjectPatchRequestDTO request) {
        if (request.hasField("projectTitle")) {
            validateTitle(request.getProjectTitle());
            project.setProjectTitle(request.getProjectTitle().trim());
        }
        if (request.hasField("description")) {
            validateDescription(request.getDescription());
            project.setDescription(request.getDescription());
        }
        if (request.hasField("skills")) {
            validateSkills(request.getSkills());
            project.setTechStack(resolveSkills(request.getSkills()));
        }
        if (request.hasField("ownerId")) {
            if (request.getOwnerId() == null) {
                throw badRequest("ownerId cannot be null");
            }
            List<Long> existingMembers = project.getMembers().stream()
                    .filter(member -> member.getRole() != ProjectMemberRole.OWNER)
                    .map(member -> member.getDeveloper().getDeveloperId())
                    .toList();
            project.setOwner(findDeveloper(request.getOwnerId()));
            project.setMembers(resolveMembers(project, existingMembers));
        }
        if (request.hasField("githubUrl")) {
            validateGithubUrl(request.getGithubUrl());
            project.setGithubUrl(request.getGithubUrl());
        }
        if (request.hasField("members")) {
            project.setMembers(resolveMembers(project, request.getMembers()));
        }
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
            if (memberIds.stream().anyMatch(id -> id == null || id <= 0)) {
                throw badRequest("Member IDs must be positive values");
            }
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
