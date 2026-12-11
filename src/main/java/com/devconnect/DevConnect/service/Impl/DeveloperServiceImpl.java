package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.mapper.DtoMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Stream;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;
    private final DtoMapper dtoMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillService skillService,
            DtoMapper dtoMapper) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(dtoMapper::toDeveloperResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return dtoMapper.toDeveloperResponse(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDevelopersBySkill(String skill, String name, int count) {
        String normalizedSkill = ServiceInputHelper.requireNonBlank(skill, "skill");
        Stream<Developer> stream = developerRepository.getDeveloperBySkill(normalizedSkill).stream();

        if (name != null && !name.isBlank()) {
            String lowerName = name.trim().toLowerCase();
            stream = stream.filter(d -> d.getName() != null && d.getName().toLowerCase().contains(lowerName));
        }
        if (count > 0) {
            stream = stream.limit(count);
        }

        return stream.map(dtoMapper::toDeveloperResponse).toList();
    }

    @Override
    @Transactional
    public DeveloperResponse createDeveloper(CreateDeveloperRequestDTO dto) {
        String email = ServiceInputHelper.requireNonBlank(dto.getEmail(), "email");
        String phone = ServiceInputHelper.requireNonBlank(dto.getPhoneNumber(), "phoneNumber");

        if (developerRepository.existsByEmailOrPhoneNumber(email, phone)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Developer with this email or phone number already exists");
        }

        Developer developer = new Developer();
        applyDeveloperFields(
                developer,
                dto.getName(),
                email,
                phone,
                dto.getBio(),
                dto.getGithubUrl(),
                dto.getLinkedInUrl(),
                dto.getSkillIds());

        Developer saved = developerRepository.saveAndFlush(developer);
        return dtoMapper.toDeveloperResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);

        String email = ServiceInputHelper.requireNonBlank(dto.getEmail(), "email");
        String phone = ServiceInputHelper.requireNonBlank(dto.getPhoneNumber(), "phoneNumber");
        assertNoEmailOrPhoneConflictForUpdate(email, phone, developerId);

        applyDeveloperFields(
                existing,
                dto.getName(),
                email,
                phone,
                dto.getBio(),
                dto.getGithubUrl(),
                dto.getLinkedInUrl(),
                dto.getSkillIds());

        Developer saved = developerRepository.saveAndFlush(existing);
        return dtoMapper.toDeveloperResponse(saved);
    }

    @Override
    @Transactional
    public DeveloperResponse updateDeveloper(Long developerId, PatchDeveloperRequestDTO dto) {
        Developer existing = findDeveloperOrThrow(developerId);

        if (dto.getName() != null) {
            existing.setName(ServiceInputHelper.requireNonBlank(dto.getName(), "name"));
        }
        if (dto.getEmail() != null) {
            String email = ServiceInputHelper.requireNonBlank(dto.getEmail(), "email");
            if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Another developer already uses email: " + email);
            }
            existing.setEmail(email);
        }
        if (dto.getPhoneNumber() != null) {
            String phone = ServiceInputHelper.requireNonBlank(dto.getPhoneNumber(), "phoneNumber");
            if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Another developer already uses phone number: " + phone);
            }
            existing.setPhoneNumber(phone);
        }
        if (dto.getBio() != null) {
            existing.setBio(ServiceInputHelper.requireNonBlank(dto.getBio(), "bio"));
        }
        if (dto.getGithubUrl() != null) {
            existing.setGitHubURL(ServiceInputHelper.normalizeOptionalUrl(dto.getGithubUrl()));
        }
        if (dto.getLinkedInUrl() != null) {
            existing.setLinkedInURL(ServiceInputHelper.normalizeOptionalUrl(dto.getLinkedInUrl()));
        }
        if (dto.getSkillIds() != null) {
            existing.setSkills(skillService.resolveSkillsByIds(dto.getSkillIds()));
        }

        Developer saved = developerRepository.saveAndFlush(existing);
        return dtoMapper.toDeveloperResponse(saved);
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with id: " + developerId));
    }

    private void assertNoEmailOrPhoneConflictForUpdate(String email, String phone, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another developer already uses email: " + email);
        }
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phone, developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another developer already uses phone number: " + phone);
        }
    }

    private void applyDeveloperFields(
            Developer target,
            String name,
            String email,
            String phone,
            String bio,
            String githubUrl,
            String linkedInUrl,
            List<Long> skillIds) {
        target.setName(ServiceInputHelper.requireNonBlank(name, "name"));
        target.setEmail(email);
        target.setPhoneNumber(phone);
        target.setBio(ServiceInputHelper.requireNonBlank(bio, "bio"));
        target.setGitHubURL(ServiceInputHelper.normalizeOptionalUrl(githubUrl));
        target.setLinkedInURL(ServiceInputHelper.normalizeOptionalUrl(linkedInUrl));
        List<Skill> resolvedSkills = skillService.resolveSkillsByIds(skillIds);
        target.setSkills(resolvedSkills);
    }
}
