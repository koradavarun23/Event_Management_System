package com.eventmgmt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Spring Boot entry point for the College Event Management System backend.
 */
@SpringBootApplication
public class EventManagementApplication {

    public static void main(String[] args) {
        configureDatabasePath();
        SpringApplication.run(EventManagementApplication.class, args);
    }

    private static void configureDatabasePath() {
        String dbPath = System.getProperty("DB_PATH");
        if (dbPath == null || dbPath.isBlank()) {
            dbPath = System.getenv("DB_PATH");
        }
        if (dbPath == null || dbPath.isBlank()) {
            // If launched from backend/ subfolder during local development, reuse root DB if present
            if (!Files.exists(Path.of("eventmanagement.db")) && Files.exists(Path.of("../eventmanagement.db"))) {
                dbPath = "../eventmanagement.db";
            } else {
                dbPath = "eventmanagement.db";
            }
            System.setProperty("DB_PATH", dbPath);
        } else {
            // Ensure directory exists when a nested path (e.g. /app/data/eventmanagement.db) is used
            Path parent = Path.of(dbPath).getParent();
            if (parent != null) {
                try {
                    Files.createDirectories(parent);
                } catch (IOException ignored) {
                    // Handled by DataSource connection error if unwritable
                }
            }
        }
    }
}
