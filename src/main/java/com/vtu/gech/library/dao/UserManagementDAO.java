package com.vtu.gech.library.dao;

import com.vtu.gech.library.config.DBConnection;
import com.vtu.gech.library.model.Student;
import com.vtu.gech.library.model.Teacher;
import com.vtu.gech.library.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Librarian management of Students and Teachers.
 */
public class UserManagementDAO {

    public List<Student> getAllStudents() throws SQLException {
        String sql = """
                SELECT s.student_id, s.full_name, s.email, s.phone, s.dept_id, d.dept_code, d.dept_name,
                       s.semester_id, sem.semester_name, s.account_status
                FROM Students s
                JOIN Departments d ON s.dept_id = d.dept_id
                JOIN Semesters sem ON s.semester_id = sem.semester_id
                ORDER BY s.dept_id, s.semester_id, s.student_id
                """;
        List<Student> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Student s = new Student();
                s.setStudentId(rs.getString("student_id"));
                s.setFullName(rs.getString("full_name"));
                s.setEmail(rs.getString("email"));
                s.setPhone(rs.getString("phone"));
                s.setDeptId(rs.getInt("dept_id"));
                s.setDeptCode(rs.getString("dept_code"));
                s.setDeptName(rs.getString("dept_name"));
                s.setSemesterId(rs.getInt("semester_id"));
                s.setSemesterName(rs.getString("semester_name"));
                s.setAccountStatus(rs.getString("account_status"));
                list.add(s);
            }
        }
        return list;
    }

    public boolean addStudent(Student s) throws SQLException {
        String sql = """
                INSERT INTO Students (student_id, full_name, email, phone, dept_id, semester_id, password_hash, account_status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String rawPass = (s.getPassword() == null || s.getPassword().isBlank()) ? "student123" : s.getPassword();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getStudentId().trim().toUpperCase());
            ps.setString(2, s.getFullName().trim());
            ps.setString(3, s.getEmail().trim().toLowerCase());
            ps.setString(4, s.getPhone().trim());
            ps.setInt(5, s.getDeptId());
            ps.setInt(6, s.getSemesterId());
            ps.setString(7, PasswordUtil.sha256(rawPass));
            ps.setString(8, s.getAccountStatus() == null ? "ACTIVE" : s.getAccountStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStudent(Student s) throws SQLException {
        String sql = """
                UPDATE Students
                SET full_name = ?, email = ?, phone = ?, dept_id = ?, semester_id = ?, account_status = ?
                WHERE student_id = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFullName().trim());
            ps.setString(2, s.getEmail().trim().toLowerCase());
            ps.setString(3, s.getPhone().trim());
            ps.setInt(4, s.getDeptId());
            ps.setInt(5, s.getSemesterId());
            ps.setString(6, s.getAccountStatus() == null ? "ACTIVE" : s.getAccountStatus());
            ps.setString(7, s.getStudentId().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteStudent(String studentId) throws SQLException {
        String sql = "DELETE FROM Students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Teacher> getAllTeachers() throws SQLException {
        String sql = """
                SELECT t.teacher_id, t.full_name, t.designation, t.email, t.phone, t.dept_id,
                       d.dept_code, d.dept_name, t.account_status
                FROM Teachers t
                JOIN Departments d ON t.dept_id = d.dept_id
                ORDER BY t.dept_id, t.teacher_id
                """;
        List<Teacher> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Teacher t = new Teacher();
                t.setTeacherId(rs.getString("teacher_id"));
                t.setFullName(rs.getString("full_name"));
                t.setDesignation(rs.getString("designation"));
                t.setEmail(rs.getString("email"));
                t.setPhone(rs.getString("phone"));
                t.setDeptId(rs.getInt("dept_id"));
                t.setDeptCode(rs.getString("dept_code"));
                t.setDeptName(rs.getString("dept_name"));
                t.setAccountStatus(rs.getString("account_status"));
                list.add(t);
            }
        }
        return list;
    }

    public boolean addTeacher(Teacher t) throws SQLException {
        String sql = """
                INSERT INTO Teachers (teacher_id, full_name, designation, email, phone, dept_id, password_hash, account_status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String rawPass = (t.getPassword() == null || t.getPassword().isBlank()) ? "teacher123" : t.getPassword();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getTeacherId().trim().toUpperCase());
            ps.setString(2, t.getFullName().trim());
            ps.setString(3, t.getDesignation().trim());
            ps.setString(4, t.getEmail().trim().toLowerCase());
            ps.setString(5, t.getPhone().trim());
            ps.setInt(6, t.getDeptId());
            ps.setString(7, PasswordUtil.sha256(rawPass));
            ps.setString(8, t.getAccountStatus() == null ? "ACTIVE" : t.getAccountStatus());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTeacher(Teacher t) throws SQLException {
        String sql = """
                UPDATE Teachers
                SET full_name = ?, designation = ?, email = ?, phone = ?, dept_id = ?, account_status = ?
                WHERE teacher_id = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getFullName().trim());
            ps.setString(2, t.getDesignation().trim());
            ps.setString(3, t.getEmail().trim().toLowerCase());
            ps.setString(4, t.getPhone().trim());
            ps.setInt(5, t.getDeptId());
            ps.setString(6, t.getAccountStatus() == null ? "ACTIVE" : t.getAccountStatus());
            ps.setString(7, t.getTeacherId().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteTeacher(String teacherId) throws SQLException {
        String sql = "DELETE FROM Teachers WHERE teacher_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacherId);
            return ps.executeUpdate() > 0;
        }
    }
}
