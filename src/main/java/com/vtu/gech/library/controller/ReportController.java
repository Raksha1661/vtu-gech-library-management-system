package com.vtu.gech.library.controller;

import com.vtu.gech.library.dao.ReportDAO;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.sql.SQLException;
import java.util.Map;

/**
 * REST Controller for generating all 5 Library Reports:
 * Issued Books, Returned Books, Overdue Books, Department-wise Books, Semester-wise Books.
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportDAO reportDAO = new ReportDAO();

    @GetMapping("/issued")
    public ResponseEntity<?> issuedReport(HttpSession session) {
        if (!hasReportAccess(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Librarian or Teacher login required."));
        }
        try {
            return ResponseEntity.ok(reportDAO.getIssuedBooksReport());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/returned")
    public ResponseEntity<?> returnedReport(HttpSession session) {
        if (!hasReportAccess(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Librarian or Teacher login required."));
        }
        try {
            return ResponseEntity.ok(reportDAO.getReturnedBooksReport());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/overdue")
    public ResponseEntity<?> overdueReport(HttpSession session) {
        if (!hasReportAccess(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Librarian or Teacher login required."));
        }
        try {
            return ResponseEntity.ok(reportDAO.getOverdueBooksReport());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/department")
    public ResponseEntity<?> departmentReport(@RequestParam(required = false) Integer deptId) {
        try {
            return ResponseEntity.ok(reportDAO.getDepartmentWiseBooksReport(deptId));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/semester")
    public ResponseEntity<?> semesterReport(@RequestParam(required = false) Integer semesterId) {
        try {
            return ResponseEntity.ok(reportDAO.getSemesterWiseBooksReport(semesterId));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    private boolean hasReportAccess(HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        return "LIBRARIAN".equals(role) || "TEACHER".equals(role);
    }
}
