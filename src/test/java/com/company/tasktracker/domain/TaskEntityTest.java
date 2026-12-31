package com.company.tasktracker.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskEntityTest {

    @Test
    void shouldUpdateMutableFields() {
        Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");
        Instant initialUpdatedAt = Instant.parse("2026-01-01T10:00:00Z");
        TaskEntity entity = new TaskEntity(
                "task-1",
                "Initial",
                "Initial description",
                false,
                LocalDate.parse("2026-01-03"),
                null,
                createdAt,
                initialUpdatedAt
        );
        Instant newUpdatedAt = Instant.parse("2026-01-02T10:00:00Z");
        LocalDate completedDate = LocalDate.parse("2026-01-02");

        entity.updateFrom("Updated", "Updated description", true, LocalDate.parse("2026-01-04"), completedDate, newUpdatedAt);

        assertEquals("task-1", entity.getId());
        assertEquals("Updated", entity.getTitle());
        assertEquals("Updated description", entity.getDescription());
        assertTrue(entity.isCompleted());
        assertEquals(LocalDate.parse("2026-01-04"), entity.getDueDate());
        assertEquals(completedDate, entity.getCompletedDate());
        assertEquals(createdAt, entity.getCreatedAt());
        assertEquals(newUpdatedAt, entity.getUpdatedAt());
    }

    @Test
    void shouldAllowNullableDescription() {
        Instant now = Instant.parse("2026-01-01T10:00:00Z");
        TaskEntity entity = new TaskEntity("task-2", "Task", null, false, null, null, now, now);

        assertFalse(entity.isCompleted());
        assertNull(entity.getDescription());
        assertNull(entity.getDueDate());
        assertNull(entity.getCompletedDate());
    }
}
