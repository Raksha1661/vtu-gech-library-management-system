package com.vtu.gech.library.dao;

import com.vtu.gech.library.config.DBConnection;
import com.vtu.gech.library.model.BookIssue;
import com.vtu.gech.library.model.BookReturn;
import com.vtu.gech.library.util.FineCalculator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC Data Access Object handling Issue Requests, Teacher Reservations,
 * Librarian Approvals, Book Returns, Late Fine Calculation, and Due-Date Notifications.
 */
public class IssueReturnDAO {

    private static final String ISSUE_SELECT = """
            SELECT bi.issue_id, bi.book_id, b.book_name, b.author_name, d.dept_code, sem.semester_name,
                   bi.user_type, bi.borrower_id,
                   CASE
                       WHEN bi.user_type = 'STUDENT' THEN COALESCE(s.full_name, bi.borrower_id)
                       ELSE COALESCE(t.full_name, bi.borrower_id)
                   END AS borrower_name,
                   bi.request_type, bi.request_date, bi.issue_date, bi.due_date, bi.approved_by, bi.status, bi.remarks
            FROM Book_Issue bi
            JOIN Books b ON bi.book_id = b.book_id
            JOIN Departments d ON b.dept_id = d.dept_id
            JOIN Semesters sem ON b.semester_id = sem.semester_id
            LEFT JOIN Students s ON bi.user_type = 'STUDENT' AND bi.borrower_id = s.student_id
            LEFT JOIN Teachers t ON bi.user_type = 'TEACHER' AND bi.borrower_id = t.teacher_id
            """;

    /**
     * Creates a new Student issue request (PENDING) or Teacher reservation (RESERVED).
     */
    public String createRequest(String bookId, String userType, String borrowerId, String requestType, String remarks)
            throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            // Check duplicate active/pending request for same book & user
            String dupSql = """
                    SELECT COUNT(*) FROM Book_Issue
                    WHERE book_id = ? AND user_type = ? AND borrower_id = ?
                      AND status IN ('PENDING', 'RESERVED', 'ISSUED')
                    """;
            try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                ps.setString(1, bookId);
                ps.setString(2, userType);
                ps.setString(3, borrowerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return "You already have an active request, reservation, or issued copy for this book.";
                    }
                }
            }

            // Check book availability
            String bookSql = "SELECT available_copies FROM Books WHERE book_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(bookSql)) {
                ps.setString(1, bookId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return "Book ID not found.";
                    }
                    if (rs.getInt("available_copies") <= 0) {
                        return "No copies are currently available for this book.";
                    }
                }
            }

            String initialStatus = "RESERVE".equalsIgnoreCase(requestType) ? "RESERVED" : "PENDING";
            LocalDate today = LocalDate.now();
            LocalDate reserveExpiry = "RESERVED".equals(initialStatus) ? today.plusDays(7) : null;

            String insertSql = """
                    INSERT INTO Book_Issue (book_id, user_type, borrower_id, request_type, request_date, due_date, status, remarks)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """;
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, bookId);
                ps.setString(2, userType);
                ps.setString(3, borrowerId);
                ps.setString(4, requestType.toUpperCase());
                ps.setDate(5, Date.valueOf(today));
                if (reserveExpiry != null) {
                    ps.setDate(6, Date.valueOf(reserveExpiry));
                } else {
                    ps.setNull(6, java.sql.Types.DATE);
                }
                ps.setString(7, initialStatus);
                ps.setString(8, remarks == null ? "" : remarks.trim());
                ps.executeUpdate();
            }
            return "OK";
        }
    }

    /**
     * Approves a PENDING or RESERVED request and issues the book in an atomic transaction.
     */
    public String approveIssueRequest(int issueId, int librarianId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String fetchSql = "SELECT book_id, user_type, status FROM Book_Issue WHERE issue_id = ? FOR UPDATE";
                String bookId;
                String userType;
                String currentStatus;

                try (PreparedStatement ps = conn.prepareStatement(fetchSql)) {
                    ps.setInt(1, issueId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Issue request not found.";
                        }
                        bookId = rs.getString("book_id");
                        userType = rs.getString("user_type");
                        currentStatus = rs.getString("status");
                    }
                }

                if (!"PENDING".equals(currentStatus) && !"RESERVED".equals(currentStatus)) {
                    conn.rollback();
                    return "Only PENDING or RESERVED requests can be approved.";
                }

                // Decrement available copies safely
                String updateBookSql = """
                        UPDATE Books
                        SET available_copies = available_copies - 1,
                            status = CASE WHEN available_copies - 1 <= 0 THEN 'Issued' ELSE 'Available' END
                        WHERE book_id = ? AND available_copies > 0
                        """;
                try (PreparedStatement ps = conn.prepareStatement(updateBookSql)) {
                    ps.setString(1, bookId);
                    if (ps.executeUpdate() == 0) {
                        conn.rollback();
                        return "Cannot approve: zero copies available in inventory.";
                    }
                }

                LocalDate issueDate = LocalDate.now();
                int loanDays = "TEACHER".equalsIgnoreCase(userType)
                        ? FineCalculator.TEACHER_LOAN_DAYS
                        : FineCalculator.STUDENT_LOAN_DAYS;
                LocalDate dueDate = issueDate.plusDays(loanDays);

                String approveSql = """
                        UPDATE Book_Issue
                        SET issue_date = ?, due_date = ?, approved_by = ?, status = 'ISSUED',
                            remarks = CONCAT(COALESCE(remarks, ''), ' [Approved]')
                        WHERE issue_id = ?
                        """;
                try (PreparedStatement ps = conn.prepareStatement(approveSql)) {
                    ps.setDate(1, Date.valueOf(issueDate));
                    ps.setDate(2, Date.valueOf(dueDate));
                    if (librarianId > 0) {
                        ps.setInt(3, librarianId);
                    } else {
                        ps.setNull(3, java.sql.Types.INTEGER);
                    }
                    ps.setInt(4, issueId);
                    ps.executeUpdate();
                }

                conn.commit();
                return "OK";
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean rejectRequest(int issueId, Integer librarianId, String reason) throws SQLException {
        String sql = """
                UPDATE Book_Issue
                SET status = 'REJECTED', approved_by = ?, remarks = ?
                WHERE issue_id = ? AND status IN ('PENDING', 'RESERVED')
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (librarianId != null && librarianId > 0) {
                ps.setInt(1, librarianId);
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
            }
            ps.setString(2, (reason == null || reason.isBlank()) ? "Rejected" : reason.trim());
            ps.setInt(3, issueId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Processes book return, computes overdue days and late fine, records Book_Return,
     * and restores book availability inside a single database transaction.
     */
    public BookReturn returnBook(int issueId, Integer librarianId, String remarks) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String fetchSql = """
                        SELECT issue_id, book_id, user_type, borrower_id, issue_date, due_date, status
                        FROM Book_Issue
                        WHERE issue_id = ? FOR UPDATE
                        """;
                String bookId;
                String userType;
                String borrowerId;
                Date dueSqlDate;
                Date issueSqlDate;
                String status;

                try (PreparedStatement ps = conn.prepareStatement(fetchSql)) {
                    ps.setInt(1, issueId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return null;
                        }
                        bookId = rs.getString("book_id");
                        userType = rs.getString("user_type");
                        borrowerId = rs.getString("borrower_id");
                        issueSqlDate = rs.getDate("issue_date");
                        dueSqlDate = rs.getDate("due_date");
                        status = rs.getString("status");
                    }
                }

                if (!"ISSUED".equals(status)) {
                    conn.rollback();
                    return null;
                }

                LocalDate today = LocalDate.now();
                LocalDate dueDate = dueSqlDate != null ? dueSqlDate.toLocalDate() : today;
                int daysOverdue = FineCalculator.calculateOverdueDays(dueDate, today);
                BigDecimal fine = FineCalculator.calculateFine(daysOverdue);

                String insertReturnSql = """
                        INSERT INTO Book_Return (issue_id, book_id, user_type, borrower_id, return_date,
                                                 days_overdue, fine_amount, received_by, remarks)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """;
                try (PreparedStatement ps = conn.prepareStatement(insertReturnSql)) {
                    ps.setInt(1, issueId);
                    ps.setString(2, bookId);
                    ps.setString(3, userType);
                    ps.setString(4, borrowerId);
                    ps.setDate(5, Date.valueOf(today));
                    ps.setInt(6, daysOverdue);
                    ps.setBigDecimal(7, fine);
                    if (librarianId != null && librarianId > 0) {
                        ps.setInt(8, librarianId);
                    } else {
                        ps.setNull(8, java.sql.Types.INTEGER);
                    }
                    ps.setString(9, remarks == null || remarks.isBlank()
                            ? (daysOverdue > 0 ? "Returned late with fine Rs. " + fine : "Returned on time")
                            : remarks.trim());
                    ps.executeUpdate();
                }

                String markReturnedSql = "UPDATE Book_Issue SET status = 'RETURNED' WHERE issue_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(markReturnedSql)) {
                    ps.setInt(1, issueId);
                    ps.executeUpdate();
                }

                String restoreBookSql = """
                        UPDATE Books
                        SET available_copies = LEAST(total_copies, available_copies + 1),
                            status = 'Available'
                        WHERE book_id = ?
                        """;
                try (PreparedStatement ps = conn.prepareStatement(restoreBookSql)) {
                    ps.setString(1, bookId);
                    ps.executeUpdate();
                }

                conn.commit();

                BookReturn br = new BookReturn();
                br.setIssueId(issueId);
                br.setBookId(bookId);
                br.setUserType(userType);
                br.setBorrowerId(borrowerId);
                br.setIssueDate(issueSqlDate != null ? issueSqlDate.toString() : null);
                br.setDueDate(dueDate.toString());
                br.setReturnDate(today.toString());
                br.setDaysOverdue(daysOverdue);
                br.setFineAmount(fine);
                return br;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<BookIssue> getIssuesByBorrower(String userType, String borrowerId) throws SQLException {
        String sql = ISSUE_SELECT + " WHERE bi.user_type = ? AND UPPER(bi.borrower_id) = UPPER(?) ORDER BY bi.issue_id DESC";
        List<BookIssue> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userType);
            ps.setString(2, borrowerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapIssue(rs));
                }
            }
        }
        return list;
    }

    public List<BookIssue> getAllIssues(String statusFilter, Integer deptId) throws SQLException {
        StringBuilder sql = new StringBuilder(ISSUE_SELECT).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (statusFilter != null && !statusFilter.isBlank() && !"ALL".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND bi.status = ? ");
            params.add(statusFilter.toUpperCase());
        }
        if (deptId != null && deptId > 0) {
            sql.append(" AND b.dept_id = ? ");
            params.add(deptId);
        }
        sql.append(" ORDER BY CASE bi.status WHEN 'PENDING' THEN 1 WHEN 'RESERVED' THEN 2 WHEN 'ISSUED' THEN 3 ELSE 4 END, bi.issue_id DESC ");

        List<BookIssue> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapIssue(rs));
                }
            }
        }
        return list;
    }

    public List<BookReturn> getReturnsByBorrower(String userType, String borrowerId) throws SQLException {
        String sql = """
                SELECT br.return_id, br.issue_id, br.book_id, b.book_name, d.dept_code, sem.semester_name,
                       br.user_type, br.borrower_id, bi.issue_date, bi.due_date, br.return_date,
                       br.days_overdue, br.fine_amount, br.received_by, br.remarks
                FROM Book_Return br
                JOIN Book_Issue bi ON br.issue_id = bi.issue_id
                JOIN Books b ON br.book_id = b.book_id
                JOIN Departments d ON b.dept_id = d.dept_id
                JOIN Semesters sem ON b.semester_id = sem.semester_id
                WHERE br.user_type = ? AND UPPER(br.borrower_id) = UPPER(?)
                ORDER BY br.return_id DESC
                """;
        List<BookReturn> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, userType);
            ps.setString(2, borrowerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookReturn r = new BookReturn();
                    r.setReturnId(rs.getInt("return_id"));
                    r.setIssueId(rs.getInt("issue_id"));
                    r.setBookId(rs.getString("book_id"));
                    r.setBookName(rs.getString("book_name"));
                    r.setDeptCode(rs.getString("dept_code"));
                    r.setSemesterName(rs.getString("semester_name"));
                    r.setUserType(rs.getString("user_type"));
                    r.setBorrowerId(rs.getString("borrower_id"));
                    Date issueDt = rs.getDate("issue_date");
                    Date dueDt = rs.getDate("due_date");
                    Date retDt = rs.getDate("return_date");
                    r.setIssueDate(issueDt != null ? issueDt.toString() : null);
                    r.setDueDate(dueDt != null ? dueDt.toString() : null);
                    r.setReturnDate(retDt != null ? retDt.toString() : null);
                    r.setDaysOverdue(rs.getInt("days_overdue"));
                    r.setFineAmount(rs.getBigDecimal("fine_amount"));
                    r.setRemarks(rs.getString("remarks"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    /**
     * Generates due-date and overdue notifications for a specific borrower (or all overdue for Librarian).
     */
    public List<Map<String, Object>> getDueNotifications(String userType, String borrowerId) throws SQLException {
        StringBuilder sql = new StringBuilder("""
                SELECT bi.issue_id, bi.book_id, b.book_name, bi.user_type, bi.borrower_id, bi.due_date,
                       DATEDIFF(CURDATE(), bi.due_date) AS overdue_days
                FROM Book_Issue bi
                JOIN Books b ON bi.book_id = b.book_id
                WHERE bi.status = 'ISSUED' AND bi.due_date <= DATE_ADD(CURDATE(), INTERVAL 3 DAY)
                """);
        if (userType != null && borrowerId != null) {
            sql.append(" AND bi.user_type = ? AND UPPER(bi.borrower_id) = UPPER(?) ");
        }
        sql.append(" ORDER BY bi.due_date ASC ");

        List<Map<String, Object>> notifications = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (userType != null && borrowerId != null) {
                ps.setString(1, userType);
                ps.setString(2, borrowerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int overdueDays = rs.getInt("overdue_days");
                    Map<String, Object> note = new HashMap<>();
                    note.put("issueId", rs.getInt("issue_id"));
                    note.put("bookId", rs.getString("book_id"));
                    note.put("bookName", rs.getString("book_name"));
                    note.put("borrowerId", rs.getString("borrower_id"));
                    note.put("dueDate", rs.getDate("due_date").toString());
                    if (overdueDays > 0) {
                        BigDecimal fine = FineCalculator.calculateFine(overdueDays);
                        note.put("severity", "danger");
                        note.put("daysOverdue", overdueDays);
                        note.put("estimatedFine", fine);
                        note.put("message", rs.getString("book_name") + " (" + rs.getString("book_id")
                                + ") is overdue by " + overdueDays + " day(s). Current fine: Rs. " + fine);
                    } else {
                        int daysLeft = Math.abs(overdueDays);
                        note.put("severity", "warning");
                        note.put("daysOverdue", 0);
                        note.put("estimatedFine", BigDecimal.ZERO);
                        note.put("message", rs.getString("book_name") + " (" + rs.getString("book_id")
                                + ") is due " + (daysLeft == 0 ? "today" : "in " + daysLeft + " day(s)")
                                + " (" + rs.getDate("due_date") + ").");
                    }
                    notifications.add(note);
                }
            }
        }
        return notifications;
    }

    /**
     * Looks up currently ISSUED books matching a scanned Book ID, Student/Teacher ID, or numeric Issue ID.
     */
    public List<BookIssue> findActiveIssuesByScanCode(String scanCode) throws SQLException {
        if (scanCode == null || scanCode.isBlank()) {
            return List.of();
        }
        String trimmed = scanCode.trim();
        Integer numericId = null;
        try {
            numericId = Integer.parseInt(trimmed.replace("#", ""));
        } catch (NumberFormatException ignored) {
        }

        String sql = ISSUE_SELECT + """
                WHERE bi.status = 'ISSUED'
                  AND (UPPER(bi.book_id) = UPPER(?) OR UPPER(bi.borrower_id) = UPPER(?) OR bi.issue_id = ?)
                ORDER BY bi.due_date ASC
                """;
        List<BookIssue> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trimmed);
            ps.setString(2, trimmed);
            ps.setInt(3, numericId != null ? numericId : -1);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapIssue(rs));
                }
            }
        }
        return list;
    }

    private BookIssue mapIssue(ResultSet rs) throws SQLException {
        BookIssue bi = new BookIssue();
        bi.setIssueId(rs.getInt("issue_id"));
        bi.setBookId(rs.getString("book_id"));
        bi.setBookName(rs.getString("book_name"));
        bi.setAuthorName(rs.getString("author_name"));
        bi.setDeptCode(rs.getString("dept_code"));
        bi.setSemesterName(rs.getString("semester_name"));
        bi.setUserType(rs.getString("user_type"));
        bi.setBorrowerId(rs.getString("borrower_id"));
        bi.setBorrowerName(rs.getString("borrower_name"));
        bi.setRequestType(rs.getString("request_type"));
        Date reqDt = rs.getDate("request_date");
        Date issDt = rs.getDate("issue_date");
        Date dueDt = rs.getDate("due_date");
        bi.setRequestDate(reqDt != null ? reqDt.toString() : null);
        bi.setIssueDate(issDt != null ? issDt.toString() : null);
        bi.setDueDate(dueDt != null ? dueDt.toString() : null);
        int approved = rs.getInt("approved_by");
        bi.setApprovedBy(rs.wasNull() ? null : approved);
        bi.setStatus(rs.getString("status"));
        bi.setRemarks(rs.getString("remarks"));

        if ("ISSUED".equals(bi.getStatus()) && dueDt != null) {
            int overdue = FineCalculator.calculateOverdueDays(dueDt.toLocalDate(), LocalDate.now());
            bi.setDaysOverdue(overdue);
            bi.setEstimatedFine(FineCalculator.calculateFine(overdue));
        } else {
            bi.setDaysOverdue(0);
            bi.setEstimatedFine(BigDecimal.ZERO);
        }
        return bi;
    }
}
