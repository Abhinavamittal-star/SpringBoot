package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectPatchRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public final class ProjectMapper {
    private ProjectMapper() {
    }

    public static Project toNewEntity(CreateProjectRequestDTO request) {
        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        return project;
    }

    public static void replace(Project project, ReplaceProjectRequestDTO request) {
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
    }

    public static void patch(Project project, ProjectPatchRequestDTO request) {
        if (request.hasField("projectTitle")) {
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.hasField("description")) {
            project.setDescription(request.getDescription());
        }
        if (request.hasField("githubUrl")) {
            project.setGithubUrl(request.getGithubUrl());
        }
    }

    public static ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setSkills(skillNames(project));
        response.setOwnerId(project.getOwner().getDeveloperId());
        response.setGithubUrl(project.getGithubUrl());
        response.setMembers(project.getMembers().stream()
                .map(ProjectMapper::toMemberResponse)
                .toList());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        return response;
    }

    public static ProjectSummaryDTO toSummary(Project project) {
        return new ProjectSummaryDTO(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getOwner().getDeveloperId(),
                skillNames(project),
                project.getCreatedAt()
        );
    }

    private static ProjectMemberResponseDTO toMemberResponse(ProjectMember member) {
        ProjectMemberResponseDTO response = new ProjectMemberResponseDTO();
        response.setDeveloperId(member.getDeveloper().getDeveloperId());
        response.setRole(member.getRole());
        response.setJoinedAt(member.getJoinedAt());
        return response;
    }

    private static List<String> skillNames(Project project) {
        return project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream().map(Skill::getName).sorted().toList();
    }
}
