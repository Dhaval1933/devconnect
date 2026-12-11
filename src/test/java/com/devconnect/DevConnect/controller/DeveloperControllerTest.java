package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.service.DeveloperService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DeveloperControllerTest {

    @Mock
    private DeveloperService developerService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new DeveloperController(developerService)).build();
    }

    @Test
    void createAndGetDeveloper_returnsExpectedStatusesAndJson() throws Exception {
        DeveloperResponse sample = sampleDeveloper(1L);
        when(developerService.createDeveloper(any())).thenReturn(sample);
        when(developerService.getDeveloperById(1L)).thenReturn(sample);
        when(developerService.getAllDevelopers()).thenReturn(List.of(sample));
        when(developerService.getDevelopersBySkill("Java", null, 10)).thenReturn(List.of(sample));

        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada Lovelace",
                                  "email": "ada@example.com",
                                  "phoneNumber": "+919876543210",
                                  "bio": "Backend engineer",
                                  "githubUrl": "https://github.com/ada",
                                  "linkedInUrl": "https://linkedin.com/in/ada",
                                  "skillIds": [1]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.developerId").value(1))
                .andExpect(jsonPath("$.skills[0].name").value("Java"));

        mockMvc.perform(get("/api/v1/developers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@example.com"));

        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].developerId").value(1));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Ada Lovelace"));
    }

    @Test
    void putAndPatchAndMissingId_returnExpectedStatuses() throws Exception {
        DeveloperResponse updated = sampleDeveloper(1L);
        updated.setBio("Updated bio");
        when(developerService.replaceDeveloper(eq(1L), any())).thenReturn(updated);
        when(developerService.updateDeveloper(eq(1L), any())).thenReturn(updated);
        when(developerService.getDeveloperById(999L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));

        mockMvc.perform(put("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ada Lovelace",
                                  "email": "ada@example.com",
                                  "phoneNumber": "+919876543210",
                                  "bio": "Updated bio"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Updated bio"));

        mockMvc.perform(patch("/api/v1/developers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "bio": "Updated bio"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Updated bio"));

        mockMvc.perform(get("/api/v1/developers/999"))
                .andExpect(status().isNotFound());
    }

    private DeveloperResponse sampleDeveloper(Long id) {
        DeveloperResponse dto = new DeveloperResponse();
        dto.setDeveloperId(id);
        dto.setName("Ada Lovelace");
        dto.setEmail("ada@example.com");
        dto.setPhoneNumber("+919876543210");
        dto.setBio("Backend engineer");
        dto.setGithubUrl("https://github.com/ada");
        dto.setLinkedInUrl("https://linkedin.com/in/ada");
        dto.setSkills(List.of(new SkillSummaryDTO(1L, "Java", "Backend")));
        dto.setOwnedProjects(List.of());
        return dto;
    }
}
