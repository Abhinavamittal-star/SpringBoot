package com.devconnect.DevConnect.dto.developer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DeveloperPatchRequestDTO {
    private final Set<String> providedFields = new HashSet<>();
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private Double yearsOfExperience;
    private String githubUrl;
    private String linkedinUrl;
    private List<String> skills;

    public boolean hasField(String field) {
        return providedFields.contains(field);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        providedFields.add("name");
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        providedFields.add("email");
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        providedFields.add("phoneNumber");
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        providedFields.add("bio");
        this.bio = bio;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        providedFields.add("yearsOfExperience");
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        providedFields.add("githubUrl");
        this.githubUrl = githubUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        providedFields.add("linkedinUrl");
        this.linkedinUrl = linkedinUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        providedFields.add("skills");
        this.skills = skills == null ? null : new ArrayList<>(skills);
    }

    public boolean isEmpty() {
        return providedFields.isEmpty();
    }
}
