package com.company.tasktracker.mapper;

import com.company.tasktracker.domain.TaskEntity;
import com.company.tasktracker.dto.TaskResponse;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskResponse toResponse(TaskEntity entity) {
        return new TaskResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.isCompleted(),
                entity.getDueDate(),
                entity.getCompletedDate(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
