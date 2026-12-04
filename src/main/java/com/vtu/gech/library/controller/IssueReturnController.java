package com.vtu.gech.library.controller;

import com.vtu.gech.library.dao.IssueReturnDAO;
import com.vtu.gech.library.model.BookReturn;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.Map;

/**
 * REST Controller for Book Issue Requests, Teacher Reservations,
 * Librarian Approvals/Rejections, Book Returns with Late Fines, and Due-Date Notifications.
 */
@RestController
@RequestMapping("/api/issues")
public class IssueReturnController {

    private final IssueReturnDAO issueReturnDAO = new IssueReturnDAO();

    @PostMapping("/request")
    public ResponseEntity<?> requestBook(@RequestBody Map<String, String> payload, HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        String userId = (String) session.getAttribute("USER_ID");
        if (role == null || (!"STUDENT".equals(role) && !"TEACHER".equals(role))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success", false, "message", "Please log in as a Student or Teacher."));
        }
        String bookId = payload.getOrDefault("bookId", "").trim();
        String requestType = "TEACHER".equals(role) ? payload.getOrDefault("requestType", "RESERVE") : "ISSUE";
        String remarks = payload.getOrDefault("remarks", "");

        try {
            String result = issueReturnDAO.createRequest(bookId, role, userId, requestType, remarks);
            if ("OK".equals(result)) {
                return ResponseEntity.ok(Map.of("success", true, "message",
                        "RESERVE".equalsIgnoreCase(requestType)
                                ? "Book reserved successfully! Awaiting librarian handover."
                                : "Issue request submitted! Awaiting librarian approval."));
            }
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", result));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/my")
    public ResponseEntity<?> myIssues(HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        String userId = (String) session.getAttribute("USER_ID");
        if (role == null || (!"STUDENT".equals(role) && !"TEACHER".equals(role))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        try {
            return ResponseEntity.ok(issueReturnDAO.getIssuesByBorrower(role, userId));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/my-returns")
    public ResponseEntity<?> myReturns(HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        String userId = (String) session.getAttribute("USER_ID");
        if (role == null || (!"STUDENT".equals(role) && !"TEACHER".equals(role))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        try {
            return ResponseEntity.ok(issueReturnDAO.getReturnsByBorrower(role, userId));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/notifications")
    public ResponseEntity<?> notifications(HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        String userId = (String) session.getAttribute("USER_ID");
        if (role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }
        try {
            if ("LIBRARIAN".equals(role)) {
                return ResponseEntity.ok(issueReturnDAO.getDueNotifications(null, null));
            }
            return ResponseEntity.ok(issueReturnDAO.getDueNotifications(role, userId));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/all")
    public ResponseEntity<?> listAllIssues(
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(required = false) Integer deptId,
            HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        if (!"LIBRARIAN".equals(role) && !"TEACHER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Librarian or Teacher access required."));
        }
        try {
            if ("TEACHER".equals(role) && deptId == null) {
                Object sessionDept = session.getAttribute("DEPT_ID");
                if (sessionDept instanceof Integer d) {
                    deptId = d;
                }
            }
            return ResponseEntity.ok(issueReturnDAO.getAllIssues(status, deptId));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{issueId}/approve")
    public ResponseEntity<?> approveRequest(@PathVariable int issueId, HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        if (!"LIBRARIAN".equals(role) && !"TEACHER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Approval requires Librarian or Teacher privileges."));
        }
        int librarianId = "LIBRARIAN".equals(role)
                ? Integer.parseInt((String) session.getAttribute("USER_ID"))
                : 0;
        try {
            String res = issueReturnDAO.approveIssueRequest(issueId, librarianId);
            if ("OK".equals(res)) {
                return ResponseEntity.ok(Map.of("success", true, "message", "Issue request approved and book issued."));
            }
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", res));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/{issueId}/reject")
    public ResponseEntity<?> rejectRequest(@PathVariable int issueId, @RequestBody(required = false) Map<String, String> payload, HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        if (!"LIBRARIAN".equals(role) && !"TEACHER".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("success", false, "message", "Forbidden"));
        }
        Integer librarianId = "LIBRARIAN".equals(role)
                ? Integer.parseInt((String) session.getAttribute("USER_ID"))
                : null;
        String reason = payload != null ? payload.get("reason") : "Rejected by " + role.toLowerCase();
        try {
            boolean ok = issueReturnDAO.rejectRequest(issueId, librarianId, reason);
            return ResponseEntity.ok(Map.of("success", ok, "message", ok ? "Request rejected." : "Unable to reject request."));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @PostMapping("/{issueId}/return")
    public ResponseEntity<?> returnBook(@PathVariable int issueId, @RequestBody(required = false) Map<String, String> payload, HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        if (role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success", false, "message", "Please log in first."));
        }
        Integer librarianId = "LIBRARIAN".equals(role)
                ? Integer.parseInt((String) session.getAttribute("USER_ID"))
                : null;
        String remarks = payload != null ? payload.get("remarks") : null;
        try {
            BookReturn br = issueReturnDAO.returnBook(issueId, librarianId, remarks);
            if (br == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Book issue record not eligible for return."));
            }
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", br.getDaysOverdue() > 0
                            ? "Book returned. Overdue by " + br.getDaysOverdue() + " day(s). Late Fine: Rs. " + br.getFineAmount()
                            : "Book returned on time. No fine applicable.",
                    "returnRecord", br
            ));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", e.getMessage()));
        }
    }

    @GetMapping("/scan")
    public ResponseEntity<?> scanCodeForFine(@RequestParam String code, HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        if (role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Please log in first."));
        }
        try {
            var matches = issueReturnDAO.findActiveIssuesByScanCode(code);
            if ("STUDENT".equals(role) || "TEACHER".equals(role)) {
                String uid = (String) session.getAttribute("USER_ID");
                matches = matches.stream()
                        .filter(m -> uid != null && uid.equalsIgnoreCase(m.getBorrowerId()))
                        .toList();
            }
            return ResponseEntity.ok(matches);
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{issueId}/collect-fine")
    public ResponseEntity<?> collectFineAndReturn(@PathVariable int issueId, @RequestBody(required = false) Map<String, String> payload, HttpSession session) {
        String role = (String) session.getAttribute("USER_ROLE");
        if (role == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success", false, "message", "Please log in first."));
        }
        Integer librarianId = "LIBRARIAN".equals(role)
                ? Integer.parseInt((String) session.getAttribute("USER_ID"))
                : null;
        String paymentMethod = payload != null ? payload.getOrDefault("paymentMethod", "UPI QR Scanner") : "UPI QR Scanner";
        String txnRef = payload != null ? payload.getOrDefault("txnRef", "QR-" + System.currentTimeMillis() % 1000000) : "QR-PAID";
        String remarks = "Fine settled via " + paymentMethod + " (Ref: " + txnRef + ")";
        try {
            BookReturn br = issueReturnDAO.returnBook(issueId, librarianId, remarks);
            if (br == null) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Issue record not eligible for fine collection/return."));
            }
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Fine of Rs. " + br.getFineAmount() + " collected via " + paymentMethod + " & book returned!",
                    "returnRecord", br
            ));
        } catch (SQLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("success", false, "message", e.getMessage()));
        }
    }
}
