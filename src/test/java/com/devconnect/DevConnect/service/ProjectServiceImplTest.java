package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.mapper.DtoMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.Impl.ProjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private DeveloperRepository developerRepository;

    @Mock
    private SkillService skillService;

    private ProjectServiceImpl projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectServiceImpl(projectRepository, developerRepository, skillService, new DtoMapper());
    }

    @Test
    void createProject_resolvesOwnerSkillsAndMembers() {
        Developer owner = new Developer("Ada", "ada@example.com", "+919876543210");
        owner.setDeveloperId(1L);

        Developer contributor = new Developer("Bob", "bob@example.com", "+919876543211");
        contributor.setDeveloperId(2L);

        Skill spring = new Skill("Spring Boot", "Backend");
        spring.setId(2L);

        CreateProjectRequestDTO request = new CreateProjectRequestDTO();
        request.setProjectTitle("DevConnect");
        request.setDescription("Developer collaboration platform");
        request.setOwnerId(1L);
        request.setTechStackSkillIds(List.of(2L));
        request.setGithubUrl("https://github.com/ada/devconnect");
        request.setMembers(List.of(new ProjectMemberRequestDTO(2L, ProjectMemberRole.CONTRIBUTOR)));

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId("DevConnect", 1L)).thenReturn(false);
        when(skillService.resolveSkillsByIds(List.of(2L))).thenReturn(List.of(spring));
        when(developerRepository.findAllById(Set.of(2L, 1L))).thenReturn(List.of(contributor, owner));
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            p.setProjectId(100L);
            return p;
        });

        ProjectResponseDTO response = projectService.createProject(request);

        assertEquals(100L, response.getProjectId());
        assertEquals("DevConnect", response.getProjectTitle());
        assertEquals(1L, response.getOwner().getDeveloperId());
        assertEquals(1, response.getTechStack().size());
        assertEquals(2, response.getMembers().size());
    }

    @Test
    void createProject_duplicateTitleForSameOwner_throwsConflict() {
        Developer owner = new Developer("Ada", "ada@example.com", "+919876543210");
        owner.setDeveloperId(1L);

        CreateProjectRequestDTO request = new CreateProjectRequestDTO();
        request.setProjectTitle("DevConnect");
        request.setDescription("Desc");
        request.setOwnerId(1L);

        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId("DevConnect", 1L)).thenReturn(true);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> projectService.createProject(request));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void getProjectsByDeveloperId_unknownDeveloper_throwsNotFound() {
        when(developerRepository.existsById(404L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> projectService.getProjectsByDeveloperId(404L));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void replaceAndPatchProject_preserveCreatedIdAndUntouchedFields() {
        Developer owner = new Developer("Ada", "ada@example.com", "+919876543210");
        owner.setDeveloperId(1L);

        Project existing = new Project();
        existing.setProjectId(50L);
        existing.setProjectTitle("Initial Title");
        existing.setDescription("Initial Description");
        existing.setOwner(owner);
        existing.setGithubUrl("https://github.com/ada/init");

        UpdateProjectRequestDTO putDto = new UpdateProjectRequestDTO();
        putDto.setProjectTitle("Replaced Title");
        putDto.setDescription("Replaced Description");
        putDto.setOwnerId(1L);
        putDto.setGithubUrl(null);
        putDto.setTechStackSkillIds(null);

        when(projectRepository.findById(50L)).thenReturn(Optional.of(existing));
        when(developerRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot("Replaced Title", 1L, 50L))
                .thenReturn(false);
        when(skillService.resolveSkillsByIds(null)).thenReturn(List.of());
        when(developerRepository.findAllById(Set.of(1L))).thenReturn(List.of(owner));
        when(projectRepository.saveAndFlush(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponseDTO putResponse = projectService.replaceProject(50L, putDto);
        assertEquals("Replaced Title", putResponse.getProjectTitle());
        assertNull(putResponse.getGithubUrl());

        PatchProjectRequestDTO patchDto = new PatchProjectRequestDTO();
        patchDto.setDescription("Patched Description Only");

        ProjectResponseDTO patchResponse = projectService.updateProject(50L, patchDto);
        assertEquals("Replaced Title", patchResponse.getProjectTitle());
        assertEquals("Patched Description Only", patchResponse.getDescription());
    }
}
