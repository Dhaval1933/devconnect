package com.devconnect.DevConnect.dto.project;

/**
 * Bounded summary representation of a Project returned inside DeveloperResponse.
 */
public class ProjectSummaryDTO {

    private Long projectId;
    private String projectTitle;
    private String githubUrl;

    public ProjectSummaryDTO() {}

    public ProjectSummaryDTO(Long projectId, String projectTitle, String githubUrl) {
        this.projectId = projectId;
        this.projectTitle = projectTitle;
        this.githubUrl = githubUrl;
    }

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

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }
}
