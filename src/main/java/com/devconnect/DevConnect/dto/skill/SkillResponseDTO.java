package com.devconnect.DevConnect.dto.skill;

import com.devconnect.DevConnect.model.Skill;

public class SkillResponseDTO {

    private Long id;
    private String name;
    private String category;

    public SkillResponseDTO() {}

    public static SkillResponseDTO from(Skill skill) {
        SkillResponseDTO response = new SkillResponseDTO();
        response.id = skill.getId();
        response.name = skill.getName();
        response.category = skill.getCategory();
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
