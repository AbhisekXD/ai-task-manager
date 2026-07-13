package com.abhisek.ai_task_manager.domain.mapper;

import com.abhisek.ai_task_manager.domain.entity.Task;
import com.abhisek.ai_task_manager.domain.entity.TaskPriority;
import com.abhisek.ai_task_manager.domain.entity.TaskStatus;
import com.abhisek.ai_task_manager.dto.request.CreateTaskRequest;
import com.abhisek.ai_task_manager.dto.response.TaskResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaskMapper implements BaseMapper<Task, TaskResponse> {

    @Override
    public TaskResponse toDto(Task entity) {
        if (entity == null) {
            return null;
        }
        return TaskResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .description(entity.getDescription())
                .status(entity.getStatus())
                .priority(entity.getPriority())
                .dueDate(entity.getDueDate())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    @Override
    public Task toEntity(TaskResponse dto) {
        if (dto == null) {
            return null;
        }
        return Task.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .description(dto.getDescription())
                .status(dto.getStatus())
                .priority(dto.getPriority())
                .dueDate(dto.getDueDate())
                .createdAt(dto.getCreatedAt())
                .updatedAt(dto.getUpdatedAt())
                .build();
    }

    public Task toEntityFromRequest(CreateTaskRequest request) {
        if (request == null) {
            return null;
        }
        return Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(TaskStatus.TODO)
                .priority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM)
                .dueDate(request.getDueDate())
                .build();
    }

    @Override
    public List<TaskResponse> toDtoList(List<Task> entities) {
        if (entities == null) {
            return null;
        }
        return entities.stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<Task> toEntityList(List<TaskResponse> dtos) {
        if (dtos == null) {
            return null;
        }
        return dtos.stream()
                .map(this::toEntity)
                .toList();
    }
}
