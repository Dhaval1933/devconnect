package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.mapper.DtoMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.Impl.DeveloperServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeveloperServiceImplTest {

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillService skillService;

    private DeveloperServiceImpl developerService;

    @BeforeEach
    void setUp() {
        developerService = new DeveloperServiceImpl(developerRepository, skillService, new DtoMapper());
    }

    @Test
    void createDeveloper_persistsAndReturnsResponseDto() {
        CreateDeveloperRequestDTO request = new CreateDeveloperRequestDTO();
        request.setName("Ada Lovelace");
        request.setEmail("ada@example.com");
        request.setPhoneNumber("+919876543210");
        request.setBio("Backend engineer");
        request.setGithubUrl("https://github.com/ada");
        request.setLinkedInUrl("https://linkedin.com/in/ada");
        request.setSkillIds(List.of(1L));

        Skill javaSkill = new Skill("Java", "Backend");
        javaSkill.setId(1L);

        when(developerRepository.existsByEmailOrPhoneNumber("ada@example.com", "+919876543210")).thenReturn(false);
        when(skillService.resolveSkillsByIds(List.of(1L))).thenReturn(List.of(javaSkill));
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> {
            Developer d = inv.getArgument(0);
            d.setDeveloperId(10L);
            return d;
        });

        DeveloperResponse response = developerService.createDeveloper(request);

        assertEquals(10L, response.getDeveloperId());
        assertEquals("Ada Lovelace", response.getName());
        assertEquals("ada@example.com", response.getEmail());
        assertEquals(1, response.getSkills().size());
        assertEquals("Java", response.getSkills().get(0).getName());
    }

    @Test
    void createDeveloper_duplicateEmailOrPhone_throwsConflict() {
        CreateDeveloperRequestDTO request = new CreateDeveloperRequestDTO();
        request.setName("Ada");
        request.setEmail("ada@example.com");
        request.setPhoneNumber("+919876543210");
        request.setBio("Bio");

        when(developerRepository.existsByEmailOrPhoneNumber("ada@example.com", "+919876543210")).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> developerService.createDeveloper(request));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void getDeveloperById_missing_throwsNotFound() {
        when(developerRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> developerService.getDeveloperById(999L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void replaceDeveloper_clearsOmittedOptionalFieldsAndPreservesId() {
        Developer existing = new Developer("Old Name", "old@example.com", "+919999999999");
        existing.setDeveloperId(5L);
        existing.setBio("Old bio");
        existing.setGitHubURL("https://github.com/old");
        existing.setLinkedInURL("https://linkedin.com/in/old");
        Skill oldSkill = new Skill("Python", "Backend");
        oldSkill.setId(7L);
        existing.setSkills(List.of(oldSkill));

        UpdateDeveloperRequestDTO request = new UpdateDeveloperRequestDTO();
        request.setName("New Name");
        request.setEmail("new@example.com");
        request.setPhoneNumber("+918888888888");
        request.setBio("New bio");
        request.setGithubUrl(null);
        request.setLinkedInUrl(null);
        request.setSkillIds(null);

        when(developerRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(developerRepository.existsByEmailAndDeveloperIdNot("new@example.com", 5L)).thenReturn(false);
        when(developerRepository.existsByPhoneNumberAndDeveloperIdNot("+918888888888", 5L)).thenReturn(false);
        when(skillService.resolveSkillsByIds(null)).thenReturn(List.of());
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponse response = developerService.replaceDeveloper(5L, request);

        assertEquals(5L, response.getDeveloperId());
        assertEquals("New Name", response.getName());
        assertNull(response.getGithubUrl());
        assertNull(response.getLinkedInUrl());
        assertTrue(response.getSkills().isEmpty());
    }

    @Test
    void updateDeveloper_patchLeavesOmittedFieldsUnchanged() {
        Developer existing = new Developer("Ada Lovelace", "ada@example.com", "+919876543210");
        existing.setDeveloperId(5L);
        existing.setBio("Original bio");
        existing.setGitHubURL("https://github.com/ada");
        existing.setLinkedInURL("https://linkedin.com/in/ada");
        Skill javaSkill = new Skill("Java", "Backend");
        javaSkill.setId(1L);
        existing.setSkills(List.of(javaSkill));

        PatchDeveloperRequestDTO patch = new PatchDeveloperRequestDTO();
        patch.setBio("Updated bio only");

        when(developerRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(developerRepository.saveAndFlush(any(Developer.class))).thenAnswer(inv -> inv.getArgument(0));

        DeveloperResponse response = developerService.updateDeveloper(5L, patch);

        assertEquals("Ada Lovelace", response.getName());
        assertEquals("ada@example.com", response.getEmail());
        assertEquals("Updated bio only", response.getBio());
        assertEquals("https://github.com/ada", response.getGithubUrl());
        assertEquals(1, response.getSkills().size());
    }
}
