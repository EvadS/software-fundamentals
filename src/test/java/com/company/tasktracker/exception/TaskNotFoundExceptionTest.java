package com.company.tasktracker.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskNotFoundExceptionTest {

    @Test
    void shouldContainMissingTaskIdInMessage() {
        TaskNotFoundException exception = new TaskNotFoundException("missing-id");

        assertEquals("Task not found: missing-id", exception.getMessage());
    }
}
