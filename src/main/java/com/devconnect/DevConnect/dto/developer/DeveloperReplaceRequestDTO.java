package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * PUT body: every client-editable developer field is replaced.
 * Generated IDs and timestamps are not accepted.
 */
public class DeveloperReplaceRequestDTO {
    @NotBlank(message = "Name is required and must not be blank")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Email is required and must not be blank")
    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+[1-9]\\d{6,14}$", message = "Phone number must be in E.164 format")
    private String phoneNumber;

    @NotBlank(message = "Bio is required")
    @Size(min = 10, max = 2000, message = "Bio must be between 10 and 2000 characters")
    private String bio;

    @NotNull(message = "Years of experience is required")
    @Min(value = 0, message = "Years of experience cannot be negative")
    @Max(value = 60, message = "Years of experience cannot exceed 60")
    private Double yearsOfExperience;

    @Pattern(regexp = "^$|^https?://[^\\s]+$", message = "GitHub URL must be a valid HTTP or HTTPS URL")
    @Size(max = 2048, message = "GitHub URL must not exceed 2048 characters")
    private String githubUrl;

    @Pattern(regexp = "^$|^https?://[^\\s]+$", message = "LinkedIn URL must be a valid HTTP or HTTPS URL")
    @Size(max = 2048, message = "LinkedIn URL must not exceed 2048 characters")
    private String linkedinUrl;

    @NotNull(message = "Skills are required for a full update; use [] for no skills")
    @Size(max = 50, message = "A developer can have at most 50 skills")
    private List<@NotBlank(message = "Skill names must not be blank")
            @Size(min = 1, max = 100, message = "Skill names must be at most 100 characters") String> skills;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(Double yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public void setLinkedinUrl(String linkedinUrl) {
        this.linkedinUrl = linkedinUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills == null ? null : new ArrayList<>(skills);
    }
}
