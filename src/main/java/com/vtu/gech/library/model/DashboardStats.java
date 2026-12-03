package com.vtu.gech.library.model;

import java.math.BigDecimal;

/**
 * Aggregated dashboard metrics for GECH Library Portal & Librarian Dashboard.
 */
public class DashboardStats {
    private int totalTitles;
    private int totalBooks;
    private int availableBooks;
    private int issuedBooks;
    private int returnedBooks;
    private int overdueBooks;
    private int pendingRequests;
    private int studentCount;
    private int teacherCount;
    private int departmentCount;
    private BigDecimal totalFineCollected;

    public DashboardStats() {
        this.totalFineCollected = BigDecimal.ZERO;
    }

    public int getTotalTitles() {
        return totalTitles;
    }

    public void setTotalTitles(int totalTitles) {
        this.totalTitles = totalTitles;
    }

    public int getTotalBooks() {
        return totalBooks;
    }

    public void setTotalBooks(int totalBooks) {
        this.totalBooks = totalBooks;
    }

    public int getAvailableBooks() {
        return availableBooks;
    }

    public void setAvailableBooks(int availableBooks) {
        this.availableBooks = availableBooks;
    }

    public int getIssuedBooks() {
        return issuedBooks;
    }

    public void setIssuedBooks(int issuedBooks) {
        this.issuedBooks = issuedBooks;
    }

    public int getReturnedBooks() {
        return returnedBooks;
    }

    public void setReturnedBooks(int returnedBooks) {
        this.returnedBooks = returnedBooks;
    }

    public int getOverdueBooks() {
        return overdueBooks;
    }

    public void setOverdueBooks(int overdueBooks) {
        this.overdueBooks = overdueBooks;
    }

    public int getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(int pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public void setStudentCount(int studentCount) {
        this.studentCount = studentCount;
    }

    public int getTeacherCount() {
        return teacherCount;
    }

    public void setTeacherCount(int teacherCount) {
        this.teacherCount = teacherCount;
    }

    public int getDepartmentCount() {
        return departmentCount;
    }

    public void setDepartmentCount(int departmentCount) {
        this.departmentCount = departmentCount;
    }

    public BigDecimal getTotalFineCollected() {
        return totalFineCollected;
    }

    public void setTotalFineCollected(BigDecimal totalFineCollected) {
        this.totalFineCollected = totalFineCollected;
    }
}
