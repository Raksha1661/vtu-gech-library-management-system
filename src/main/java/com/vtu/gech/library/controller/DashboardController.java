package com.vtu.gech.library.controller;

import com.vtu.gech.library.config.DBConnection;
import com.vtu.gech.library.dao.DashboardDAO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.Map;

/**
 * REST Controller for Library Portal statistics and Department summaries.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        try {
            return ResponseEntity.ok(dashboardDAO.getDashboardStats());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/departments")
    public ResponseEntity<?> getDepartmentSummary() {
        try {
            return ResponseEntity.ok(dashboardDAO.getDepartmentSummary());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<?> healthCheck() {
        boolean dbConnected = DBConnection.testConnection();
        return ResponseEntity.ok(Map.of(
                "application", "VTU Library Management System - GECH",
                "databaseConnected", dbConnected
        ));
    }
}
