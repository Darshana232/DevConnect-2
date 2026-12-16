package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponseList(projectRepository.findAll(Sort.by("projectId")));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProjectOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return toResponseList(projectRepository.findProjectsBySkill(skill.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // unknown developer is a 404, a developer with no projects is just []
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return toResponseList(projectRepository.findProjectsByDeveloperId(developerId));
    }

    // Updates use saveAndFlush: @PreUpdate only fires on flush, and without it the
    // response would show the old updatedAt.

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {

        Developer owner = developerRepository.findById(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", request.getOwnerId()));

        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(
                owner.getDeveloperId(), request.getProjectTitle().trim())) {
            throw new DuplicateResourceException("Project", "title for this owner", request.getProjectTitle());
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle().trim());
        project.setDescription(request.getDescription());
        project.setGithubUrl(blankToNull(request.getGithubUrl()));
        project.setOwner(owner);
        project.setTechStack(skillService.resolveSkills(request.getTechStackIds()));

        // owner is also a member (role OWNER); saved via cascade on Project.members
        project.addMembers(List.of(new ProjectMember(owner, project, ProjectMemberRole.OWNER)));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProjectOrThrow(id);

        checkTitleAvailable(project, request.getProjectTitle().trim());

        // owner, id and createdAt are never touched; missing optional fields are cleared
        project.setProjectTitle(request.getProjectTitle().trim());
        project.setDescription(request.getDescription());
        project.setGithubUrl(blankToNull(request.getGithubUrl()));
        project.setTechStack(skillService.resolveSkills(request.getTechStackIds()));

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProjectOrThrow(id);

        if (request.getProjectTitle() != null) {
            checkTitleAvailable(project, request.getProjectTitle().trim());
            project.setProjectTitle(request.getProjectTitle().trim());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(blankToNull(request.getGithubUrl()));
        }
        if (request.getTechStackIds() != null) {
            project.setTechStack(skillService.resolveSkills(request.getTechStackIds()));
        }

        return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
    }

    private Project findProjectOrThrow(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private void checkTitleAvailable(Project project, String newTitle) {
        if (projectRepository.existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                project.getOwner().getDeveloperId(), newTitle, project.getProjectId())) {
            throw new DuplicateResourceException("Project", "title for this owner", newTitle);
        }
    }

    private static List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        return projects.stream().map(ProjectResponseDTO::from).toList();
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
