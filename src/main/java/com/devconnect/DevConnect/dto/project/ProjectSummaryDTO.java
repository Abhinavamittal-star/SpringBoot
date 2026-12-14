package com.devconnect.DevConnect.dto.project;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectSummaryDTO(
        Long projectId,
        String projectTitle,
        Long ownerId,
        List<String> skills,
        LocalDateTime createdAt
) {
}
