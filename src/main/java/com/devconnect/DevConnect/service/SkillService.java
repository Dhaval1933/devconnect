package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillSummaryDTO;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public interface SkillService {

    List<SkillSummaryDTO> getAllSkills();

    SkillSummaryDTO createSkill(CreateSkillRequestDTO request);

    List<Skill> resolveSkillsByIds(List<Long> skillIds);
}
