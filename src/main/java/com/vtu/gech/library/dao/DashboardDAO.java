package com.vtu.gech.library.dao;

import com.vtu.gech.library.config.DBConnection;
import com.vtu.gech.library.model.DashboardStats;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Data Access Object for Dashboard KPI cards and Department summaries.
 */
public class DashboardDAO {

    public DashboardStats getDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM Books) AS total_titles,
                    (SELECT COALESCE(SUM(total_copies), 0) FROM Books) AS total_books,
                    (SELECT COALESCE(SUM(available_copies), 0) FROM Books) AS available_books,
                    (SELECT COUNT(*) FROM Book_Issue WHERE status = 'ISSUED') AS issued_books,
                    (SELECT COUNT(*) FROM Book_Return) AS returned_books,
                    (SELECT COUNT(*) FROM Book_Issue WHERE status = 'ISSUED' AND due_date < CURDATE()) AS overdue_books,
                    (SELECT COUNT(*) FROM Book_Issue WHERE status IN ('PENDING', 'RESERVED')) AS pending_requests,
                    (SELECT COUNT(*) FROM Students) AS student_count,
                    (SELECT COUNT(*) FROM Teachers) AS teacher_count,
                    (SELECT COUNT(*) FROM Departments) AS department_count,
                    (SELECT COALESCE(SUM(fine_amount), 0.00) FROM Book_Return) AS total_fine
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                stats.setTotalTitles(rs.getInt("total_titles"));
                stats.setTotalBooks(rs.getInt("total_books"));
                stats.setAvailableBooks(rs.getInt("available_books"));
                stats.setIssuedBooks(rs.getInt("issued_books"));
                stats.setReturnedBooks(rs.getInt("returned_books"));
                stats.setOverdueBooks(rs.getInt("overdue_books"));
                stats.setPendingRequests(rs.getInt("pending_requests"));
                stats.setStudentCount(rs.getInt("student_count"));
                stats.setTeacherCount(rs.getInt("teacher_count"));
                stats.setDepartmentCount(rs.getInt("department_count"));
                BigDecimal fine = rs.getBigDecimal("total_fine");
                stats.setTotalFineCollected(fine != null ? fine : BigDecimal.ZERO);
            }
        }
        return stats;
    }

    public List<Map<String, Object>> getDepartmentSummary() throws SQLException {
        String sql = """
                SELECT d.dept_id, d.dept_code, d.dept_name, d.hod_name, d.building_block,
                       COUNT(b.book_id) AS title_count,
                       COALESCE(SUM(b.total_copies), 0) AS total_copies,
                       COALESCE(SUM(b.available_copies), 0) AS available_copies,
                       (SELECT COUNT(*) FROM Students s WHERE s.dept_id = d.dept_id) AS student_count
                FROM Departments d
                LEFT JOIN Books b ON d.dept_id = b.dept_id
                GROUP BY d.dept_id, d.dept_code, d.dept_name, d.hod_name, d.building_block
                ORDER BY d.dept_id
                """;
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> m = new HashMap<>();
                m.put("deptId", rs.getInt("dept_id"));
                m.put("deptCode", rs.getString("dept_code"));
                m.put("deptName", rs.getString("dept_name"));
                m.put("hodName", rs.getString("hod_name"));
                m.put("buildingBlock", rs.getString("building_block"));
                m.put("titleCount", rs.getInt("title_count"));
                m.put("totalCopies", rs.getInt("total_copies"));
                m.put("availableCopies", rs.getInt("available_copies"));
                m.put("studentCount", rs.getInt("student_count"));
                rows.add(m);
            }
        }
        return rows;
    }
}
