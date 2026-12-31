package com.company.tasktracker.service;

import com.company.tasktracker.dto.CreateTaskRequest;
import com.company.tasktracker.dto.TaskResponse;
import com.company.tasktracker.dto.UpdateTaskRequest;

import java.util.List;

public interface TaskService {

    TaskResponse create(CreateTaskRequest request);

    default List<TaskResponse> findAll() {
        return findAll(false);
    }

    List<TaskResponse> findAll(boolean includeCompleted);

    TaskResponse findById(String id);

    TaskResponse update(String id, UpdateTaskRequest request);

    void delete(String id);
}