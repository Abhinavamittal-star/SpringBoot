package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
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

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public Optional<DeveloperResponseDTO> getDeveloperById(Long developerId) {
        return developerRepository.findById(developerId).map(this::toResponse);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return developerRepository.getDeveloperBySkill(skill.trim()).stream()
                .map(this::toResponse)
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
        applyRequest(developer, request);
        normalizeContactDetails(developer);
        ensureContactDetailsAreAvailable(developer, null);
        return toResponse(developerRepository.save(developer));
    }

    @Override
    @Transactional
    public Optional<DeveloperResponseDTO> replaceDeveloper(
            Long developerId,
            CreateDeveloperRequestDTO request) {
        Optional<Developer> existing = developerRepository.findById(developerId);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        if (request == null) {
            throw badRequest("Developer request body is required");
        }
        validateRequest(request);

        Developer developer = existing.get();
        applyRequest(developer, request);
        normalizeContactDetails(developer);
        ensureContactDetailsAreAvailable(developer, developerId);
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
        applyPatch(developer, request);
        normalizeContactDetails(developer);
        validate(developer);
        ensureContactDetailsAreAvailable(developer, developerId);
        return Optional.of(toResponse(developerRepository.save(developer)));
    }

    private void applyRequest(Developer developer, CreateDeveloperRequestDTO request) {
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedinUrl());
        developer.setSkills(resolveSkills(request.getSkills()));
    }

    private void applyPatch(Developer developer, DeveloperPatchRequestDTO request) {
        if (request.hasField("name")) {
            developer.setName(request.getName());
        }
        if (request.hasField("email")) {
            developer.setEmail(request.getEmail());
        }
        if (request.hasField("phoneNumber")) {
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.hasField("bio")) {
            developer.setBio(request.getBio());
        }
        if (request.hasField("yearsOfExperience")) {
            if (request.getYearsOfExperience() == null) {
                throw badRequest("yearsOfExperience cannot be null");
            }
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.hasField("githubUrl")) {
            developer.setGitHubURL(request.getGithubUrl());
        }
        if (request.hasField("linkedinUrl")) {
            developer.setLinkedInURL(request.getLinkedinUrl());
        }
        if (request.hasField("skills")) {
            validateSkillNames(request.getSkills());
            developer.setSkills(resolveSkills(request.getSkills()));
        }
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
        return DeveloperResponseDTO.from(developer, activeProjectCount);
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
