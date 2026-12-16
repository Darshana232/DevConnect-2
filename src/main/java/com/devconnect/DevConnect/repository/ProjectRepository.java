package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ─── Derived Query Methods ────────────────────────────────────

    /**
     * Duplicate rule on create: one owner cannot have two projects with the same title.
     * Owner_DeveloperId navigates Project.owner → Developer.developerId.
     */
    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCase(Long ownerId, String projectTitle);

    /**
     * Same duplicate rule on update, excluding the project being updated.
     */
    boolean existsByOwner_DeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
            Long ownerId, String projectTitle, Long projectId);


    // ─── Custom JPQL ──────────────────────────────────────────────

    /**
     * Projects whose tech stack contains the given skill (case-insensitive).
     * DISTINCT avoids duplicate projects produced by the collection join.
     */
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
            "WHERE LOWER(s.name) = LOWER(:skillName) " +
            "ORDER BY p.projectId")
    List<Project> findProjectsBySkill(@Param("skillName") String skill);

    /**
     * Projects a developer is involved in: projects they OWN (Project.owner)
     * plus projects they are a MEMBER of (Project.members → ProjectMember.developer).
     *
     * LEFT JOINs keep projects that have no members. The owner is also stored as an
     * OWNER member, so without DISTINCT the same project could appear twice.
     */
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.members m " +
            "LEFT JOIN m.developer md " +
            "WHERE p.owner.developerId = :developerId OR md.developerId = :developerId " +
            "ORDER BY p.projectId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
