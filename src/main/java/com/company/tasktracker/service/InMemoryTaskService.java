package com.company.tasktracker.service;

import com.company.tasktracker.dto.CreateTaskRequest;
import com.company.tasktracker.dto.TaskResponse;
import com.company.tasktracker.dto.UpdateTaskRequest;
import com.company.tasktracker.exception.TaskNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class InMemoryTaskService implements TaskService {

    private final ConcurrentHashMap<String, TaskResponse> tasks =
            new ConcurrentHashMap<>();

    @Override
    public TaskResponse create(CreateTaskRequest request) {
        String id = UUID.randomUUID().toString();
        Instant now = Instant.now();

        TaskResponse task = new TaskResponse(
                id,
                request.title(),
                request.description(),
                false,
                now,
                now
        );

        tasks.put(id, task);
        return task;
    }

    @Override
    public List<TaskResponse> findAll() {
        return tasks.values()
                .stream()
                .sorted(Comparator.comparing(TaskResponse::createdAt).reversed())
                .toList();
    }

    @Override
    public TaskResponse findById(String id) {
        TaskResponse task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }

    @Override
    public TaskResponse update(String id, UpdateTaskRequest request) {
        TaskResponse existing = findById(id);
        TaskResponse updated = new TaskResponse(
                existing.id(),
                request.title(),
                request.description(),
                request.completed(),
                existing.createdAt(),
                Instant.now()
        );

        tasks.put(id, updated);
        return updated;
    }

    @Override
    public void delete(String id) {
        TaskResponse removed = tasks.remove(id);
        if (removed == null) {
            throw new TaskNotFoundException(id);
        }
    }
}