package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;

import java.util.List;
import java.util.Optional;

public interface ProjectService {
    List<ProjectSummaryDTO> getAllProjects();

    Optional<ProjectResponse> getProjectById(Long id);

    List<ProjectSummaryDTO> getProjectsBySkill(String skill);

    Optional<List<ProjectSummaryDTO>> getProjectsByDeveloperId(Long developerId);

    ProjectResponse createProject(CreateProjectRequestDTO request);

    Optional<ProjectResponse> replaceProject(Long id, ReplaceProjectRequestDTO request);

    Optional<ProjectResponse> patchProject(Long id, ProjectPatchRequestDTO request);
}
