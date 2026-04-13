package com.example.task_flow.service;

import com.example.task_flow.dto.task.CreateTaskRequest;
import com.example.task_flow.dto.task.TaskResponse;
import com.example.task_flow.dto.task.UpdateTaskRequest;
import com.example.task_flow.entity.*;
import com.example.task_flow.exception.BadRequestException;
import com.example.task_flow.exception.ForbiddenException;
import com.example.task_flow.exception.ResourceNotFoundException;
import com.example.task_flow.repository.ProjectRepository;
import com.example.task_flow.repository.TaskRepository;
import com.example.task_flow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<TaskResponse> listTasks(UUID projectId, String statusFilter, String assigneeFilter,
                                         int page, int limit) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("project not found");
        }

        Pageable pageable = PageRequest.of(page, limit, Sort.by("createdAt").descending());

        TaskStatus status = null;
        UUID assigneeId = null;

        if (statusFilter != null && !statusFilter.isBlank()) {
            try {
                status = TaskStatus.fromValue(statusFilter);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("validation failed",
                        Map.of("status", "must be one of: todo, in_progress, done"));
            }
        }

        if (assigneeFilter != null && !assigneeFilter.isBlank()) {
            try {
                assigneeId = UUID.fromString(assigneeFilter);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("validation failed",
                        Map.of("assignee", "must be a valid UUID"));
            }
        }

        Page<Task> tasks;
        if (status != null && assigneeId != null) {
            tasks = taskRepository.findByProjectIdAndStatusAndAssigneeId(projectId, status, assigneeId, pageable);
        } else if (status != null) {
            tasks = taskRepository.findByProjectIdAndStatus(projectId, status, pageable);
        } else if (assigneeId != null) {
            tasks = taskRepository.findByProjectIdAndAssigneeId(projectId, assigneeId, pageable);
        } else {
            tasks = taskRepository.findByProjectId(projectId, pageable);
        }

        return tasks.map(TaskResponse::fromEntity);
    }

    @Transactional
    public TaskResponse createTask(UUID userId, UUID projectId, CreateTaskRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("project not found"));

        TaskStatus status = TaskStatus.TODO;
        if (request.getStatus() != null) {
            try {
                status = TaskStatus.fromValue(request.getStatus());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("validation failed",
                        Map.of("status", "must be one of: todo, in_progress, done"));
            }
        }

        TaskPriority priority = TaskPriority.MEDIUM;
        if (request.getPriority() != null) {
            try {
                priority = TaskPriority.fromValue(request.getPriority());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("validation failed",
                        Map.of("priority", "must be one of: low, medium, high"));
            }
        }

        User assignee = null;
        if (request.getAssigneeId() != null) {
            assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new BadRequestException("validation failed",
                            Map.of("assignee_id", "user not found")));
        }

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(status)
                .priority(priority)
                .project(project)
                .assignee(assignee)
                .dueDate(request.getDueDate())
                .build();

        task = taskRepository.save(task);
        log.info("Task created: {} in project {} by user {}", task.getId(), projectId, userId);
        return TaskResponse.fromEntity(task);
    }

    @Transactional
    public TaskResponse updateTask(UUID userId, UUID taskId, UpdateTaskRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("task not found"));

        if (request.getTitle() != null) {
            task.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            task.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            try {
                task.setStatus(TaskStatus.fromValue(request.getStatus()));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("validation failed",
                        Map.of("status", "must be one of: todo, in_progress, done"));
            }
        }
        if (request.getPriority() != null) {
            try {
                task.setPriority(TaskPriority.fromValue(request.getPriority()));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("validation failed",
                        Map.of("priority", "must be one of: low, medium, high"));
            }
        }
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new BadRequestException("validation failed",
                            Map.of("assignee_id", "user not found")));
            task.setAssignee(assignee);
        }
        if (request.getDueDate() != null) {
            task.setDueDate(request.getDueDate());
        }

        task = taskRepository.save(task);
        log.info("Task updated: {} by user {}", taskId, userId);
        return TaskResponse.fromEntity(task);
    }

    @Transactional
    public void deleteTask(UUID userId, UUID taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("task not found"));

        boolean isProjectOwner = task.getProject().getOwner().getId().equals(userId);
        // Allow deletion by project owner
        if (!isProjectOwner) {
            throw new ForbiddenException("only the project owner can delete this task");
        }

        taskRepository.delete(task);
        log.info("Task deleted: {} by user {}", taskId, userId);
    }
}
