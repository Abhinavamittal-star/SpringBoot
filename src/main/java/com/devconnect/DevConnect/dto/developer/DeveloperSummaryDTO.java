package com.devconnect.DevConnect.dto.developer;

import java.util.List;

public record DeveloperSummaryDTO(
        Long id,
        String name,
        String email,
        Double yearsOfExperience,
        List<String> skills
) {
}
