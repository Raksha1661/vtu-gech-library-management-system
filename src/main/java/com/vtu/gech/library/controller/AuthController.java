package com.vtu.gech.library.controller;

import com.vtu.gech.library.dao.AuthDAO;
import com.vtu.gech.library.model.Librarian;
import com.vtu.gech.library.model.Student;
import com.vtu.gech.library.model.Teacher;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles role-based login, logout, session state, and profile lookup
 * for Students, Teachers, and Librarians/Admin.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthDAO authDAO = new AuthDAO();

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> payload, HttpSession session) {
        String role = payload.getOrDefault("role", "").trim().toUpperCase();
        String userId = payload.getOrDefault("userId", "").trim();
        String password = payload.getOrDefault("password", "");

        if (role.isEmpty() || userId.isEmpty() || password.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Role, User ID, and Password are required."));
        }

        try {
            Map<String, Object> response = new HashMap<>();
            switch (role) {
                case "STUDENT" -> {
                    Student student = authDAO.authenticateStudent(userId, password);
                    if (student == null) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of("success", false, "message", "Invalid Student ID or Password."));
                    }
                    session.setAttribute("USER_ROLE", "STUDENT");
                    session.setAttribute("USER_ID", student.getStudentId());
                    session.setAttribute("USER_NAME", student.getFullName());
                    session.setAttribute("DEPT_ID", student.getDeptId());
                    response.put("success", true);
                    response.put("role", "STUDENT");
                    response.put("user", student);
                    response.put("redirect", "student-dashboard.html");
                    return ResponseEntity.ok(response);
                }
                case "TEACHER" -> {
                    Teacher teacher = authDAO.authenticateTeacher(userId, password);
                    if (teacher == null) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of("success", false, "message", "Invalid Teacher ID or Password."));
                    }
                    session.setAttribute("USER_ROLE", "TEACHER");
                    session.setAttribute("USER_ID", teacher.getTeacherId());
                    session.setAttribute("USER_NAME", teacher.getFullName());
                    session.setAttribute("DEPT_ID", teacher.getDeptId());
                    response.put("success", true);
                    response.put("role", "TEACHER");
                    response.put("user", teacher);
                    response.put("redirect", "teacher-dashboard.html");
                    return ResponseEntity.ok(response);
                }
                case "LIBRARIAN" -> {
                    Librarian librarian = authDAO.authenticateLibrarian(userId, password);
                    if (librarian == null) {
                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body(Map.of("success", false, "message", "Invalid Librarian Username or Password."));
                    }
                    session.setAttribute("USER_ROLE", "LIBRARIAN");
                    session.setAttribute("USER_ID", String.valueOf(librarian.getLibrarianId()));
                    session.setAttribute("USERNAME", librarian.getUsername());
                    session.setAttribute("USER_NAME", librarian.getFullName());
                    response.put("success", true);
                    response.put("role", "LIBRARIAN");
                    response.put("user", librarian);
                    response.put("redirect", "librarian-dashboard.html");
                    return ResponseEntity.ok(response);
                }
                default -> {
                    return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Unsupported role: " + role));
                }
            }
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Database error: " + e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("success", true, "message", "Logged out successfully."));
    }

    @GetMapping("/session")
    public ResponseEntity<Map<String, Object>> getSession(HttpSession session) {
        Object role = session.getAttribute("USER_ROLE");
        if (role == null) {
            return ResponseEntity.ok(Map.of("authenticated", false));
        }
        Map<String, Object> info = new HashMap<>();
        info.put("authenticated", true);
        info.put("role", role);
        info.put("userId", session.getAttribute("USER_ID"));
        info.put("userName", session.getAttribute("USER_NAME"));
        info.put("deptId", session.getAttribute("DEPT_ID"));
        return ResponseEntity.ok(info);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        String userId = (String) session.getAttribute("USER_ID");
        if (role == null || userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please log in first."));
        }
        try {
            if ("STUDENT".equals(role)) {
                Student s = authDAO.getStudentById(userId);
                return s != null ? ResponseEntity.ok(Map.of("role", "STUDENT", "profile", s))
                        : ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found."));
            } else if ("TEACHER".equals(role)) {
                Teacher t = authDAO.getTeacherById(userId);
                return t != null ? ResponseEntity.ok(Map.of("role", "TEACHER", "profile", t))
                        : ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Teacher not found."));
            } else {
                Map<String, Object> lib = new HashMap<>();
                lib.put("librarianId", userId);
                lib.put("username", session.getAttribute("USERNAME"));
                lib.put("fullName", session.getAttribute("USER_NAME"));
                lib.put("roleTitle", "Chief Librarian / Admin");
                return ResponseEntity.ok(Map.of("role", "LIBRARIAN", "profile", lib));
            }
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
