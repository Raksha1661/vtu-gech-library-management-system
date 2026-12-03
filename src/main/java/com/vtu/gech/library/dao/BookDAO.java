package com.vtu.gech.library.dao;

import com.vtu.gech.library.config.DBConnection;
import com.vtu.gech.library.model.Book;
import com.vtu.gech.library.model.Department;
import com.vtu.gech.library.model.Semester;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC Data Access Object for Books, Departments, Semesters, and Multi-criteria Book Search.
 */
public class BookDAO {

    private static final String BASE_BOOK_SELECT = """
            SELECT b.book_id, b.book_name, b.author_name, b.edition, b.publication, b.isbn,
                   b.dept_id, d.dept_code, d.dept_name,
                   b.semester_id, sem.semester_name,
                   b.total_copies, b.available_copies, b.status, b.rack_location
            FROM Books b
            JOIN Departments d ON b.dept_id = d.dept_id
            JOIN Semesters sem ON b.semester_id = sem.semester_id
            """;

    public List<Department> getAllDepartments() throws SQLException {
        List<Department> list = new ArrayList<>();
        String sql = "SELECT dept_id, dept_code, dept_name, hod_name, building_block FROM Departments ORDER BY dept_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Department d = new Department();
                d.setDeptId(rs.getInt("dept_id"));
                d.setDeptCode(rs.getString("dept_code"));
                d.setDeptName(rs.getString("dept_name"));
                d.setHodName(rs.getString("hod_name"));
                d.setBuildingBlock(rs.getString("building_block"));
                list.add(d);
            }
        }
        return list;
    }

    public List<Semester> getAllSemesters() throws SQLException {
        List<Semester> list = new ArrayList<>();
        String sql = "SELECT semester_id, semester_number, semester_name FROM Semesters ORDER BY semester_number";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Semester s = new Semester();
                s.setSemesterId(rs.getInt("semester_id"));
                s.setSemesterNumber(rs.getInt("semester_number"));
                s.setSemesterName(rs.getString("semester_name"));
                list.add(s);
            }
        }
        return list;
    }

    /**
     * Searches books by optional Book ID, Book Name, Author Name, Department, Semester, and availability.
     */
    public List<Book> searchBooks(String query, String bookId, String bookName, String authorName,
                                  Integer deptId, String deptCode, Integer semesterId, boolean availableOnly) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_BOOK_SELECT).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim() + "%";
            sql.append(" AND (b.book_id LIKE ? OR b.book_name LIKE ? OR b.author_name LIKE ? OR b.publication LIKE ? OR d.dept_name LIKE ? OR d.dept_code LIKE ?) ");
            for (int i = 0; i < 6; i++) {
                params.add(like);
            }
        }
        if (bookId != null && !bookId.isBlank()) {
            sql.append(" AND b.book_id LIKE ? ");
            params.add("%" + bookId.trim() + "%");
        }
        if (bookName != null && !bookName.isBlank()) {
            sql.append(" AND b.book_name LIKE ? ");
            params.add("%" + bookName.trim() + "%");
        }
        if (authorName != null && !authorName.isBlank()) {
            sql.append(" AND b.author_name LIKE ? ");
            params.add("%" + authorName.trim() + "%");
        }
        if (deptId != null && deptId > 0) {
            sql.append(" AND b.dept_id = ? ");
            params.add(deptId);
        }
        if (deptCode != null && !deptCode.isBlank()) {
            sql.append(" AND UPPER(d.dept_code) = UPPER(?) ");
            params.add(deptCode.trim());
        }
        if (semesterId != null && semesterId > 0) {
            sql.append(" AND b.semester_id = ? ");
            params.add(semesterId);
        }
        if (availableOnly) {
            sql.append(" AND b.available_copies > 0 ");
        }

        sql.append(" ORDER BY b.dept_id, b.semester_id, b.book_id ");

        List<Book> books = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapBook(rs));
                }
            }
        }
        return books;
    }

    public Book getBookById(String bookId) throws SQLException {
        String sql = BASE_BOOK_SELECT + " WHERE b.book_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBook(rs);
                }
            }
        }
        return null;
    }

    public boolean addBook(Book book) throws SQLException {
        String sql = """
                INSERT INTO Books (book_id, book_name, author_name, edition, publication, isbn,
                                   dept_id, semester_id, total_copies, available_copies, status, rack_location)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        int available = Math.max(0, Math.min(book.getAvailableCopies(), book.getTotalCopies()));
        String status = available > 0 ? "Available" : "Issued";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getBookId().trim().toUpperCase());
            ps.setString(2, book.getBookName().trim());
            ps.setString(3, book.getAuthorName().trim());
            ps.setString(4, book.getEdition().trim());
            ps.setString(5, book.getPublication().trim());
            ps.setString(6, book.getIsbn() == null ? "" : book.getIsbn().trim());
            ps.setInt(7, book.getDeptId());
            ps.setInt(8, book.getSemesterId());
            ps.setInt(9, book.getTotalCopies());
            ps.setInt(10, available);
            ps.setString(11, status);
            ps.setString(12, book.getRackLocation() == null || book.getRackLocation().isBlank()
                    ? "RACK-GEN" : book.getRackLocation().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateBook(Book book) throws SQLException {
        String sql = """
                UPDATE Books
                SET book_name = ?, author_name = ?, edition = ?, publication = ?, isbn = ?,
                    dept_id = ?, semester_id = ?, total_copies = ?, available_copies = ?, status = ?, rack_location = ?
                WHERE book_id = ?
                """;
        int available = Math.max(0, Math.min(book.getAvailableCopies(), book.getTotalCopies()));
        String status = available > 0 ? "Available" : "Issued";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getBookName().trim());
            ps.setString(2, book.getAuthorName().trim());
            ps.setString(3, book.getEdition().trim());
            ps.setString(4, book.getPublication().trim());
            ps.setString(5, book.getIsbn() == null ? "" : book.getIsbn().trim());
            ps.setInt(6, book.getDeptId());
            ps.setInt(7, book.getSemesterId());
            ps.setInt(8, book.getTotalCopies());
            ps.setInt(9, available);
            ps.setString(10, status);
            ps.setString(11, book.getRackLocation() == null || book.getRackLocation().isBlank()
                    ? "RACK-GEN" : book.getRackLocation().trim());
            ps.setString(12, book.getBookId().trim());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteBook(String bookId) throws SQLException {
        String sql = "DELETE FROM Books WHERE book_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bookId);
            return ps.executeUpdate() > 0;
        }
    }

    private Book mapBook(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setBookId(rs.getString("book_id"));
        b.setBookName(rs.getString("book_name"));
        b.setAuthorName(rs.getString("author_name"));
        b.setEdition(rs.getString("edition"));
        b.setPublication(rs.getString("publication"));
        b.setIsbn(rs.getString("isbn"));
        b.setDeptId(rs.getInt("dept_id"));
        b.setDeptCode(rs.getString("dept_code"));
        b.setDeptName(rs.getString("dept_name"));
        b.setSemesterId(rs.getInt("semester_id"));
        b.setSemesterName(rs.getString("semester_name"));
        b.setTotalCopies(rs.getInt("total_copies"));
        b.setAvailableCopies(rs.getInt("available_copies"));
        b.setStatus(rs.getString("status"));
        b.setRackLocation(rs.getString("rack_location"));
        return b;
    }
}
