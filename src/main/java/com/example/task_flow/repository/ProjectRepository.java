package com.example.task_flow.repository;

import com.example.task_flow.entity.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    @Query("SELECT DISTINCT p FROM Project p JOIN FETCH p.owner LEFT JOIN p.tasks t " +
           "WHERE p.owner.id = :userId OR t.assignee.id = :userId")
    Page<Project> findProjectsByUserInvolvement(@Param("userId") UUID userId, Pageable pageable);

    @Query("SELECT p FROM Project p JOIN FETCH p.owner LEFT JOIN FETCH p.tasks WHERE p.id = :id")
    Optional<Project> findByIdWithTasksAndOwner(@Param("id") UUID id);
}
