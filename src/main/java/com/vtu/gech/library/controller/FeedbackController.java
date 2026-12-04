package com.vtu.gech.library.controller;

import com.vtu.gech.library.dao.FeedbackDAO;
import com.vtu.gech.library.model.StudentFeedback;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;

/**
 * REST Controller for Student Logout Feedback submission and Librarian review.
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackDAO feedbackDAO = new FeedbackDAO();

    @PostMapping
    public ResponseEntity<?> submitFeedback(@RequestBody StudentFeedback feedback, HttpSession session) {
        if (feedback.getRating() < 1 || feedback.getRating() > 5) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Please select a rating from 1 to 5 stars."));
        }
        // Fallback to session values if still present
        if ((feedback.getStudentId() == null || feedback.getStudentId().isBlank()) && session.getAttribute("USER_ID") != null) {
            feedback.setStudentId(String.valueOf(session.getAttribute("USER_ID")));
        }
        if ((feedback.getStudentName() == null || feedback.getStudentName().isBlank()) && session.getAttribute("USER_NAME") != null) {
            feedback.setStudentName(String.valueOf(session.getAttribute("USER_NAME")));
        }

        try {
            boolean ok = feedbackDAO.saveFeedback(feedback);
            return ResponseEntity.ok(Map.of("success", ok, "message", "Thank you! Your feedback has been recorded."));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> listFeedback(HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        if (!"LIBRARIAN".equals(role) && !"TEACHER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Librarian or Teacher access required."));
        }
        try {
            return ResponseEntity.ok(feedbackDAO.getAllFeedbackSummary());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
