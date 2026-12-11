package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;

import java.time.LocalDateTime;

public class ProjectMemberResponseDTO {
    private Long developerId;
    private ProjectMemberRole role;
    private LocalDateTime joinedAt;

    public ProjectMemberResponseDTO() {}

    public static ProjectMemberResponseDTO from(ProjectMember member) {
        ProjectMemberResponseDTO response = new ProjectMemberResponseDTO();
        response.setDeveloperId(member.getDeveloper().getDeveloperId());
        response.setRole(member.getRole());
        response.setJoinedAt(member.getJoinedAt());
        return response;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

    public ProjectMemberRole getRole() {
        return role;
    }

    public void setRole(ProjectMemberRole role) {
        this.role = role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}
