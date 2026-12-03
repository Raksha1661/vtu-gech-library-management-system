package com.vtu.gech.library.dao;

import com.vtu.gech.library.config.DBConnection;
import com.vtu.gech.library.model.Librarian;
import com.vtu.gech.library.model.Student;
import com.vtu.gech.library.model.Teacher;
import com.vtu.gech.library.util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * JDBC Data Access Object for Student, Teacher, and Librarian authentication & profiles.
 */
public class AuthDAO {

    public Student authenticateStudent(String studentId, String password) throws SQLException {
        String sql = """
                SELECT s.student_id, s.full_name, s.email, s.phone, s.dept_id, d.dept_code, d.dept_name,
                       s.semester_id, sem.semester_name, s.account_status, s.password_hash
                FROM Students s
                JOIN Departments d ON s.dept_id = d.dept_id
                JOIN Semesters sem ON s.semester_id = sem.semester_id
                WHERE UPPER(s.student_id) = UPPER(?) AND s.account_status = 'ACTIVE'
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.matches(password, rs.getString("password_hash"))) {
                    return mapStudent(rs);
                }
            }
        }
        return null;
    }

    public Student getStudentById(String studentId) throws SQLException {
        String sql = """
                SELECT s.student_id, s.full_name, s.email, s.phone, s.dept_id, d.dept_code, d.dept_name,
                       s.semester_id, sem.semester_name, s.account_status
                FROM Students s
                JOIN Departments d ON s.dept_id = d.dept_id
                JOIN Semesters sem ON s.semester_id = sem.semester_id
                WHERE UPPER(s.student_id) = UPPER(?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapStudent(rs);
                }
            }
        }
        return null;
    }

    public Teacher authenticateTeacher(String teacherId, String password) throws SQLException {
        String sql = """
                SELECT t.teacher_id, t.full_name, t.designation, t.email, t.phone, t.dept_id,
                       d.dept_code, d.dept_name, t.account_status, t.password_hash
                FROM Teachers t
                JOIN Departments d ON t.dept_id = d.dept_id
                WHERE UPPER(t.teacher_id) = UPPER(?) AND t.account_status = 'ACTIVE'
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacherId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.matches(password, rs.getString("password_hash"))) {
                    return mapTeacher(rs);
                }
            }
        }
        return null;
    }

    public Teacher getTeacherById(String teacherId) throws SQLException {
        String sql = """
                SELECT t.teacher_id, t.full_name, t.designation, t.email, t.phone, t.dept_id,
                       d.dept_code, d.dept_name, t.account_status
                FROM Teachers t
                JOIN Departments d ON t.dept_id = d.dept_id
                WHERE UPPER(t.teacher_id) = UPPER(?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacherId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapTeacher(rs);
                }
            }
        }
        return null;
    }

    public Librarian authenticateLibrarian(String username, String password) throws SQLException {
        String sql = """
                SELECT librarian_id, username, full_name, email, phone, role, password_hash
                FROM Librarians
                WHERE LOWER(username) = LOWER(?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.matches(password, rs.getString("password_hash"))) {
                    Librarian lib = new Librarian();
                    lib.setLibrarianId(rs.getInt("librarian_id"));
                    lib.setUsername(rs.getString("username"));
                    lib.setFullName(rs.getString("full_name"));
                    lib.setEmail(rs.getString("email"));
                    lib.setPhone(rs.getString("phone"));
                    lib.setRole(rs.getString("role"));
                    return lib;
                }
            }
        }
        return null;
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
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
        return s;
    }

    private Teacher mapTeacher(ResultSet rs) throws SQLException {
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
        return t;
    }
}
