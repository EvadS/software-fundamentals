package com.company.tasktracker.dto;

import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(
        String id,
        String title,
        String description,
        boolean completed,
        LocalDate dueDate,
        LocalDate completedDate,
        Instant createdAt,
        Instant updatedAt
) {
}