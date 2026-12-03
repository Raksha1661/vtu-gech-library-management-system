package com.vtu.gech.library.controller;

import com.vtu.gech.library.dao.UserManagementDAO;
import com.vtu.gech.library.model.Student;
import com.vtu.gech.library.model.Teacher;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;

/**
 * REST Controller for Librarian/Admin management of Students and Teachers.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserManagementDAO userDAO = new UserManagementDAO();

    @GetMapping("/students")
    public ResponseEntity<?> listStudents(HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Librarian login required."));
        }
        try {
            return ResponseEntity.ok(userDAO.getAllStudents());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/students")
    public ResponseEntity<?> addStudent(@RequestBody Student student, HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Librarian login required."));
        }
        try {
            boolean ok = userDAO.addStudent(student);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Student added successfully." : "Failed to add student."));
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/students/{studentId}")
    public ResponseEntity<?> updateStudent(@PathVariable String studentId, @RequestBody Student student, HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Librarian login required."));
        }
        student.setStudentId(studentId);
        try {
            boolean ok = userDAO.updateStudent(student);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Student updated successfully." : "Student not found."));
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/students/{studentId}")
    public ResponseEntity<?> deleteStudent(@PathVariable String studentId, HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Librarian login required."));
        }
        try {
            boolean ok = userDAO.deleteStudent(studentId);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Student removed successfully." : "Student not found."));
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/teachers")
    public ResponseEntity<?> listTeachers(HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Librarian login required."));
        }
        try {
            return ResponseEntity.ok(userDAO.getAllTeachers());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/teachers")
    public ResponseEntity<?> addTeacher(@RequestBody Teacher teacher, HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Librarian login required."));
        }
        try {
            boolean ok = userDAO.addTeacher(teacher);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Teacher added successfully." : "Failed to add teacher."));
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PutMapping("/teachers/{teacherId}")
    public ResponseEntity<?> updateTeacher(@PathVariable String teacherId, @RequestBody Teacher teacher, HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Librarian login required."));
        }
        teacher.setTeacherId(teacherId);
        try {
            boolean ok = userDAO.updateTeacher(teacher);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Teacher updated successfully." : "Teacher not found."));
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @DeleteMapping("/teachers/{teacherId}")
    public ResponseEntity<?> deleteTeacher(@PathVariable String teacherId, HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Librarian login required."));
        }
        try {
            boolean ok = userDAO.deleteTeacher(teacherId);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Teacher removed successfully." : "Teacher not found."));
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    private boolean isLibrarian(HttpSession session) {
        return "LIBRARIAN".equals(session.getAttribute("USER_ROLE"));
    }
}
