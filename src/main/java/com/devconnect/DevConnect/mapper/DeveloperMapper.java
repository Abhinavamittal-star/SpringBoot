package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperReplaceRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public final class DeveloperMapper {
    private DeveloperMapper() {
    }

    public static Developer toNewEntity(CreateDeveloperRequestDTO request) {
        Developer developer = new Developer();
        replace(developer, request);
        return developer;
    }

    public static void replace(Developer developer, CreateDeveloperRequestDTO request) {
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedinUrl());
    }

    public static void replace(Developer developer, DeveloperReplaceRequestDTO request) {
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedinUrl());
    }

    public static void patch(Developer developer, DeveloperPatchRequestDTO request) {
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
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.hasField("githubUrl")) {
            developer.setGitHubURL(request.getGithubUrl());
        }
        if (request.hasField("linkedinUrl")) {
            developer.setLinkedInURL(request.getLinkedinUrl());
        }
    }

    public static DeveloperResponseDTO toResponse(Developer developer, long activeProjectCount) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGitHubURL());
        response.setLinkedinUrl(developer.getLinkedInURL());
        response.setSkills(skillNames(developer));
        response.setActiveProjectCount(Math.toIntExact(activeProjectCount));
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public static DeveloperSummaryDTO toSummary(Developer developer) {
        return new DeveloperSummaryDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getYearsOfExperience(),
                skillNames(developer)
        );
    }

    private static List<String> skillNames(Developer developer) {
        return developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream().map(Skill::getName).sorted().toList();
    }
}
