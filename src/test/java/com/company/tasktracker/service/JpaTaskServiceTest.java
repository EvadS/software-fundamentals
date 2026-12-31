package com.company.tasktracker.service;

import com.company.tasktracker.dto.CreateTaskRequest;
import com.company.tasktracker.dto.TaskResponse;
import com.company.tasktracker.dto.UpdateTaskRequest;
import com.company.tasktracker.exception.TaskNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class JpaTaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Test
    void shouldCreateAndFindTask() {
        TaskResponse created = taskService.create(
                new CreateTaskRequest("Write documentation", "Describe the API", LocalDate.parse("2026-02-01"))
        );

        TaskResponse found = taskService.findById(created.id());

        assertEquals("Write documentation", found.title());
        assertFalse(found.completed());
        assertEquals(LocalDate.parse("2026-02-01"), found.dueDate());
        assertNull(found.completedDate());
    }

    @Test
    void shouldUpdateTask() {
        TaskResponse created = taskService.create(
                new CreateTaskRequest("Initial title", null, LocalDate.parse("2026-03-01"))
        );

        TaskResponse updated = taskService.update(
                created.id(),
                new UpdateTaskRequest("Updated title", "Updated description", true, LocalDate.parse("2026-03-10"))
        );

        assertEquals("Updated title", updated.title());
        assertEquals("Updated description", updated.description());
        assertTrue(updated.completed());
        assertEquals(LocalDate.parse("2026-03-10"), updated.dueDate());
        assertNotNull(updated.completedDate());
    }

    @Test
    void shouldClearCompletedDateWhenTaskReopened() {
        TaskResponse created = taskService.create(
                new CreateTaskRequest("Task", null, LocalDate.parse("2026-04-01"))
        );

        TaskResponse completed = taskService.update(
                created.id(),
                new UpdateTaskRequest("Task", null, true, LocalDate.parse("2026-04-01"))
        );
        assertNotNull(completed.completedDate());

        TaskResponse reopened = taskService.update(
                created.id(),
                new UpdateTaskRequest("Task", null, false, LocalDate.parse("2026-04-02"))
        );
        assertFalse(reopened.completed());
        assertEquals(LocalDate.parse("2026-04-02"), reopened.dueDate());
        assertNull(reopened.completedDate());
    }

    @Test
    void shouldFilterCompletedTasksByDefaultAndIncludeWhenRequested() {
        TaskResponse active = taskService.create(
                new CreateTaskRequest("Active", null, null)
        );
        TaskResponse toComplete = taskService.create(
                new CreateTaskRequest("To complete", null, null)
        );
        taskService.update(
                toComplete.id(),
                new UpdateTaskRequest("To complete", null, true, null)
        );

        assertTrue(taskService.findAll().stream().anyMatch(task -> task.id().equals(active.id())));
        assertFalse(taskService.findAll().stream().anyMatch(task -> task.id().equals(toComplete.id())));

        assertTrue(taskService.findAll(true).stream().anyMatch(task -> task.id().equals(active.id())));
        assertTrue(taskService.findAll(true).stream().anyMatch(task -> task.id().equals(toComplete.id())));
    }

    @Test
    void shouldThrowForUnknownTask() {
        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.findById("missing")
        );
    }

    @Test
    void shouldThrowWhenUpdatingUnknownTask() {
        assertThrows(
                TaskNotFoundException.class,
                () -> taskService.update(
                        "missing",
                        new UpdateTaskRequest("Title", "Description", false, null)
                )
        );
    }
}
