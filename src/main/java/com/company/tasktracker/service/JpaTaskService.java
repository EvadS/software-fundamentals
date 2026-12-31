package com.company.tasktracker.service;

import com.company.tasktracker.domain.TaskEntity;
import com.company.tasktracker.dto.CreateTaskRequest;
import com.company.tasktracker.dto.TaskResponse;
import com.company.tasktracker.dto.UpdateTaskRequest;
import com.company.tasktracker.exception.TaskNotFoundException;
import com.company.tasktracker.mapper.TaskMapper;
import com.company.tasktracker.repository.TaskRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class JpaTaskService implements TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public JpaTaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    @Transactional
    public TaskResponse create(CreateTaskRequest request) {
        Instant now = Instant.now();
        TaskEntity entity = new TaskEntity(
                UUID.randomUUID().toString(),
                request.title(),
                request.description(),
                false,
                request.dueDate(),
                null,
                now,
                now
        );
        TaskEntity saved = taskRepository.save(entity);
        return taskMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> findAll(boolean includeCompleted) {
        List<TaskEntity> tasks = includeCompleted
                ? taskRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                : taskRepository.findByCompletedFalse(Sort.by(Sort.Direction.DESC, "createdAt"));
        return tasks
                .stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse findById(String id) {
        TaskEntity task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        return taskMapper.toResponse(task);
    }

    @Override
    @Transactional
    public TaskResponse update(String id, UpdateTaskRequest request) {
        TaskEntity task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        task.updateFrom(
                request.title(),
                request.description(),
                request.completed(),
                request.dueDate(),
                request.completed() ? LocalDate.now() : null,
                Instant.now()
        );

        TaskEntity saved = taskRepository.save(task);
        return taskMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(String id) {
        TaskEntity task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        taskRepository.delete(task);
    }
}
