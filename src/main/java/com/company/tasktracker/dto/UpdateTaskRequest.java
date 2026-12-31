package com.company.tasktracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateTaskRequest(
        @NotBlank @Size(max = 100) String title,
        @Size(max = 500) String description,
        boolean completed,
        LocalDate dueDate
) {
}