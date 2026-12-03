package com.vtu.gech.library.dao;

import com.vtu.gech.library.config.DBConnection;
import com.vtu.gech.library.util.FineCalculator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Data Access Object generating all 5 Library Reports:
 * Issued Books, Returned Books, Overdue Books, Department-wise Books, Semester-wise Books.
 */
public class ReportDAO {

    public List<Map<String, Object>> getIssuedBooksReport() throws SQLException {
        String sql = """
                SELECT bi.issue_id, bi.book_id, b.book_name, d.dept_code, sem.semester_name,
                       bi.user_type, bi.borrower_id,
                       CASE WHEN bi.user_type = 'STUDENT' THEN COALESCE(s.full_name, bi.borrower_id)
                            ELSE COALESCE(t.full_name, bi.borrower_id) END AS borrower_name,
                       bi.issue_date, bi.due_date, bi.status
                FROM Book_Issue bi
                JOIN Books b ON bi.book_id = b.book_id
                JOIN Departments d ON b.dept_id = d.dept_id
                JOIN Semesters sem ON b.semester_id = sem.semester_id
                LEFT JOIN Students s ON bi.user_type = 'STUDENT' AND bi.borrower_id = s.student_id
                LEFT JOIN Teachers t ON bi.user_type = 'TEACHER' AND bi.borrower_id = t.teacher_id
                WHERE bi.status = 'ISSUED'
                ORDER BY bi.due_date ASC
                """;
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("issueId", rs.getInt("issue_id"));
                r.put("bookId", rs.getString("book_id"));
                r.put("bookName", rs.getString("book_name"));
                r.put("department", rs.getString("dept_code"));
                r.put("semester", rs.getString("semester_name"));
                r.put("userType", rs.getString("user_type"));
                r.put("borrowerId", rs.getString("borrower_id"));
                r.put("borrowerName", rs.getString("borrower_name"));
                Date iss = rs.getDate("issue_date");
                Date due = rs.getDate("due_date");
                r.put("issueDate", iss != null ? iss.toString() : "-");
                r.put("dueDate", due != null ? due.toString() : "-");
                r.put("status", rs.getString("status"));
                rows.add(r);
            }
        }
        return rows;
    }

    public List<Map<String, Object>> getReturnedBooksReport() throws SQLException {
        String sql = """
                SELECT br.return_id, br.issue_id, br.book_id, b.book_name, d.dept_code, sem.semester_name,
                       br.user_type, br.borrower_id,
                       CASE WHEN br.user_type = 'STUDENT' THEN COALESCE(s.full_name, br.borrower_id)
                            ELSE COALESCE(t.full_name, br.borrower_id) END AS borrower_name,
                       br.return_date, br.days_overdue, br.fine_amount, br.remarks
                FROM Book_Return br
                JOIN Books b ON br.book_id = b.book_id
                JOIN Departments d ON b.dept_id = d.dept_id
                JOIN Semesters sem ON b.semester_id = sem.semester_id
                LEFT JOIN Students s ON br.user_type = 'STUDENT' AND br.borrower_id = s.student_id
                LEFT JOIN Teachers t ON br.user_type = 'TEACHER' AND br.borrower_id = t.teacher_id
                ORDER BY br.return_date DESC, br.return_id DESC
                """;
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("returnId", rs.getInt("return_id"));
                r.put("bookId", rs.getString("book_id"));
                r.put("bookName", rs.getString("book_name"));
                r.put("department", rs.getString("dept_code"));
                r.put("semester", rs.getString("semester_name"));
                r.put("userType", rs.getString("user_type"));
                r.put("borrowerId", rs.getString("borrower_id"));
                r.put("borrowerName", rs.getString("borrower_name"));
                Date ret = rs.getDate("return_date");
                r.put("returnDate", ret != null ? ret.toString() : "-");
                r.put("daysOverdue", rs.getInt("days_overdue"));
                r.put("fineAmount", rs.getBigDecimal("fine_amount"));
                r.put("remarks", rs.getString("remarks"));
                rows.add(r);
            }
        }
        return rows;
    }

    public List<Map<String, Object>> getOverdueBooksReport() throws SQLException {
        String sql = """
                SELECT bi.issue_id, bi.book_id, b.book_name, d.dept_code, sem.semester_name,
                       bi.user_type, bi.borrower_id,
                       CASE WHEN bi.user_type = 'STUDENT' THEN COALESCE(s.full_name, bi.borrower_id)
                            ELSE COALESCE(t.full_name, bi.borrower_id) END AS borrower_name,
                       bi.issue_date, bi.due_date,
                       DATEDIFF(CURDATE(), bi.due_date) AS days_overdue
                FROM Book_Issue bi
                JOIN Books b ON bi.book_id = b.book_id
                JOIN Departments d ON b.dept_id = d.dept_id
                JOIN Semesters sem ON b.semester_id = sem.semester_id
                LEFT JOIN Students s ON bi.user_type = 'STUDENT' AND bi.borrower_id = s.student_id
                LEFT JOIN Teachers t ON bi.user_type = 'TEACHER' AND bi.borrower_id = t.teacher_id
                WHERE bi.status = 'ISSUED' AND bi.due_date < CURDATE()
                ORDER BY days_overdue DESC
                """;
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int overdue = rs.getInt("days_overdue");
                BigDecimal fine = FineCalculator.calculateFine(overdue);
                Map<String, Object> r = new LinkedHashMap<>();
                r.put("issueId", rs.getInt("issue_id"));
                r.put("bookId", rs.getString("book_id"));
                r.put("bookName", rs.getString("book_name"));
                r.put("department", rs.getString("dept_code"));
                r.put("semester", rs.getString("semester_name"));
                r.put("userType", rs.getString("user_type"));
                r.put("borrowerId", rs.getString("borrower_id"));
                r.put("borrowerName", rs.getString("borrower_name"));
                r.put("issueDate", rs.getDate("issue_date").toString());
                r.put("dueDate", rs.getDate("due_date").toString());
                r.put("daysOverdue", overdue);
                r.put("fineAmount", fine);
                rows.add(r);
            }
        }
        return rows;
    }

    public List<Map<String, Object>> getDepartmentWiseBooksReport(Integer deptId) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT b.book_id, b.book_name, b.author_name, b.edition, b.publication,
                       d.dept_code, d.dept_name, sem.semester_name,
                       b.total_copies, b.available_copies, b.status
                FROM Books b
                JOIN Departments d ON b.dept_id = d.dept_id
                JOIN Semesters sem ON b.semester_id = sem.semester_id
                WHERE 1=1
                """);
        if (deptId != null && deptId > 0) {
            sql.append(" AND b.dept_id = ? ");
        }
        sql.append(" ORDER BY d.dept_id, sem.semester_number, b.book_id ");

        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (deptId != null && deptId > 0) {
                ps.setInt(1, deptId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("bookId", rs.getString("book_id"));
                    r.put("bookName", rs.getString("book_name"));
                    r.put("authorName", rs.getString("author_name"));
                    r.put("edition", rs.getString("edition"));
                    r.put("publication", rs.getString("publication"));
                    r.put("deptCode", rs.getString("dept_code"));
                    r.put("deptName", rs.getString("dept_name"));
                    r.put("semester", rs.getString("semester_name"));
                    r.put("totalCopies", rs.getInt("total_copies"));
                    r.put("availableCopies", rs.getInt("available_copies"));
                    r.put("status", rs.getString("status"));
                    rows.add(r);
                }
            }
        }
        return rows;
    }

    public List<Map<String, Object>> getSemesterWiseBooksReport(Integer semesterId) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT sem.semester_number, sem.semester_name, d.dept_code, d.dept_name,
                       b.book_id, b.book_name, b.author_name, b.edition, b.publication,
                       b.total_copies, b.available_copies, b.status
                FROM Books b
                JOIN Departments d ON b.dept_id = d.dept_id
                JOIN Semesters sem ON b.semester_id = sem.semester_id
                WHERE 1=1
                """);
        if (semesterId != null && semesterId > 0) {
            sql.append(" AND b.semester_id = ? ");
        }
        sql.append(" ORDER BY sem.semester_number, d.dept_id, b.book_id ");

        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (semesterId != null && semesterId > 0) {
                ps.setInt(1, semesterId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("semesterNumber", rs.getInt("semester_number"));
                    r.put("semester", rs.getString("semester_name"));
                    r.put("deptCode", rs.getString("dept_code"));
                    r.put("deptName", rs.getString("dept_name"));
                    r.put("bookId", rs.getString("book_id"));
                    r.put("bookName", rs.getString("book_name"));
                    r.put("authorName", rs.getString("author_name"));
                    r.put("edition", rs.getString("edition"));
                    r.put("publication", rs.getString("publication"));
                    r.put("totalCopies", rs.getInt("total_copies"));
                    r.put("availableCopies", rs.getInt("available_copies"));
                    r.put("status", rs.getString("status"));
                    rows.add(r);
                }
            }
        }
        return rows;
    }
}
