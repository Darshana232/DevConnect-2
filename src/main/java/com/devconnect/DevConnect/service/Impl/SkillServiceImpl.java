package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillResponseDTO> getAllSkills() {
        return skillRepository.findAll(Sort.by("id"))
                .stream()
                .map(SkillResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(skillIds);
        uniqueIds.remove(null);

        List<Skill> skills = skillRepository.findAllById(uniqueIds);

        // findAllById silently skips ids that don't exist, so compare sizes
        if (skills.size() != uniqueIds.size()) {
            Set<Long> missing = new LinkedHashSet<>(uniqueIds);
            skills.forEach(skill -> missing.remove(skill.getId()));
            throw new ResourceNotFoundException("Skill", "id", missing);
        }
        return skills;
    }
}
