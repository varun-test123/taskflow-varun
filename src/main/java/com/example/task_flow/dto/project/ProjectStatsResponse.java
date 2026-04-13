package com.example.task_flow.dto.project;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectStatsResponse {
    private UUID projectId;
    private Map<String, Long> byStatus;
    private Map<String, AssigneeStats> byAssignee;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssigneeStats {
        private String name;
        private long taskCount;
    }
}
