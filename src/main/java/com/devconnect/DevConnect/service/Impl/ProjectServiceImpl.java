package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectMemberRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.mapper.DtoMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;
    private final DtoMapper dtoMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillService skillService,
            DtoMapper dtoMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillService = skillService;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(dtoMapper::toProjectResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        Project project = findProjectOrThrow(id);
        return dtoMapper.toProjectResponse(project);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        String normalizedSkill = ServiceInputHelper.requireNonBlank(skill, "skill");
        return projectRepository.findProjectsBySkill(normalizedSkill).stream()
                .map(dtoMapper::toProjectResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Developer not found with id: " + developerId);
        }
        return projectRepository.findProjectsByDeveloperId(developerId).stream()
                .map(dtoMapper::toProjectResponse)
                .toList();
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO dto) {
        Developer owner = findDeveloperOrThrow(dto.getOwnerId());
        String title = ServiceInputHelper.requireNonBlank(dto.getProjectTitle(), "projectTitle");

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperId(title, owner.getDeveloperId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Owner already has a project with title: " + title);
        }

        Project project = new Project();
        project.setProjectTitle(title);
        project.setDescription(ServiceInputHelper.requireNonBlank(dto.getDescription(), "description"));
        project.setOwner(owner);
        project.setGithubUrl(ServiceInputHelper.normalizeOptionalUrl(dto.getGithubUrl()));
        List<Skill> techStack = skillService.resolveSkillsByIds(dto.getTechStackSkillIds());
        project.setTechStack(techStack);
        syncProjectMembers(project, owner, dto.getMembers());

        Project saved = projectRepository.saveAndFlush(project);
        return dtoMapper.toProjectResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);
        Developer owner = findDeveloperOrThrow(dto.getOwnerId());
        String title = ServiceInputHelper.requireNonBlank(dto.getProjectTitle(), "projectTitle");

        if (projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                title, owner.getDeveloperId(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Owner already has another project with title: " + title);
        }

        existing.setProjectTitle(title);
        existing.setDescription(ServiceInputHelper.requireNonBlank(dto.getDescription(), "description"));
        existing.setOwner(owner);
        existing.setGithubUrl(ServiceInputHelper.normalizeOptionalUrl(dto.getGithubUrl()));
        existing.setTechStack(skillService.resolveSkillsByIds(dto.getTechStackSkillIds()));
        syncProjectMembers(existing, owner, dto.getMembers());

        Project saved = projectRepository.saveAndFlush(existing);
        return dtoMapper.toProjectResponse(saved);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO dto) {
        Project existing = findProjectOrThrow(id);

        Developer targetOwner = dto.getOwnerId() != null
                ? findDeveloperOrThrow(dto.getOwnerId())
                : existing.getOwner();

        String targetTitle = dto.getProjectTitle() != null
                ? ServiceInputHelper.requireNonBlank(dto.getProjectTitle(), "projectTitle")
                : existing.getProjectTitle();

        boolean titleOrOwnerChanged = dto.getProjectTitle() != null || dto.getOwnerId() != null;
        if (titleOrOwnerChanged && projectRepository.existsByProjectTitleIgnoreCaseAndOwnerDeveloperIdAndProjectIdNot(
                targetTitle, targetOwner.getDeveloperId(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Owner already has another project with title: " + targetTitle);
        }

        if (dto.getProjectTitle() != null) {
            existing.setProjectTitle(targetTitle);
        }
        if (dto.getDescription() != null) {
            existing.setDescription(ServiceInputHelper.requireNonBlank(dto.getDescription(), "description"));
        }
        if (dto.getOwnerId() != null) {
            existing.setOwner(targetOwner);
        }
        if (dto.getGithubUrl() != null) {
            existing.setGithubUrl(ServiceInputHelper.normalizeOptionalUrl(dto.getGithubUrl()));
        }
        if (dto.getTechStackSkillIds() != null) {
            existing.setTechStack(skillService.resolveSkillsByIds(dto.getTechStackSkillIds()));
        }
        if (dto.getMembers() != null) {
            syncProjectMembers(existing, targetOwner, dto.getMembers());
        } else if (dto.getOwnerId() != null) {
            ensureOwnerMember(existing, targetOwner);
        }

        Project saved = projectRepository.saveAndFlush(existing);
        return dtoMapper.toProjectResponse(saved);
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with id: " + id));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + developerId));
    }

    /**
     * Synchronizes ProjectMember entities in place to respect the unique (developer_id, project_id) constraint
     * while preserving existing member rows and automatically enrolling the owner.
     */
    private void syncProjectMembers(
            Project project,
            Developer owner,
            List<ProjectMemberRequestDTO> memberRequests) {

        Map<Long, ProjectMemberRole> desiredRoles = new LinkedHashMap<>();
        if (memberRequests != null) {
            for (ProjectMemberRequestDTO req : memberRequests) {
                if (req.getDeveloperId() == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Member developerId must not be null");
                }
                if (desiredRoles.containsKey(req.getDeveloperId())) {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Duplicate developerId in project members: " + req.getDeveloperId());
                }
                ProjectMemberRole role = req.getRole() != null ? req.getRole() : ProjectMemberRole.CONTRIBUTOR;
                desiredRoles.put(req.getDeveloperId(), role);
            }
        }
        desiredRoles.putIfAbsent(owner.getDeveloperId(), ProjectMemberRole.OWNER);

        Map<Long, Developer> resolvedDevelopers = developerRepository.findAllById(desiredRoles.keySet()).stream()
                .collect(Collectors.toMap(Developer::getDeveloperId, Function.identity()));

        for (Long devId : desiredRoles.keySet()) {
            if (!resolvedDevelopers.containsKey(devId)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + devId);
            }
        }

        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }

        List<ProjectMember> currentMembers = project.getMembers();
        currentMembers.removeIf(m -> m.getDeveloper() == null
                || !desiredRoles.containsKey(m.getDeveloper().getDeveloperId()));

        Map<Long, ProjectMember> existingByDevId = currentMembers.stream()
                .collect(Collectors.toMap(m -> m.getDeveloper().getDeveloperId(), Function.identity()));

        for (Map.Entry<Long, ProjectMemberRole> entry : desiredRoles.entrySet()) {
            Long devId = entry.getKey();
            ProjectMemberRole role = entry.getValue();
            ProjectMember existingMember = existingByDevId.get(devId);
            if (existingMember != null) {
                existingMember.setRole(role);
            } else {
                currentMembers.add(new ProjectMember(resolvedDevelopers.get(devId), project, role));
            }
        }
    }

    private void ensureOwnerMember(Project project, Developer owner) {
        if (project.getMembers() == null) {
            project.setMembers(new ArrayList<>());
        }
        for (ProjectMember member : project.getMembers()) {
            if (member.getDeveloper() != null
                    && member.getDeveloper().getDeveloperId().equals(owner.getDeveloperId())) {
                member.setRole(ProjectMemberRole.OWNER);
                return;
            }
        }
        project.getMembers().add(new ProjectMember(owner, project, ProjectMemberRole.OWNER));
    }
}
