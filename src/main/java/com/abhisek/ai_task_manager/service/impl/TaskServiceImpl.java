package com.abhisek.ai_task_manager.service.impl;

import com.abhisek.ai_task_manager.constant.ApiConstants;
import com.abhisek.ai_task_manager.domain.entity.Task;
import com.abhisek.ai_task_manager.domain.entity.TaskPriority;
import com.abhisek.ai_task_manager.domain.entity.TaskStatus;
import com.abhisek.ai_task_manager.domain.mapper.TaskMapper;
import com.abhisek.ai_task_manager.domain.repository.TaskRepository;
import com.abhisek.ai_task_manager.domain.repository.TaskSpecifications;
import com.abhisek.ai_task_manager.dto.request.CreateTaskRequest;
import com.abhisek.ai_task_manager.dto.request.UpdateTaskRequest;
import com.abhisek.ai_task_manager.dto.response.TaskResponse;
import com.abhisek.ai_task_manager.exception.ResourceNotFoundException;
import com.abhisek.ai_task_manager.service.TaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository repository;
    private final TaskMapper mapper;

    @Override
    @Transactional
    public TaskResponse create(CreateTaskRequest request) {
        log.debug("Creating new task with title: {}", request.getTitle());

        Task task = mapper.toEntityFromRequest(request);
        // saveAndFlush (not save): forces the INSERT immediately so Hibernate's
        // @CreationTimestamp/@UpdateTimestamp are populated on the returned entity
        // instead of staying null until the transaction commits.
        Task saved = repository.saveAndFlush(task);
        log.info("Task created with ID: {}", saved.getId());

        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getById(UUID id) {
        log.debug("Fetching task with ID: {}", id);

        Task task = findTaskOrThrow(id);

        return mapper.toDto(task);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TaskResponse> getAll(TaskStatus status, TaskPriority priority, String search, Pageable pageable) {
        log.debug("Fetching tasks with status: {}, priority: {}, search: {}", status, priority, search);

        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();

        Page<Task> tasks = repository.findAll(
                TaskSpecifications.withFilters(status, priority, normalizedSearch), pageable
        );
        log.debug("Found {} tasks", tasks.getTotalElements());

        return tasks.map(mapper::toDto);
    }

    @Override
    @Transactional
    public TaskResponse update(UUID id, UpdateTaskRequest request) {
        log.debug("Updating task with ID: {}", id);

        Task task = findTaskOrThrow(id);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        Task updated = repository.saveAndFlush(task);
        log.info("Task {} updated successfully", id);

        return mapper.toDto(updated);
    }

    @Override
    @Transactional
    public TaskResponse updateStatus(UUID id, TaskStatus status) {
        log.debug("Updating status of task {} to {}", id, status);

        Task task = findTaskOrThrow(id);
        task.setStatus(status);

        Task updated = repository.saveAndFlush(task);
        log.info("Task {} status updated to {}", id, status);

        return mapper.toDto(updated);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        log.debug("Deleting task with ID: {}", id);

        if (!repository.existsById(id)) {
            log.warn("Task not found with ID: {}", id);
            throw new ResourceNotFoundException(ApiConstants.TASK_NOT_FOUND);
        }

        repository.deleteById(id);
        log.info("Task {} deleted", id);
    }

    private Task findTaskOrThrow(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Task not found with ID: {}", id);
                    return new ResourceNotFoundException(ApiConstants.TASK_NOT_FOUND);
                });
    }
}
