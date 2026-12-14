package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperPatchRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperReplaceRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;

import java.util.List;
import java.util.Optional;

public interface DeveloperService {
    List<DeveloperSummaryDTO> getAllDevelopers();

    Optional<DeveloperResponseDTO> getDeveloperById(Long developerId);

    List<DeveloperSummaryDTO> getDevelopersBySkill(String skill);

    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);

    Optional<DeveloperResponseDTO> replaceDeveloper(Long developerId, DeveloperReplaceRequestDTO request);

    Optional<DeveloperResponseDTO> patchDeveloper(Long developerId, DeveloperPatchRequestDTO request);
}
