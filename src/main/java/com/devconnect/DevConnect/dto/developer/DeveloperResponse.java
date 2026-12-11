package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Developer single-object and list endpoints.
 * Uses bounded summary DTOs for skills and owned projects to prevent recursive graphs.
 */
public class DeveloperResponse {

    private Long developerId;
    private String name;
    private String email;
    private String phoneNumber;
    private String bio;
    private String linkedInUrl;
    private String githubUrl;
    private List<SkillSummaryDTO> skills;
    private List<ProjectSummaryDTO> ownedProjects;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeveloperResponse() {}

    public Long getDeveloperId() {
        return developerId;
    }

    public void setDeveloperId(Long developerId) {
        this.developerId = developerId;
    }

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

    public String getLinkedInUrl() {
        return linkedInUrl;
    }

    public void setLinkedInUrl(String linkedInUrl) {
        this.linkedInUrl = linkedInUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<SkillSummaryDTO> getSkills() {
        return skills;
    }

    public void setSkills(List<SkillSummaryDTO> skills) {
        this.skills = skills;
    }

    public List<ProjectSummaryDTO> getOwnedProjects() {
        return ownedProjects;
    }

    public void setOwnedProjects(List<ProjectSummaryDTO> ownedProjects) {
        this.ownedProjects = ownedProjects;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
