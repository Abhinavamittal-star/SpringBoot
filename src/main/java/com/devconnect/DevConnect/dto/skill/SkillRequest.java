package com.devconnect.DevConnect.dto.skill;

public class SkillRequest {
    private String name;

    public SkillRequest() {}

    public SkillRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
