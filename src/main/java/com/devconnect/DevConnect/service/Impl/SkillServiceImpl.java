package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.mapper.DtoMapper;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;
    private final DtoMapper dtoMapper;

    public SkillServiceImpl(SkillRepository skillRepository, DtoMapper dtoMapper) {
        this.skillRepository = skillRepository;
        this.dtoMapper = dtoMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillSummaryDTO> getAllSkills() {
        return skillRepository.findAll().stream()
                .map(dtoMapper::toSkillSummary)
                .toList();
    }

    @Override
    @Transactional
    public SkillSummaryDTO createSkill(CreateSkillRequestDTO request) {
        String name = request.getName().trim();
        String category = request.getCategory().trim();
        if (skillRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Skill already exists: " + name);
        }
        Skill saved = skillRepository.save(new Skill(name, category));
        return dtoMapper.toSkillSummary(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Skill> resolveSkillsByIds(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long id : skillIds) {
            if (id == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill ID list must not contain null");
            }
            uniqueIds.add(id);
        }

        Map<Long, Skill> byId = skillRepository.findAllById(uniqueIds).stream()
                .collect(Collectors.toMap(Skill::getId, Function.identity()));

        List<Skill> resolved = new ArrayList<>(uniqueIds.size());
        for (Long id : uniqueIds) {
            Skill skill = byId.get(id);
            if (skill == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found with id: " + id);
            }
            resolved.add(skill);
        }
        return resolved;
    }
}
