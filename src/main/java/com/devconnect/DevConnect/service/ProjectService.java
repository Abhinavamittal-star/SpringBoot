package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;

import java.util.List;
import java.util.Optional;

public interface ProjectService {
    List<ProjectResponse> getAllProjects();

    Optional<ProjectResponse> getProjectById(Long id);

    List<ProjectResponse> getProjectsBySkill(String skill);

    Optional<List<ProjectResponse>> getProjectsByDeveloperId(Long developerId);

    ProjectResponse createProject(ProjectRequest request);

    Optional<ProjectResponse> replaceProject(Long id, ProjectRequest request);

    Optional<ProjectResponse> patchProject(Long id, ProjectPatchRequestDTO request);
}
