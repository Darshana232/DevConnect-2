package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if no developer has this id */
    DeveloperResponseDTO getDeveloperById(Long developerId);

    /** Empty list when no developer has the skill. */
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    /** @throws com.devconnect.DevConnect.exception.DuplicateResourceException if email or phone is taken */
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO createDeveloperRequestDTO);

    /** Full update (PUT). */
    DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO updateDeveloperRequestDTO);

    /** Partial update (PATCH). */
    DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO patchDeveloperRequestDTO);
}
