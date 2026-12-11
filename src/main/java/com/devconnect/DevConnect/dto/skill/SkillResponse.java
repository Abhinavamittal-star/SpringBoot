package com.devconnect.DevConnect.dto.skill;

public class SkillResponse {
    private String name;

    public SkillResponse() {}

    public SkillResponse(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
