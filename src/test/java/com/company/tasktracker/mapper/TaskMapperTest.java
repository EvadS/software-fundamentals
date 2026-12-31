package com.company.tasktracker.mapper;

import com.company.tasktracker.domain.TaskEntity;
import com.company.tasktracker.dto.TaskResponse;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskMapperTest {

    @Test
    void shouldMapEntityToResponse() {
        Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");
        Instant updatedAt = Instant.parse("2026-01-02T10:00:00Z");
        TaskEntity entity = new TaskEntity(
                "task-1",
                "Title",
                "Description",
                true,
                LocalDate.parse("2026-01-03"),
                LocalDate.parse("2026-01-02"),
                createdAt,
                updatedAt
        );

        TaskMapper mapper = new TaskMapper();
        TaskResponse response = mapper.toResponse(entity);

        assertEquals("task-1", response.id());
        assertEquals("Title", response.title());
        assertEquals("Description", response.description());
        assertTrue(response.completed());
        assertEquals(LocalDate.parse("2026-01-03"), response.dueDate());
        assertEquals(LocalDate.parse("2026-01-02"), response.completedDate());
        assertEquals(createdAt, response.createdAt());
        assertEquals(updatedAt, response.updatedAt());
    }
}
