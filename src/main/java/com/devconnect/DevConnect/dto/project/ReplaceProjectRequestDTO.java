package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * PUT body: replaces every client-editable project field.
 * Owner is server-controlled and cannot be changed by an update.
 */
public class ReplaceProjectRequestDTO {
    @NotBlank(message = "Project title is required")
    @Size(max = 150, message = "Project title must not exceed 150 characters")
    private String projectTitle;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Skills are required for a full update; use [] for no skills")
    @Size(max = 50, message = "A project can require at most 50 skills")
    private List<@NotBlank @Size(max = 100) String> skills;

    @Pattern(regexp = "^$|^https?://[^\\s]+$", message = "GitHub URL must be a valid HTTP or HTTPS URL")
    @Size(max = 2048, message = "GitHub URL must not exceed 2048 characters")
    private String githubUrl;

    @NotNull(message = "Members are required for a full update; use [] for no contributors")
    @Size(max = 100, message = "A project can have at most 100 members")
    private List<@NotNull @Positive Long> members;

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills == null ? null : new ArrayList<>(skills);
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<Long> getMembers() {
        return members;
    }

    public void setMembers(List<Long> members) {
        this.members = members == null ? null : new ArrayList<>(members);
    }
}
