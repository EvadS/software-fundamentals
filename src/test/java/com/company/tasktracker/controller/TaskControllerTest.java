package com.company.tasktracker.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldCreateTask() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Write tests",
                                  "description": "Cover REST API",
                                  "dueDate": "2026-02-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Write tests"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.dueDate").value("2026-02-01"))
                .andExpect(jsonPath("$.completedDate").isEmpty());
    }

    @Test
    void shouldRejectBlankTitle() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "description": "Invalid task"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/tasks/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldDeleteTask() throws Exception {
        String location = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Task to delete"
                                }
                                """))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        if (location == null) {
            throw new AssertionError("Location header is missing");
        }

        String id = location.substring(location.lastIndexOf('/') + 1);

        mockMvc.perform(delete("/api/tasks/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateTask() throws Exception {
        String location = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Initial title"
                                }
                                """))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        if (location == null) {
            throw new AssertionError("Location header is missing");
        }

        String id = location.substring(location.lastIndexOf('/') + 1);

        mockMvc.perform(put("/api/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Completed title",
                                  "description": "Updated",
                                  "completed": true,
                                  "dueDate": "2026-03-10"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Completed title"))
                .andExpect(jsonPath("$.completed").value(true))
                .andExpect(jsonPath("$.dueDate").value("2026-03-10"))
                .andExpect(jsonPath("$.completedDate").isNotEmpty());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingUnknownTask() throws Exception {
        mockMvc.perform(put("/api/tasks/missing")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Missing task",
                                  "description": "Should not be created",
                                  "completed": false
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        mockMvc.perform(get("/api/tasks/missing"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnOnlyIncompleteTasksByDefault() throws Exception {
        String activeId = createTaskAndExtractId("Active task");
        String completedId = createTaskAndExtractId("Completed task");

        mockMvc.perform(put("/api/tasks/" + completedId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Completed task",
                                  "description": null,
                                  "completed": true
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(hasItem(activeId)))
                .andExpect(jsonPath("$[*].id").value(not(hasItem(completedId))));
    }

    @Test
    void shouldIncludeCompletedTasksWhenRequested() throws Exception {
        String activeId = createTaskAndExtractId("Another active task");
        String completedId = createTaskAndExtractId("Another completed task");

        mockMvc.perform(put("/api/tasks/" + completedId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Another completed task",
                                  "description": null,
                                  "completed": true
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/tasks?includeCompleted=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id").value(hasItem(activeId)))
                .andExpect(jsonPath("$[*].id").value(hasItem(completedId)));
    }

    private String createTaskAndExtractId(String title) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "%s"
                                }
                                """.formatted(title)))
                .andExpect(status().isCreated())
                .andReturn();

        String location = result.getResponse().getHeader("Location");
        if (location == null) {
            throw new AssertionError("Location header is missing");
        }
        return location.substring(location.lastIndexOf('/') + 1);
    }
}