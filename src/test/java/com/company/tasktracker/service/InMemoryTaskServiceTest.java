package com.company.tasktracker.service;

import com.company.tasktracker.dto.CreateTaskRequest;
import com.company.tasktracker.dto.TaskResponse;
import com.company.tasktracker.dto.UpdateTaskRequest;
import com.company.tasktracker.exception.TaskNotFoundException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryTaskServiceTest {

    private final InMemoryTaskService taskService = new InMemoryTaskService();

    @Test
    void shouldCreateAndFindTask() {
        TaskResponse created = taskService.create(
                new CreateTaskRequest("Write documentation", "Describe the API")
        );

        TaskResponse found = taskService.findById(created.id());

        assertEquals("Write documentation", found.title());
        assertFalse(found.completed());
    }

    @Test
    void shouldUpdateTask() {
        TaskResponse created = taskService.create(
                new CreateTaskRequest("Initial title", null)
        );

        TaskResponse updated = taskService.update(
                created.id(),
                new UpdateTaskRequest("Updated title", "Updated description", true)
        );

        assertEquals("Updated title", updated.title());
        assertEquals("Updated description", updated.description());
        assertTrue(updated.completed());
    }

    @Test
    void shouldThrowForUnknownTask() {
        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.findById("missing")
        );
    }
}