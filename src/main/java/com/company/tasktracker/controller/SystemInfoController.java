package com.company.tasktracker.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class SystemInfoController {

    @GetMapping("/api/system")
    public ResponseEntity<Map<String, String>> getSystemInfo() {

        return ResponseEntity.ok(Map.of(
                "javaVersion", System.getProperty("java.version"),
                "springProfile", System.getProperty("spring.profiles.active", "default")
        ));
    }
}