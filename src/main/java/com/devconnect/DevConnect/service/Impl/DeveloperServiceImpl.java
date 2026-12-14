package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperReplaceRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developerRepository;
    private final ProjectRepository projectRepository;
    private final SkillRepository skillRepository;
    private final Validator validator;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            ProjectRepository projectRepository,
            SkillRepository skillRepository,
            Validator validator) {
        this.developerRepository = developerRepository;
        this.projectRepository = projectRepository;
        this.skillRepository = skillRepository;
        this.validator = validator;
    }

    private void validateReplaceRequest(DeveloperReplaceRequestDTO request) {
        Set<ConstraintViolation<DeveloperReplaceRequestDTO>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw badRequest(violations.iterator().next().getMessage());
        }
    }

    @Override
    public List<DeveloperSummaryDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(DeveloperMapper::toSummary).toList();
    }

    @Override
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId).map(this::toResponse);
    }

    @Override
    public List<DeveloperSummaryDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(DeveloperMapper::toSummary)
                .toList();
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (request == null) {
            throw badRequest("Developer request body is required");
        }
        validateRequest(request);

        Developer developer = new Developer();
        DeveloperMapper.replace(developer, request);
        normalizeContactDetails(developer);
        ensureContactDetailsAreAvailable(developer, null);
        developer.setSkills(resolveSkills(request.getSkills()));
        return toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public Optional<DeveloperResponseDTO> replaceDeveloper(
            Long developerId,
            DeveloperReplaceRequestDTO request) {
        Optional<Developer> existing = developerRepository.findById(developerId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        if (request == null) {
            throw badRequest("Developer request body is required");
        }
        validateReplaceRequest(request);

        Developer developer = existing.get();
        DeveloperMapper.replace(developer, request);
        normalizeContactDetails(developer);
        ensureContactDetailsAreAvailable(developer, developerId);
        developer.setSkills(resolveSkills(request.getSkills()));
        return Optional.of(toResponse(developerRepository.save(developer)));
    }

    @Override
    @Transactional
    public Optional<DeveloperResponseDTO> patchDeveloper(
            Long developerId,
            DeveloperPatchRequestDTO request) {
        Optional<Developer> existing = developerRepository.findById(developerId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        if (request == null || request.isEmpty()) {
            throw badRequest("PATCH request must include at least one field");
        }

        Developer developer = existing.get();
        DeveloperMapper.patch(developer, request);
        normalizeContactDetails(developer);
        if (request.hasField("skills")) {
            validateSkillNames(request.getSkills());
            developer.setSkills(resolveSkills(request.getSkills()));
        }
        validate(developer);
        ensureContactDetailsAreAvailable(developer, developerId);
        return Optional.of(toResponse(developerRepository.save(developer)));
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

    private void validateRequest(CreateDeveloperRequestDTO request) {
        Set<ConstraintViolation<CreateDeveloperRequestDTO>> violations = validator.validate(request);
        if (!violations.isEmpty()) {
            throw badRequest(violations.iterator().next().getMessage());
        }
    }

    private void validate(Developer developer) {
        CreateDeveloperRequestDTO candidate = new CreateDeveloperRequestDTO();
        candidate.setName(developer.getName());
        candidate.setEmail(developer.getEmail());
        candidate.setPhoneNumber(developer.getPhoneNumber());
        candidate.setBio(developer.getBio());
        candidate.setYearsOfExperience(developer.getYearsOfExperience());
        candidate.setGithubUrl(developer.getGitHubURL());
        candidate.setLinkedinUrl(developer.getLinkedInURL());
        candidate.setSkills(developer.getSkills().stream().map(Skill::getName).toList());
        validateRequest(candidate);
    }

    private void validateSkillNames(List<String> skillNames) {
        CreateDeveloperRequestDTO candidate = new CreateDeveloperRequestDTO();
        candidate.setName("Valid name");
        candidate.setEmail("valid@example.test");
        candidate.setPhoneNumber("+15550000000");
        candidate.setBio("A valid bio description.");
        candidate.setYearsOfExperience(0.0);
        candidate.setSkills(skillNames);
        Set<ConstraintViolation<CreateDeveloperRequestDTO>> violations = validator.validate(candidate);
        violations.stream()
                .filter(violation -> violation.getPropertyPath().toString().equals("skills"))
                .findFirst()
                .ifPresent(violation -> {
                    throw badRequest(violation.getMessage());
                });
    }

    private void normalizeContactDetails(Developer developer) {
        if (developer.getEmail() != null) {
            developer.setEmail(developer.getEmail().trim().toLowerCase(Locale.ROOT));
        }
        if (developer.getPhoneNumber() != null) {
            developer.setPhoneNumber(developer.getPhoneNumber().trim());
        }
    }

    private void ensureContactDetailsAreAvailable(Developer developer, Long currentDeveloperId) {
        boolean duplicate = currentDeveloperId == null
                ? developerRepository.existsByEmailIgnoreCaseOrPhoneNumber(
                        developer.getEmail(), developer.getPhoneNumber())
                : developerRepository.existsDuplicateForOtherDeveloper(
                        currentDeveloperId, developer.getEmail(), developer.getPhoneNumber());
        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A developer with this email or phone number already exists");
        }
    }

    private DeveloperResponseDTO toResponse(Developer developer) {
        long activeProjectCount = projectRepository.countForDeveloper(developer.getDeveloperId());
        return DeveloperMapper.toResponse(developer, activeProjectCount);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
