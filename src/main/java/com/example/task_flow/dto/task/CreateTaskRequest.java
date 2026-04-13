package com.example.task_flow.dto.task;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskRequest {

    @NotBlank(message = "is required")
    private String title;

    private String description;
    private String status;
    private String priority;
    private UUID assigneeId;
    private LocalDate dueDate;
}
