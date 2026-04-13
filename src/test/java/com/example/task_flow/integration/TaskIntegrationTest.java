package com.example.task_flow.integration;

import com.example.task_flow.dto.auth.RegisterRequest;
import com.example.task_flow.dto.project.CreateProjectRequest;
import com.example.task_flow.dto.task.CreateTaskRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;
    private String projectId;

    @BeforeEach
    void setUp() throws Exception {
        String uniqueEmail = "tasktest" + System.nanoTime() + "@example.com";
        RegisterRequest registerRequest = new RegisterRequest("Task Tester", uniqueEmail, "password123");
        MvcResult authResult = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String authBody = authResult.getResponse().getContentAsString();
        token = objectMapper.readTree(authBody).get("token").asText();

        CreateProjectRequest projectRequest = new CreateProjectRequest("Test Project", "desc");
        MvcResult projectResult = mockMvc.perform(post("/projects")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(projectRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        String projectBody = projectResult.getResponse().getContentAsString();
        projectId = objectMapper.readTree(projectBody).get("id").asText();
    }

    @Test
    void createTask_withValidData_returns201() throws Exception {
        CreateTaskRequest taskRequest = new CreateTaskRequest("New Task", "Task description", "todo", "high", null, null);

        mockMvc.perform(post("/projects/" + projectId + "/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(taskRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("New Task"))
                .andExpect(jsonPath("$.status").value("todo"))
                .andExpect(jsonPath("$.priority").value("high"));
    }

    @Test
    void listTasks_withStatusFilter_returnsFiltered() throws Exception {
        CreateTaskRequest todoTask = new CreateTaskRequest("Todo Task", null, "todo", "medium", null, null);
        CreateTaskRequest doneTask = new CreateTaskRequest("Done Task", null, "done", "low", null, null);

        mockMvc.perform(post("/projects/" + projectId + "/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(todoTask)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/projects/" + projectId + "/tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doneTask)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/projects/" + projectId + "/tasks?status=todo")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].status").value("todo"));
    }

    @Test
    void accessProtectedEndpoint_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/projects"))
                .andExpect(status().isUnauthorized());
    }
}
