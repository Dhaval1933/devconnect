package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberSummaryDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.service.ProjectService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProjectControllerTest {

    @Mock
    private ProjectService projectService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProjectController(projectService)).build();
    }

    @Test
    void projectCrudAndQueries_returnExpectedStatusesAndDtos() throws Exception {
        ProjectResponseDTO sample = sampleProject(10L);
        when(projectService.createProject(any())).thenReturn(sample);
        when(projectService.getAllProjects()).thenReturn(List.of(sample));
        when(projectService.getProjectById(10L)).thenReturn(sample);
        when(projectService.getProjectsBySkill("Java")).thenReturn(List.of(sample));
        when(projectService.getProjectsByDeveloperId(1L)).thenReturn(List.of(sample));
        when(projectService.replaceProject(eq(10L), any())).thenReturn(sample);
        when(projectService.updateProject(eq(10L), any())).thenReturn(sample);
        when(projectService.getProjectById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "DevConnect",
                                  "description": "Developer portal",
                                  "ownerId": 1,
                                  "techStackSkillIds": [1],
                                  "githubUrl": "https://github.com/ada/devconnect"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value(10))
                .andExpect(jsonPath("$.owner.developerId").value(1));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectTitle").value("DevConnect"));

        mockMvc.perform(get("/api/v1/projects/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.techStack[0].name").value("Java"));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));

        mockMvc.perform(get("/api/v1/projects/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));

        mockMvc.perform(put("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectTitle": "DevConnect",
                                  "description": "Developer portal",
                                  "ownerId": 1
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "description": "Updated description"
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/projects/999"))
                .andExpect(status().isNotFound());
    }

    private ProjectResponseDTO sampleProject(Long id) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setProjectId(id);
        dto.setProjectTitle("DevConnect");
        dto.setDescription("Developer portal");
        dto.setGithubUrl("https://github.com/ada/devconnect");
        dto.setOwner(new DeveloperSummaryDTO(1L, "Ada Lovelace", "ada@example.com", "https://github.com/ada"));
        dto.setTechStack(List.of(new SkillSummaryDTO(1L, "Java", "Backend")));
        dto.setMembers(List.of(new ProjectMemberSummaryDTO(1L, "Ada Lovelace", ProjectMemberRole.OWNER, null)));
        return dto;
    }
}
