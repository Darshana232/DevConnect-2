package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 *
 * The owner is referenced by ID only (ownerId); the service resolves it through
 * DeveloperRepository before assigning the relationship.
 * Server-controlled fields (id, createdAt) are intentionally absent.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Project title is required and must not be blank")
    @Size(max = 200, message = "Project title must not exceed 200 characters")
    private String projectTitle;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    @NotNull(message = "ownerId is required")
    private Long ownerId;

    /** Optional. Skill IDs for the tech stack; an unknown id is a 404. */
    private List<Long> techStackIds;

    public CreateProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
    }
}
