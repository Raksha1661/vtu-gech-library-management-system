# VTU Library Management System — Government Engineering College, Hassan (GECH)

A complete full-stack Java web application built for **Visvesvaraya Technological University (VTU)** affiliated institutions, featuring a dedicated Central Library Management Portal for **Government Engineering College, Hassan (GECH)**.

---

## 1. Complete Project Structure

```text
vtu-gech-library-management-system/
├── pom.xml                                        # Maven & Spring Boot 3.4 + MySQL dependencies
├── README.md                                      # Documentation & step-by-step setup guide
├── sql/
│   ├── schema.sql                                 # MySQL schema (8 tables + indexes + constraints)
│   └── sample_data.sql                            # Seed data (4 branches, 8 semesters, 64 books, users, issues)
└── src/
    └── main/
        ├── java/com/vtu/gech/library/
        │   ├── LibraryApplication.java            # Spring Boot entry point
        │   ├── config/
        │   │   └── DBConnection.java              # Explicit MySQL JDBC connectivity manager
        │   ├── util/
        │   │   ├── PasswordUtil.java              # SHA-256 password hashing & verification
        │   │   └── FineCalculator.java            # Late-return overdue & fine calculation (Rs. 5/day)
        │   ├── model/
        │   │   ├── Book.java
        │   │   ├── BookIssue.java
        │   │   ├── BookReturn.java
        │   │   ├── DashboardStats.java
        │   │   ├── Department.java
        │   │   ├── Librarian.java
        │   │   ├── Semester.java
        │   │   ├── Student.java
        │   │   └── Teacher.java
        │   ├── dao/
        │   │   ├── AuthDAO.java                   # Student, Teacher & Librarian authentication
        │   │   ├── BookDAO.java                   # Book CRUD + multi-criteria search
        │   │   ├── DashboardDAO.java              # Dashboard KPIs & department summaries
        │   │   ├── IssueReturnDAO.java            # Issue requests, reservations, approvals, returns & alerts
        │   │   ├── ReportDAO.java                 # Issued, Returned, Overdue, Dept & Semester reports
        │   │   └── UserManagementDAO.java         # Student & Teacher CRUD for Librarian
        │   └── controller/
        │       ├── AdminController.java           # /api/admin/*
        │       ├── AuthController.java            # /api/auth/*
        │       ├── BookController.java            # /api/books/*
        │       ├── DashboardController.java       # /api/dashboard/*
        │       ├── IssueReturnController.java     # /api/issues/*
        │       └── ReportController.java          # /api/reports/*
        └── resources/
            ├── application.properties             # Server port, MySQL URL, credentials & policies
            └── static/
                ├── index.html                     # VTU Home Page & Affiliated Colleges (GECH selected)
                ├── library.html                   # GECH Central Library Portal & Statistics
                ├── catalog.html                   # Department (AI&ML, CSE, EEE, ME) & Semester (1–8) Catalog
                ├── login.html                     # Student / Teacher / Librarian Login + Project Credits
                ├── student-dashboard.html         # Student Portal (Search, Request, Return, History, Alerts)
                ├── teacher-dashboard.html         # Teacher Portal (Dept Books, Reserve, Manage Requests)
                ├── librarian-dashboard.html       # Admin Portal (KPIs, Books/Users CRUD, Approvals)
                ├── reports.html                   # 5 Reports + PDF Download (jsPDF)
                ├── profile.html                   # Student & Teacher Profile Page
                ├── css/style.css                  # VTU Blue, White & Gold Theme + Dark Mode
                ├── js/app.js                      # Shared API, Session, Toast & Dark Mode helpers
                └── images/
                    ├── vtu-logo.svg
                    ├── gech-logo.svg
                    ├── library-hero.jpg
                    └── gech-campus.jpg
```

---

## 2. MySQL Database Schema

The database `vtu_gech_library` (`sql/schema.sql`) defines all 8 required tables:
1. **`Departments`** — Engineering branches (`AIML`, `CSE`, `EEE`, `ME`)
2. **`Semesters`** — Academic semesters (`Semester 1` to `Semester 8`)
3. **`Students`** — Registered students with USN (`student_id`), department, semester, and SHA-256 password hash
4. **`Teachers`** — Faculty members with `teacher_id`, designation, and department
5. **`Librarians`** — Library administrators with `username` and role
6. **`Books`** — Textbooks linked to `Departments` & `Semesters`, tracking `total_copies`, `available_copies`, and `status` (`Available` / `Issued`)
7. **`Book_Issue`** — Tracks student issue requests (`PENDING`), teacher reservations (`RESERVED`), active issues (`ISSUED`), rejections (`REJECTED`), and completed loans (`RETURNED`)
8. **`Book_Return`** — Records return date, `days_overdue`, and calculated `fine_amount` (₹5.00/day)

---

## 3. Demo Login Credentials (from `sql/sample_data.sql`)

| Role | ID / Username | Password |
| :--- | :--- | :--- |
| **Student (CSE Sem 5)** | `4GH23CS001` | `student123` |
| **Student (AI&ML Sem 5)** | `4GH23AI001` | `student123` |
| **Teacher (CSE)** | `GECH-CSE-T01` | `teacher123` |
| **Teacher (AI&ML)** | `GECH-AIML-T01` | `teacher123` |
| **Librarian / Admin** | `librarian` | `admin123` |

*(Quick Auto-Fill buttons are also included on `login.html` for convenient viva/academic demonstrations.)*

---

## 4. Step-by-Step Execution Instructions

### Step 1: Prerequisites
- **Java JDK 21+** (verified compatible with JDK 21–25)
- **Apache Maven 3.9+** (or an IDE with built-in Maven such as IntelliJ IDEA, Eclipse, or VS Code Java Extension Pack)
- **MySQL Server 8.0+** (standalone MySQL Server or XAMPP/MySQL Workbench)

### Step 2: Create Database & Load Sample Data
Open **MySQL Command Line Client** or **MySQL Workbench** and execute the two SQL scripts in order:

```sql
SOURCE C:/Users/ismai/.gemini/antigravity/scratch/vtu-gech-library-management-system/sql/schema.sql;
SOURCE C:/Users/ismai/.gemini/antigravity/scratch/vtu-gech-library-management-system/sql/sample_data.sql;
```
*(Or via terminal)*:
```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/sample_data.sql
```

### Step 3: Configure MySQL Credentials
Edit `src/main/resources/application.properties` if your MySQL username or password differs from `root` / `root`:
```properties
db.url=jdbc:mysql://localhost:3306/vtu_gech_library?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
db.username=root
db.password=YOUR_MYSQL_PASSWORD
```
*(Keep `spring.datasource.username` and `spring.datasource.password` updated to match as well.)*

### Step 4: Build & Run the Application
From the project root directory (`vtu-gech-library-management-system`):
```bash
mvn spring-boot:run
```
Or open the `pom.xml` project in **IntelliJ IDEA / Eclipse / VS Code** and run `LibraryApplication.java`.

### Step 5: Access the Portal in Browser
Open your browser and visit:
- **Home Page (VTU & Affiliated Colleges):** `http://localhost:8080/index.html`
- **GECH Central Library Portal:** `http://localhost:8080/library.html`
- **Department & Semester Book Catalog:** `http://localhost:8080/catalog.html`
- **Unified Login & Project Credits:** `http://localhost:8080/login.html`
- **Reports & PDF Export:** `http://localhost:8080/reports.html`

---

## 5. New Features: Fine QR Scanner, Logout Feedback & Phone Deployment

### A. QR & Barcode Fine Collection Scanner
- **Student Portal:** On `student-dashboard.html`, overdue books show a **Pay Fine (QR)** button that opens a scannable UPI QR Code (`gechlibrary@sbi`) + mobile **Open UPI App** button + **Confirm Payment & Return Book**.
- **Librarian Portal:** On `librarian-dashboard.html` → **Fine Scanner (QR)**, the librarian can scan a Book Barcode/QR with a camera (or type Book ID / Student USN / Issue ID like `CS-S5-002` or `4GH23CS001`) to compute overdue fines (`₹5/day`), show a scannable UPI QR Code, and mark the fine collected & book returned.

### B. Student Logout Feedback
- Whenever a **Student** logs out, the portal automatically opens `feedback.html` to collect a **1–5 Star Rating**, feedback category, and comments (saved into the `Library_Feedback` MySQL table).
- Librarians can view all submitted feedback and the average rating under **Librarian Dashboard → Student Feedback**.

### C. Deploy / Open on a Phone (Mobile PWA)
1. **Connect Phone & Laptop to the same Wi-Fi or Mobile Hotspot.**
2. Start MySQL (XAMPP) and run `LibraryApplication.java` in VS Code.
3. Log in as Librarian (`librarian` / `admin123`) → check the **Open on Mobile Phone** QR card on the Dashboard Overview (or run `ipconfig` in PowerShell to get your laptop's IPv4 address, e.g., `192.168.1.15`).
4. Scan the QR code with your phone camera (or open `http://<YOUR_LAPTOP_IP>:8080/index.html` in Chrome on Android / Safari on iPhone).
5. Tap **Browser Menu (⋮) → Add to Home Screen / Install App** to install **GECH Library** as a full-screen mobile app (`manifest.json`).
   *(If Windows Firewall blocks the phone from connecting, run `netsh advfirewall firewall add rule name="VTU Library 8080" dir=in action=allow protocol=TCP localport=8080` in Administrator PowerShell.)*

---

## 6. Project Credits

- **Principal:** Principal, Government Engineering College, Hassan
- **Guide/Teacher:** [Teacher Name]
- **Developed By:** [Student Name]
- **Department:** Computer Science Engineering
- **Academic Year:** 2026-27
- **Affiliated To:** Visvesvaraya Technological University (VTU), Belagavi
