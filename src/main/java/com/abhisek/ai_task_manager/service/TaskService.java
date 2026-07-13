package com.abhisek.ai_task_manager.service;

import com.abhisek.ai_task_manager.domain.entity.TaskPriority;
import com.abhisek.ai_task_manager.domain.entity.TaskStatus;
import com.abhisek.ai_task_manager.dto.request.CreateTaskRequest;
import com.abhisek.ai_task_manager.dto.request.UpdateTaskRequest;
import com.abhisek.ai_task_manager.dto.response.TaskResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface TaskService {

    TaskResponse create(CreateTaskRequest request);

    TaskResponse getById(UUID id);

    Page<TaskResponse> getAll(TaskStatus status, TaskPriority priority, String search, Pageable pageable);

    TaskResponse update(UUID id, UpdateTaskRequest request);

    TaskResponse updateStatus(UUID id, TaskStatus status);

    void delete(UUID id);
}
