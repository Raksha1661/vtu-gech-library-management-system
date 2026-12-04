package com.vtu.gech.library.controller;

import com.vtu.gech.library.config.DBConnection;
import com.vtu.gech.library.dao.DashboardDAO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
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

    @GetMapping("/server-info")
    public ResponseEntity<?> serverInfo() {
        List<String> urls = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) continue;
                Enumeration<InetAddress> addrs = ni.getInetAddresses();
                while (addrs.hasMoreElements()) {
                    InetAddress addr = addrs.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        urls.add("http://" + addr.getHostAddress() + ":8080/index.html");
                    }
                }
            }
        } catch (Exception ignored) {
        }
        if (urls.isEmpty()) {
            urls.add("http://localhost:8080/index.html");
        }
        return ResponseEntity.ok(Map.of(
                "mobileUrls", urls,
                "primaryMobileUrl", urls.get(0)
        ));
    }
}
