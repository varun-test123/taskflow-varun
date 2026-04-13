package com.example.task_flow.dto.project;

import com.example.task_flow.dto.task.TaskResponse;
import com.example.task_flow.entity.Project;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {
    private UUID id;
    private String name;
    private String description;
    private UUID ownerId;
    private String ownerName;
    private Instant createdAt;
    private List<TaskResponse> tasks;

    public static ProjectResponse fromEntity(Project project) {
        ProjectResponse resp = new ProjectResponse();
        resp.setId(project.getId());
        resp.setName(project.getName());
        resp.setDescription(project.getDescription());
        resp.setOwnerId(project.getOwner().getId());
        resp.setOwnerName(project.getOwner().getName());
        resp.setCreatedAt(project.getCreatedAt());
        return resp;
    }

    public static ProjectResponse fromEntityWithTasks(Project project) {
        ProjectResponse resp = fromEntity(project);
        resp.setTasks(project.getTasks().stream()
                .map(TaskResponse::fromEntity)
                .toList());
        return resp;
    }
}
