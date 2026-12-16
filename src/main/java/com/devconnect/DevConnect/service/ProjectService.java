package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;

import java.util.List;

public interface ProjectService {

    List<ProjectResponseDTO> getAllProjects();

    /** @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if no project has this id */
    ProjectResponseDTO getProjectById(Long id);

    /** Empty list when no project uses the skill. */
    List<ProjectResponseDTO> getProjectsBySkill(String skill);

    /**
     * Projects the developer owns or is a member of.
     * @throws com.devconnect.DevConnect.exception.ResourceNotFoundException if the developer does not exist
     */
    List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId);

    ProjectResponseDTO createProject(CreateProjectRequestDTO createProjectRequestDTO);

    /** Full update (PUT). */
    ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO updateProjectRequestDTO);

    /** Partial update (PATCH). */
    ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO patchProjectRequestDTO);
}
