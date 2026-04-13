package com.example.task_flow.service;

import com.example.task_flow.dto.project.*;
import com.example.task_flow.entity.Project;
import com.example.task_flow.entity.User;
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

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<ProjectResponse> listProjects(UUID userId, int page, int limit) {
        Pageable pageable = PageRequest.of(page, limit, Sort.by("createdAt").descending());
        return projectRepository.findProjectsByUserInvolvement(userId, pageable)
                .map(ProjectResponse::fromEntity);
    }

    @Transactional
    public ProjectResponse createProject(UUID userId, CreateProjectRequest request) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user not found"));

        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .owner(owner)
                .build();

        project = projectRepository.save(project);
        log.info("Project created: {} by user {}", project.getId(), userId);
        return ProjectResponse.fromEntity(project);
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(UUID projectId) {
        Project project = projectRepository.findByIdWithTasksAndOwner(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("project not found"));
        return ProjectResponse.fromEntityWithTasks(project);
    }

    @Transactional
    public ProjectResponse updateProject(UUID userId, UUID projectId, UpdateProjectRequest request) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("project not found"));

        if (!project.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("only the project owner can update this project");
        }

        if (request.getName() != null) {
            project.setName(request.getName());
        }
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }

        project = projectRepository.save(project);
        log.info("Project updated: {} by user {}", projectId, userId);
        return ProjectResponse.fromEntity(project);
    }

    @Transactional
    public void deleteProject(UUID userId, UUID projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("project not found"));

        if (!project.getOwner().getId().equals(userId)) {
            throw new ForbiddenException("only the project owner can delete this project");
        }

        projectRepository.delete(project);
        log.info("Project deleted: {} by user {}", projectId, userId);
    }

    @Transactional(readOnly = true)
    public ProjectStatsResponse getProjectStats(UUID projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResourceNotFoundException("project not found");
        }

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Object[] row : taskRepository.countByStatusForProject(projectId)) {
            byStatus.put(row[0].toString(), (Long) row[1]);
        }

        Map<String, ProjectStatsResponse.AssigneeStats> byAssignee = new LinkedHashMap<>();
        for (Object[] row : taskRepository.countByAssigneeForProject(projectId)) {
            byAssignee.put(row[0].toString(),
                    new ProjectStatsResponse.AssigneeStats((String) row[1], (Long) row[2]));
        }

        return new ProjectStatsResponse(projectId, byStatus, byAssignee);
    }
}
