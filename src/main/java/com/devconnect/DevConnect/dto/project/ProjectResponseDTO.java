package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for Project single-object and list endpoints.
 * Uses bounded summary DTOs for owner, techStack, and members to prevent recursive graphs.
 */
public class ProjectResponseDTO {

    private Long projectId;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private DeveloperSummaryDTO owner;
    private List<SkillSummaryDTO> techStack;
    private List<ProjectMemberSummaryDTO> members;
    private LocalDateTime createdAt;

    public ProjectResponseDTO() {}

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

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

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public void setOwner(DeveloperSummaryDTO owner) {
        this.owner = owner;
    }

    public List<SkillSummaryDTO> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<SkillSummaryDTO> techStack) {
        this.techStack = techStack;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
    }

    public void setMembers(List<ProjectMemberSummaryDTO> members) {
        this.members = members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
