package com.infiniteforce.gym.controller;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @PersistenceContext
    private EntityManager entityManager;

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", "infinite-force-gym-backend");
        body.put("timestamp", Instant.now().toString());

        try {
            entityManager.createNativeQuery("SELECT 1").getSingleResult();
            body.put("success", true);
            body.put("status", "UP");
            body.put("database", "CONNECTED");
            return ResponseEntity.ok(body);
        } catch (Exception ex) {
            body.put("success", false);
            body.put("status", "DEGRADED");
            body.put("database", "DISCONNECTED");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body);
        }
    }
}
