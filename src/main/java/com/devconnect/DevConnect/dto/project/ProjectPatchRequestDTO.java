package com.devconnect.DevConnect.dto.project;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProjectPatchRequestDTO {
    private final Set<String> providedFields = new HashSet<>();
    private String projectTitle;
    private String description;
    private List<String> skills;
    private Long ownerId;
    private String githubUrl;
    private List<Long> members;

    public boolean hasField(String field) {
        return providedFields.contains(field);
    }

    public boolean isEmpty() {
        return providedFields.isEmpty();
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        providedFields.add("projectTitle");
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        providedFields.add("description");
        this.description = description;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        providedFields.add("skills");
        this.skills = skills == null ? null : new ArrayList<>(skills);
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        providedFields.add("ownerId");
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        providedFields.add("githubUrl");
        this.githubUrl = githubUrl;
    }

    public List<Long> getMembers() {
        return members;
    }

    public void setMembers(List<Long> members) {
        providedFields.add("members");
        this.members = members == null ? null : new ArrayList<>(members);
    }
}
