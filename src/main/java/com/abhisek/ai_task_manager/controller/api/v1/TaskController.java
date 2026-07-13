package com.abhisek.ai_task_manager.controller.api.v1;

import com.abhisek.ai_task_manager.constant.ApiConstants;
import com.abhisek.ai_task_manager.domain.entity.TaskPriority;
import com.abhisek.ai_task_manager.domain.entity.TaskStatus;
import com.abhisek.ai_task_manager.dto.request.CreateTaskRequest;
import com.abhisek.ai_task_manager.dto.request.UpdateTaskRequest;
import com.abhisek.ai_task_manager.dto.request.UpdateTaskStatusRequest;
import com.abhisek.ai_task_manager.dto.response.TaskResponse;
import com.abhisek.ai_task_manager.service.TaskService;
import com.abhisek.ai_task_manager.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> create(
            @Valid @RequestBody CreateTaskRequest request
    ) {
        log.debug("Creating new task");

        TaskResponse response = taskService.create(request);
        log.info("Task created with ID: {}", response.getId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, ApiConstants.TASK_CREATED));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<TaskResponse>>> getAll(
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        log.debug("Fetching tasks with status: {}, priority: {}, search: {}", status, priority, search);

        Page<TaskResponse> response = taskService.getAll(status, priority, search, pageable);

        return ResponseEntity.ok(
                ApiResponse.success(response, ApiConstants.TASKS_FETCHED)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getById(
            @PathVariable UUID id
    ) {
        log.debug("Fetching task with ID: {}", id);

        TaskResponse response = taskService.getById(id);

        return ResponseEntity.ok(
                ApiResponse.success(response, ApiConstants.TASK_FETCHED)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTaskRequest request
    ) {
        log.debug("Updating task with ID: {}", id);

        TaskResponse response = taskService.update(id, request);
        log.info("Task {} updated successfully", id);

        return ResponseEntity.ok(
                ApiResponse.success(response, ApiConstants.TASK_UPDATED)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTaskStatusRequest request
    ) {
        log.debug("Updating status of task {} to {}", id, request.getStatus());

        TaskResponse response = taskService.updateStatus(id, request.getStatus());
        log.info("Task {} status updated to {}", id, request.getStatus());

        return ResponseEntity.ok(
                ApiResponse.success(response, ApiConstants.TASK_UPDATED)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id
    ) {
        log.debug("Deleting task with ID: {}", id);

        taskService.delete(id);
        log.info("Task {} deleted successfully", id);

        return ResponseEntity.ok(
                ApiResponse.success(null, ApiConstants.TASK_DELETED)
        );
    }
}
