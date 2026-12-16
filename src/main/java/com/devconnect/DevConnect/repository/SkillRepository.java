package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// findAllById / findAll from JpaRepository cover everything the services need
@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {
}
