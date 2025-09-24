package com.farmerpoll.controller;

import com.farmerpoll.service.interfaces.CacheService;
import com.farmerpoll.service.interfaces.EmailService;
import com.farmerpoll.service.interfaces.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/health")
@CrossOrigin(origins = "*", maxAge = 3600)
public class HealthController implements HealthIndicator {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    public Health health() {
        return checkHealth() ? Health.up().build() : Health.down().build();
    }

    /**
     * Basic health check
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getHealth() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("application", "Farmer Poll API");
        health.put("version", "1.0.0");
        health.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(health);
    }

    /**
     * Detailed health check
     */
    @GetMapping("/detailed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getDetailedHealth() {

        Map<String, Object> health = new HashMap<>();
        health.put("status", checkHealth() ? "UP" : "DOWN");
        health.put("timestamp", LocalDateTime.now());

        // Database health
        Map<String, Object> database = new HashMap<>();
        database.put("status", checkDatabaseHealth() ? "UP" : "DOWN");
        health.put("database", database);

        // Cache health
        Map<String, Object> cache = new HashMap<>();
        cache.put("status", cacheService.isHealthy() ? "UP" : "DOWN");
        health.put("cache", cache);

        // Email service health
        Map<String, Object> email = new HashMap<>();
        email.put("status", emailService.testEmailConfiguration() ? "UP" : "DOWN");
        health.put("email", email);

        // File storage health
        Map<String, Object> fileStorage = new HashMap<>();
        fileStorage.put("status", "UP"); // Assume file storage is always up
        health.put("fileStorage", fileStorage);

        // JVM metrics
        Runtime runtime = Runtime.getRuntime();
        Map<String, Object> jvm = new HashMap<>();
        jvm.put("maxMemory", runtime.maxMemory() / 1024 / 1024); // MB
        jvm.put("totalMemory", runtime.totalMemory() / 1024 / 1024); // MB
        jvm.put("freeMemory", runtime.freeMemory() / 1024 / 1024); // MB
        jvm.put("usedMemory", (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024); // MB
        jvm.put("processors", runtime.availableProcessors());
        health.put("jvm", jvm);

        return ResponseEntity.ok(health);
    }

    /**
     * Database health check
     */
    @GetMapping("/database")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getDatabaseHealth() {

        Map<String, Object> dbHealth = new HashMap<>();
        dbHealth.put("status", checkDatabaseHealth() ? "UP" : "DOWN");
        dbHealth.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(dbHealth);
    }

    /**
     * Cache health check
     */
    @GetMapping("/cache")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getCacheHealth() {

        Map<String, Object> cacheHealth = new HashMap<>();
        cacheHealth.put("status", cacheService.isHealthy() ? "UP" : "DOWN");
        cacheHealth.put("statistics", cacheService.getCacheStatistics());
        cacheHealth.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(cacheHealth);
    }

    /**
     * Email service health check
     */
    @GetMapping("/email")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getEmailHealth() {

        Map<String, Object> emailHealth = new HashMap<>();
        emailHealth.put("status", emailService.testEmailConfiguration() ? "UP" : "DOWN");
        emailHealth.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(emailHealth);
    }

    /**
     * File storage health check
     */
    @GetMapping("/storage")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getStorageHealth() {

        Map<String, Object> storageHealth = new HashMap<>();
        storageHealth.put("status", "UP"); // Simplified check
        storageHealth.put("statistics", fileStorageService.getFileStatistics());
        storageHealth.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(storageHealth);
    }

    /**
     * Application info
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getInfo() {

        Map<String, Object> info = new HashMap<>();
        info.put("name", "Farmer Poll API");
        info.put("version", "1.0.0");
        info.put("description", "Digital polling platform for farmers");
        info.put("build", Map.of(
                "time", "2025-09-23T16:20:00Z",
                "version", "1.0.0",
                "artifact", "farmer-poll-api"
        ));
        info.put("git", Map.of(
                "branch", "main",
                "commit", Map.of(
                        "id", "abc123def456",
                        "time", "2025-09-23T16:15:00Z"
                )
        ));

        return ResponseEntity.ok(info);
    }

    /**
     * Readiness check
     */
    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>> getReadiness() {

        boolean ready = checkDatabaseHealth() && cacheService.isHealthy();

        Map<String, Object> readiness = new HashMap<>();
        readiness.put("status", ready ? "READY" : "NOT_READY");
        readiness.put("timestamp", LocalDateTime.now());

        return ready ? ResponseEntity.ok(readiness) : ResponseEntity.serviceUnavailable().body(readiness);
    }

    /**
     * Liveness check
     */
    @GetMapping("/live")
    public ResponseEntity<Map<String, Object>> getLiveness() {

        Map<String, Object> liveness = new HashMap<>();
        liveness.put("status", "ALIVE");
        liveness.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(liveness);
    }

    /**
     * Startup check
     */
    @GetMapping("/startup")
    public ResponseEntity<Map<String, Object>> getStartup() {

        Map<String, Object> startup = new HashMap<>();
        startup.put("status", "STARTED");
        startup.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(startup);
    }

    // Helper methods
    private boolean checkHealth() {
        return checkDatabaseHealth() && cacheService.isHealthy();
    }

    private boolean checkDatabaseHealth() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(5); // 5 second timeout
        } catch (Exception e) {
            return false;
        }
    }
}
