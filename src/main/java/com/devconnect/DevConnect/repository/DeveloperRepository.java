package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Derived Query Methods ────────────────────────────────────
    // Spring reads the method NAME and generates SQL automatically.
    // This is called "Query Method Derivation".

    /**
     * Derived query: SELECT * FROM developers WHERE developer_email = ?
     */
    Optional<Developer> findByEmail(String email);

    /**
     * Duplicate check on create:
     * SELECT COUNT(*) > 0 FROM developers WHERE developer_email = ? OR developer_phone_number = ?
     */
    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    /**
     * Duplicate check on update — is this phone number used by ANOTHER developer?
     * SELECT COUNT(*) > 0 FROM developers WHERE developer_phone_number = ? AND developer_id <> ?
     */
    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);


    // ─── Custom JPQL ──────────────────────────────────────────────

    /**
     * Skill-based search.
     * JPQL uses entity class names and field names (Developer, d.skills, s.name),
     * not table/column names.
     *
     *   - JOIN d.skills walks the developer_skills join table to Skill
     *   - LOWER(...) makes the match case-insensitive ("java" matches "Java")
     *   - DISTINCT prevents the same developer appearing twice when the join
     *     produces more than one matching row
     */
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName) " +
            "ORDER BY d.developerId")
    List<Developer> getDeveloperBySkill(@Param("skillName") String skill);

}
