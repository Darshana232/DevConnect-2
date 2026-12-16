package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public interface SkillService {

    List<SkillResponseDTO> getAllSkills();

    /**
     * Loads the skills for the given IDs. null or [] gives an empty list; repeated IDs are ignored.
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if any id does not exist
     */
    List<Skill> resolveSkills(List<Long> skillIds);
}
