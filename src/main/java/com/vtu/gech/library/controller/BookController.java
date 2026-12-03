package com.vtu.gech.library.controller;

import com.vtu.gech.library.dao.BookDAO;
import com.vtu.gech.library.model.Book;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;

/**
 * REST Controller for Book Catalog, Multi-criteria Search, Departments, Semesters,
 * and Librarian Book CRUD operations.
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookDAO bookDAO = new BookDAO();

    @GetMapping("/departments")
    public ResponseEntity<?> listDepartments() {
        try {
            return ResponseEntity.ok(bookDAO.getAllDepartments());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/semesters")
    public ResponseEntity<?> listSemesters() {
        try {
            return ResponseEntity.ok(bookDAO.getAllSemesters());
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchBooks(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String bookId,
            @RequestParam(required = false) String bookName,
            @RequestParam(required = false) String authorName,
            @RequestParam(required = false) Integer deptId,
            @RequestParam(required = false) String deptCode,
            @RequestParam(required = false) Integer semesterId,
            @RequestParam(defaultValue = "false") boolean availableOnly) {
        try {
            return ResponseEntity.ok(bookDAO.searchBooks(q, bookId, bookName, authorName, deptId, deptCode, semesterId, availableOnly));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{bookId}")
    public ResponseEntity<?> getBook(@PathVariable String bookId) {
        try {
            Book b = bookDAO.getBookById(bookId);
            return b != null ? ResponseEntity.ok(b)
                    : ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Book not found."));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> addBook(@RequestBody Book book, HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Librarian login required."));
        }
        try {
            boolean ok = bookDAO.addBook(book);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Book added successfully." : "Failed to add book."));
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Error adding book: " + e.getMessage()));
        }
    }

    @PutMapping("/{bookId}")
    public ResponseEntity<?> updateBook(@PathVariable String bookId, @RequestBody Book book, HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Librarian login required."));
        }
        book.setBookId(bookId);
        try {
            boolean ok = bookDAO.updateBook(book);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Book updated successfully." : "Book not found."));
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Error updating book: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<?> deleteBook(@PathVariable String bookId, HttpSession session) {
        if (!isLibrarian(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Librarian login required."));
        }
        try {
            boolean ok = bookDAO.deleteBook(bookId);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Book deleted successfully." : "Book not found."));
        } catch (SQLException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Cannot delete book: " + e.getMessage()));
        }
    }

    private boolean isLibrarian(HttpSession session) {
        return "LIBRARIAN".equals(session.getAttribute("USER_ROLE"));
    }
}
