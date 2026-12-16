package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} — PARTIAL update.
 *
 * Contract (every field is optional):
 *   - A field that is OMITTED or sent as explicit null is left UNCHANGED.
 *   - To CLEAR githubUrl, send an empty string "".
 *   - To CLEAR the tech stack, send "techStackIds": []. A non-empty list REPLACES it.
 *   - projectTitle and description cannot be cleared: if sent, they must be non-blank.
 *   - The owner cannot be changed (see UpdateProjectRequestDTO).
 */
public class PatchProjectRequestDTO {

    @Size(max = 200, message = "Project title must not exceed 200 characters")
    @Pattern(regexp = ".*\\S.*", message = "Project title must not be blank")
    private String projectTitle;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    @Pattern(regexp = "(?s).*\\S.*", message = "Description must not be blank")
    private String description;

    @URL(message = "Please enter a valid URL")
    private String githubUrl;

    private List<Long> techStackIds;

    public PatchProjectRequestDTO() {}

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

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
    }
}
