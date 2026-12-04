-- ============================================================================
-- VTU Library Management System for Government Engineering College, Hassan
-- MySQL Database Schema Script
-- Database: vtu_gech_library
-- Affiliated to: Visvesvaraya Technological University (VTU), Belagavi
-- ============================================================================

DROP DATABASE IF EXISTS vtu_gech_library;
CREATE DATABASE vtu_gech_library CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vtu_gech_library;

-- 1. Departments Table
CREATE TABLE Departments (
    dept_id INT PRIMARY KEY AUTO_INCREMENT,
    dept_code VARCHAR(15) NOT NULL UNIQUE,
    dept_name VARCHAR(120) NOT NULL UNIQUE,
    hod_name VARCHAR(100) NOT NULL,
    building_block VARCHAR(80) DEFAULT 'Academic Block',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Semesters Table (Semester 1 to Semester 8)
CREATE TABLE Semesters (
    semester_id INT PRIMARY KEY,
    semester_number INT NOT NULL UNIQUE,
    semester_name VARCHAR(30) NOT NULL UNIQUE
);

-- 3. Students Table
CREATE TABLE Students (
    student_id VARCHAR(20) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    dept_id INT NOT NULL,
    semester_id INT NOT NULL,
    password_hash VARCHAR(128) NOT NULL,
    account_status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_student_dept FOREIGN KEY (dept_id) REFERENCES Departments(dept_id) ON UPDATE CASCADE,
    CONSTRAINT fk_student_sem FOREIGN KEY (semester_id) REFERENCES Semesters(semester_id) ON UPDATE CASCADE
);

-- 4. Teachers Table
CREATE TABLE Teachers (
    teacher_id VARCHAR(20) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    designation VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    dept_id INT NOT NULL,
    password_hash VARCHAR(128) NOT NULL,
    account_status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_teacher_dept FOREIGN KEY (dept_id) REFERENCES Departments(dept_id) ON UPDATE CASCADE
);

-- 5. Librarians Table
CREATE TABLE Librarians (
    librarian_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    password_hash VARCHAR(128) NOT NULL,
    role VARCHAR(40) DEFAULT 'Chief Librarian',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 6. Books Table
CREATE TABLE Books (
    book_id VARCHAR(25) PRIMARY KEY,
    book_name VARCHAR(200) NOT NULL,
    author_name VARCHAR(150) NOT NULL,
    edition VARCHAR(40) NOT NULL,
    publication VARCHAR(120) NOT NULL,
    isbn VARCHAR(30) NULL,
    dept_id INT NOT NULL,
    semester_id INT NOT NULL,
    total_copies INT NOT NULL DEFAULT 5,
    available_copies INT NOT NULL DEFAULT 5,
    status ENUM('Available', 'Issued') NOT NULL DEFAULT 'Available',
    rack_location VARCHAR(40) DEFAULT 'RACK-A1',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_book_dept FOREIGN KEY (dept_id) REFERENCES Departments(dept_id) ON UPDATE CASCADE,
    CONSTRAINT fk_book_sem FOREIGN KEY (semester_id) REFERENCES Semesters(semester_id) ON UPDATE CASCADE,
    CONSTRAINT chk_copies_valid CHECK (total_copies >= 0 AND available_copies >= 0 AND available_copies <= total_copies)
);

-- 7. Book_Issue Table (Handles Issue Requests, Teacher Reservations & Active Issues)
CREATE TABLE Book_Issue (
    issue_id INT PRIMARY KEY AUTO_INCREMENT,
    book_id VARCHAR(25) NOT NULL,
    user_type ENUM('STUDENT', 'TEACHER') NOT NULL,
    borrower_id VARCHAR(20) NOT NULL,
    request_type ENUM('ISSUE', 'RESERVE') NOT NULL DEFAULT 'ISSUE',
    request_date DATE NOT NULL,
    issue_date DATE NULL,
    due_date DATE NULL,
    approved_by INT NULL,
    status ENUM('PENDING', 'RESERVED', 'ISSUED', 'REJECTED', 'RETURNED') NOT NULL DEFAULT 'PENDING',
    remarks VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_issue_book FOREIGN KEY (book_id) REFERENCES Books(book_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_issue_librarian FOREIGN KEY (approved_by) REFERENCES Librarians(librarian_id) ON DELETE SET NULL ON UPDATE CASCADE
);

-- 8. Book_Return Table
CREATE TABLE Book_Return (
    return_id INT PRIMARY KEY AUTO_INCREMENT,
    issue_id INT NOT NULL UNIQUE,
    book_id VARCHAR(25) NOT NULL,
    user_type ENUM('STUDENT', 'TEACHER') NOT NULL,
    borrower_id VARCHAR(20) NOT NULL,
    return_date DATE NOT NULL,
    days_overdue INT NOT NULL DEFAULT 0,
    fine_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    received_by INT NULL,
    remarks VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_return_issue FOREIGN KEY (issue_id) REFERENCES Book_Issue(issue_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_return_book FOREIGN KEY (book_id) REFERENCES Books(book_id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_return_librarian FOREIGN KEY (received_by) REFERENCES Librarians(librarian_id) ON DELETE SET NULL ON UPDATE CASCADE
);

-- 9. Library_Feedback Table (Student Logout Feedback)
CREATE TABLE IF NOT EXISTS Library_Feedback (
    feedback_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id VARCHAR(20) NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    category VARCHAR(60) NOT NULL DEFAULT 'Overall Experience',
    comments TEXT NULL,
    submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Helpful Indexes for Fast Search & Reporting
CREATE INDEX idx_books_dept_sem ON Books (dept_id, semester_id);
CREATE INDEX idx_books_name ON Books (book_name);
CREATE INDEX idx_books_author ON Books (author_name);
CREATE INDEX idx_issue_borrower ON Book_Issue (user_type, borrower_id, status);
CREATE INDEX idx_issue_due_date ON Book_Issue (due_date, status);
CREATE INDEX idx_return_date ON Book_Return (return_date);
