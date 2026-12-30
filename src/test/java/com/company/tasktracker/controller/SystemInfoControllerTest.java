package com.company.tasktracker.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SystemInfoController.class)
@ResourceLock(Resources.SYSTEM_PROPERTIES)
class SystemInfoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private String originalProfile;

    @BeforeEach
    void saveProfile() {
        originalProfile = System.getProperty("spring.profiles.active");
    }

    @AfterEach
    void restoreProfile() {
        if (originalProfile == null) {
            System.clearProperty("spring.profiles.active");
        } else {
            System.setProperty("spring.profiles.active", originalProfile);
        }
    }

    @Test
    void returnsConfiguredSystemProperties() throws Exception {
        System.setProperty("spring.profiles.active", "test-profile");

        mockMvc.perform(get("/api/system"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.javaVersion").value(System.getProperty("java.version")))
                .andExpect(jsonPath("$.springProfile").value("test-profile"));
    }

    @Test
    void returnsDefaultWhenProfilePropertyIsAbsent() throws Exception {
        System.clearProperty("spring.profiles.active");

        mockMvc.perform(get("/api/system"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.javaVersion").value(System.getProperty("java.version")))
                .andExpect(jsonPath("$.springProfile").value("default"));
    }
}
