package com.example.task_flow.dto.task;

import com.example.task_flow.entity.Task;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskResponse {
    private UUID id;
    private String title;
    private String description;
    private String status;
    private String priority;
    private UUID projectId;
    private UUID assigneeId;
    private String assigneeName;
    private LocalDate dueDate;
    private Instant createdAt;
    private Instant updatedAt;

    public static TaskResponse fromEntity(Task task) {
        TaskResponse resp = new TaskResponse();
        resp.setId(task.getId());
        resp.setTitle(task.getTitle());
        resp.setDescription(task.getDescription());
        resp.setStatus(task.getStatus().getValue());
        resp.setPriority(task.getPriority().getValue());
        resp.setProjectId(task.getProject().getId());
        if (task.getAssignee() != null) {
            resp.setAssigneeId(task.getAssignee().getId());
            resp.setAssigneeName(task.getAssignee().getName());
        }
        resp.setDueDate(task.getDueDate());
        resp.setCreatedAt(task.getCreatedAt());
        resp.setUpdatedAt(task.getUpdatedAt());
        return resp;
    }
}
