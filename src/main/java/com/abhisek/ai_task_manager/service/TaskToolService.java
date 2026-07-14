package com.abhisek.ai_task_manager.service;

import com.abhisek.ai_task_manager.domain.entity.TaskPriority;
import com.abhisek.ai_task_manager.domain.entity.TaskStatus;
import com.abhisek.ai_task_manager.dto.request.CreateTaskRequest;
import com.abhisek.ai_task_manager.dto.response.TaskResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskToolService {

    private final TaskService taskService;

    @Tool(description = "Create a new task. Returns the created task with id and timestamps.")
    public String createTask(
            @ToolParam(description = "Task title (required, max 200 chars)") String title,
            @ToolParam(description = "Task description (optional)") String description,
            @ToolParam(description = "Task priority: LOW, MEDIUM, HIGH (default: MEDIUM)") String priority,
            @ToolParam(description = "Due date in YYYY-MM-DD format (optional)") String dueDate
    ) {
        log.debug("Tool: creating task with title: {}", title);

        try {
            TaskPriority priorityEnum = priority != null && !priority.isBlank()
                    ? TaskPriority.valueOf(priority.toUpperCase())
                    : TaskPriority.MEDIUM;

            LocalDate dueDateParsed = null;
            if (dueDate != null && !dueDate.isBlank()) {
                try {
                    dueDateParsed = LocalDate.parse(dueDate);
                } catch (DateTimeParseException e) {
                    return "Error: Due date must be in YYYY-MM-DD format";
                }
            }

            CreateTaskRequest request = new CreateTaskRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setPriority(priorityEnum);
            request.setDueDate(dueDateParsed);

            TaskResponse created = taskService.create(request);
            return formatTaskResponse("Created task", created);
        } catch (IllegalArgumentException e) {
            return "Error: Invalid priority. Use LOW, MEDIUM, or HIGH.";
        } catch (Exception e) {
            log.error("Failed to create task", e);
            return "Error: Failed to create task: " + e.getMessage();
        }
    }

    @Tool(description = "List tasks with optional filters. Returns paginated list of tasks.")
    public String listTasks(
            @ToolParam(description = "Filter by status: TODO, IN_PROGRESS, DONE (optional)") String status,
            @ToolParam(description = "Filter by priority: LOW, MEDIUM, HIGH (optional)") String priority,
            @ToolParam(description = "Search in title and description (optional)") String search,
            @ToolParam(description = "Page number (0-indexed, default: 0)") Integer page
    ) {
        log.debug("Tool: listing tasks with status={}, priority={}, search={}", status, priority, search);

        try {
            int pageNum = page != null && page >= 0 ? page : 0;
            TaskStatus statusEnum = status != null && !status.isBlank()
                    ? TaskStatus.valueOf(status.toUpperCase())
                    : null;
            TaskPriority priorityEnum = priority != null && !priority.isBlank()
                    ? TaskPriority.valueOf(priority.toUpperCase())
                    : null;

            Page<TaskResponse> result = taskService.getAll(
                    statusEnum,
                    priorityEnum,
                    search,
                    PageRequest.of(pageNum, 20)
            );

            if (result.isEmpty()) {
                return "No tasks found.";
            }

            String tasksList = result.getContent().stream()
                    .map(t -> String.format(
                            "- [%s] %s (priority: %s, due: %s)",
                            t.getStatus(),
                            t.getTitle(),
                            t.getPriority(),
                            t.getDueDate() != null ? t.getDueDate() : "none"
                    ))
                    .collect(Collectors.joining("\n"));

            return String.format(
                    "Found %d tasks (page %d of %d):\n%s",
                    result.getTotalElements(),
                    result.getNumber() + 1,
                    result.getTotalPages(),
                    tasksList
            );
        } catch (IllegalArgumentException e) {
            return "Error: Invalid filter values. Status must be TODO, IN_PROGRESS, or DONE. Priority must be LOW, MEDIUM, or HIGH.";
        } catch (Exception e) {
            log.error("Failed to list tasks", e);
            return "Error: Failed to list tasks: " + e.getMessage();
        }
    }

    @Tool(description = "Get details of a specific task by id.")
    public String getTask(
            @ToolParam(description = "Task ID (UUID)") String id
    ) {
        log.debug("Tool: getting task: {}", id);

        try {
            TaskResponse task = taskService.getById(java.util.UUID.fromString(id));
            return formatTaskResponse("Task details", task);
        } catch (IllegalArgumentException e) {
            return "Error: Invalid task ID format.";
        } catch (com.abhisek.ai_task_manager.exception.ResourceNotFoundException e) {
            return "Error: Task not found.";
        } catch (Exception e) {
            log.error("Failed to get task", e);
            return "Error: Failed to get task: " + e.getMessage();
        }
    }

    @Tool(description = "Update task status. Returns updated task.")
    public String updateTaskStatus(
            @ToolParam(description = "Task ID (UUID)") String id,
            @ToolParam(description = "New status: TODO, IN_PROGRESS, DONE") String status
    ) {
        log.debug("Tool: updating task {} status to {}", id, status);

        try {
            TaskStatus statusEnum = TaskStatus.valueOf(status.toUpperCase());
            TaskResponse updated = taskService.updateStatus(java.util.UUID.fromString(id), statusEnum);
            return formatTaskResponse("Updated task status", updated);
        } catch (IllegalArgumentException e) {
            return "Error: Invalid task ID or status. Status must be TODO, IN_PROGRESS, or DONE.";
        } catch (com.abhisek.ai_task_manager.exception.ResourceNotFoundException e) {
            return "Error: Task not found.";
        } catch (Exception e) {
            log.error("Failed to update task status", e);
            return "Error: Failed to update task: " + e.getMessage();
        }
    }

    @Tool(description = "Delete a task by id.")
    public String deleteTask(
            @ToolParam(description = "Task ID (UUID)") String id
    ) {
        log.debug("Tool: deleting task: {}", id);

        try {
            taskService.delete(java.util.UUID.fromString(id));
            return "Task deleted successfully.";
        } catch (IllegalArgumentException e) {
            return "Error: Invalid task ID format.";
        } catch (com.abhisek.ai_task_manager.exception.ResourceNotFoundException e) {
            return "Error: Task not found.";
        } catch (Exception e) {
            log.error("Failed to delete task", e);
            return "Error: Failed to delete task: " + e.getMessage();
        }
    }

    private String formatTaskResponse(String header, TaskResponse task) {
        return String.format(
                "%s:\n- ID: %s\n- Title: %s\n- Status: %s\n- Priority: %s\n- Description: %s\n- Due: %s",
                header,
                task.getId(),
                task.getTitle(),
                task.getStatus(),
                task.getPriority(),
                task.getDescription() != null ? task.getDescription() : "(none)",
                task.getDueDate() != null ? task.getDueDate() : "(none)"
        );
    }
}
