package com.company.tasktracker.dto;

import java.time.Instant;

public record TaskResponse(
        String id,
        String title,
        String description,
        boolean completed,
        Instant createdAt,
        Instant updatedAt
) {
}