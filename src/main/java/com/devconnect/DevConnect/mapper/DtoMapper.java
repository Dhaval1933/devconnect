package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ProjectSummaryDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Maps persistence entities to bounded response and summary DTOs.
 */
@Component
public class DtoMapper {

    public SkillSummaryDTO toSkillSummary(Skill skill) {
        if (skill == null) {
            return null;
        }
        return new SkillSummaryDTO(skill.getId(), skill.getName(), skill.getCategory());
    }

    public ProjectSummaryDTO toProjectSummary(Project project) {
        if (project == null) {
            return null;
        }
        return new ProjectSummaryDTO(
                project.getProjectId(),
                project.getProjectTitle(),
                project.getGithubUrl()
        );
    }

    public DeveloperSummaryDTO toDeveloperSummary(Developer developer) {
        if (developer == null) {
            return null;
        }
        return new DeveloperSummaryDTO(
                developer.getDeveloperId(),
                developer.getName(),
                developer.getEmail(),
                developer.getGitHubURL()
        );
    }

    public ProjectMemberSummaryDTO toProjectMemberSummary(ProjectMember member) {
        if (member == null) {
            return null;
        }
        Developer dev = member.getDeveloper();
        return new ProjectMemberSummaryDTO(
                dev != null ? dev.getDeveloperId() : null,
                dev != null ? dev.getName() : null,
                member.getRole(),
                member.getJoinedAt()
        );
    }

    public DeveloperResponse toDeveloperResponse(Developer developer) {
        if (developer == null) {
            return null;
        }
        DeveloperResponse response = new DeveloperResponse();
        response.setDeveloperId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setGithubUrl(developer.getGitHubURL());
        response.setSkills(
                developer.getSkills() == null
                        ? List.of()
                        : developer.getSkills().stream().map(this::toSkillSummary).toList()
        );
        response.setOwnedProjects(
                developer.getProjectsOwned() == null
                        ? List.of()
                        : developer.getProjectsOwned().stream().map(this::toProjectSummary).toList()
        );
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public ProjectResponseDTO toProjectResponse(Project project) {
        if (project == null) {
            return null;
        }
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setGithubUrl(project.getGithubUrl());
        response.setOwner(toDeveloperSummary(project.getOwner()));
        response.setTechStack(
                project.getTechStack() == null
                        ? List.of()
                        : project.getTechStack().stream().map(this::toSkillSummary).toList()
        );
        response.setMembers(
                project.getMembers() == null
                        ? List.of()
                        : project.getMembers().stream().map(this::toProjectMemberSummary).toList()
        );
        response.setCreatedAt(project.getCreatedAt());
        return response;
    }
}
