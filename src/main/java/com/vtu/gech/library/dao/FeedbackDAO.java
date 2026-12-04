package com.vtu.gech.library.dao;

import com.vtu.gech.library.config.DBConnection;
import com.vtu.gech.library.model.StudentFeedback;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Data Access Object for Student Logout Feedback.
 * Automatically creates Library_Feedback if the user imported schema.sql earlier.
 */
public class FeedbackDAO {

    private static final String CREATE_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS Library_Feedback (
                feedback_id INT PRIMARY KEY AUTO_INCREMENT,
                student_id VARCHAR(20) NOT NULL,
                student_name VARCHAR(100) NOT NULL,
                rating INT NOT NULL,
                category VARCHAR(60) NOT NULL DEFAULT 'Overall Experience',
                comments TEXT NULL,
                submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

    private void ensureTable(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute(CREATE_TABLE_SQL);
        }
    }

    public boolean saveFeedback(StudentFeedback fb) throws SQLException {
        String sql = "INSERT INTO Library_Feedback (student_id, student_name, rating, category, comments) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            ensureTable(conn);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, fb.getStudentId() == null || fb.getStudentId().isBlank() ? "STUDENT" : fb.getStudentId().trim());
                ps.setString(2, fb.getStudentName() == null || fb.getStudentName().isBlank() ? "GECH Student" : fb.getStudentName().trim());
                ps.setInt(3, Math.max(1, Math.min(5, fb.getRating())));
                ps.setString(4, fb.getCategory() == null || fb.getCategory().isBlank() ? "Overall Experience" : fb.getCategory().trim());
                ps.setString(5, fb.getComments() == null ? "" : fb.getComments().trim());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public Map<String, Object> getAllFeedbackSummary() throws SQLException {
        List<StudentFeedback> items = new ArrayList<>();
        double avgRating = 0.0;

        try (Connection conn = DBConnection.getConnection()) {
            ensureTable(conn);
            String listSql = "SELECT feedback_id, student_id, student_name, rating, category, comments, submitted_at FROM Library_Feedback ORDER BY feedback_id DESC";
            try (PreparedStatement ps = conn.prepareStatement(listSql);
                 ResultSet rs = ps.executeQuery()) {
                int sum = 0;
                while (rs.next()) {
                    StudentFeedback fb = new StudentFeedback();
                    fb.setFeedbackId(rs.getInt("feedback_id"));
                    fb.setStudentId(rs.getString("student_id"));
                    fb.setStudentName(rs.getString("student_name"));
                    fb.setRating(rs.getInt("rating"));
                    fb.setCategory(rs.getString("category"));
                    fb.setComments(rs.getString("comments"));
                    Timestamp ts = rs.getTimestamp("submitted_at");
                    fb.setSubmittedAt(ts != null ? ts.toString() : "");
                    items.add(fb);
                    sum += fb.getRating();
                }
                if (!items.isEmpty()) {
                    avgRating = Math.round((sum * 10.0) / items.size()) / 10.0;
                }
            }
        }

        Map<String, Object> res = new HashMap<>();
        res.put("items", items);
        res.put("count", items.size());
        res.put("averageRating", avgRating);
        return res;
    }
}
