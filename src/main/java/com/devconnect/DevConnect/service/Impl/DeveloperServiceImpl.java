package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillService skillService) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    // Reads are transactional so DTO mapping can load the lazy skills / projectsOwned.

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll(Sort.by("developerId"))
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperResponseDTO.from(findDeveloperOrThrow(developerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill.trim())
                .stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    // Updates use saveAndFlush: @PreUpdate only fires on flush, and without it the
    // response would show the old updatedAt.

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {

        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            throw new DuplicateResourceException(
                    "Developer", "email or phone number",
                    request.getEmail() + " / " + request.getPhoneNumber());
        }

        Developer newDeveloper = new Developer();
        newDeveloper.setName(request.getName());
        newDeveloper.setEmail(request.getEmail());
        newDeveloper.setPhoneNumber(request.getPhoneNumber());
        newDeveloper.setBio(request.getBio());
        newDeveloper.setLinkedInURL(blankToNull(request.getLinkedInUrl()));
        newDeveloper.setGitHubURL(blankToNull(request.getGithubUrl()));
        newDeveloper.setYearsOfExperience(request.getYearsOfExperience());
        newDeveloper.setSkills(skillService.resolveSkills(request.getSkillIds()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);

        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloperOrThrow(developerId);

        checkPhoneNumberAvailable(request.getPhoneNumber(), developerId);

        // email, id and createdAt are never touched; missing optional fields are cleared
        developer.setName(request.getName());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(blankToNull(request.getGithubUrl()));
        developer.setLinkedInURL(blankToNull(request.getLinkedInUrl()));
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skillService.resolveSkills(request.getSkillIds()));

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloperOrThrow(developerId);

        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getPhoneNumber() != null) {
            checkPhoneNumberAvailable(request.getPhoneNumber(), developerId);
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getGithubUrl() != null) {
            developer.setGitHubURL(blankToNull(request.getGithubUrl()));
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(blankToNull(request.getLinkedInUrl()));
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkillIds() != null) {
            developer.setSkills(skillService.resolveSkills(request.getSkillIds()));
        }

        return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
    }

    private Developer findDeveloperOrThrow(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void checkPhoneNumberAvailable(String phoneNumber, Long developerId) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phone number", phoneNumber);
        }
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
