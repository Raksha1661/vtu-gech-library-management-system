-- ============================================================================
-- VTU Library Management System - Government Engineering College, Hassan
-- Sample Data Records Script (MySQL)
-- Demo Passwords (stored as SHA-256 hex):
--   Students  : student123
--   Teachers  : teacher123
--   Librarian : admin123
-- ============================================================================

USE vtu_gech_library;

-- 1. Departments (4 Core Engineering Branches)
INSERT INTO Departments (dept_id, dept_code, dept_name, hod_name, building_block) VALUES
(1, 'AIML', 'Artificial Intelligence and Machine Learning (AI & ML)', 'Dr. Kavitha S. Rao', 'AI & Innovation Block'),
(2, 'CSE',  'Computer Science and Engineering (CSE)', 'Dr. Ramesh Babu H. N.', 'CSE & IT Block'),
(3, 'EEE',  'Electrical and Electronics Engineering (EEE)', 'Dr. Manjunatha P.', 'Electrical Sciences Block'),
(4, 'ME',   'Mechanical Engineering (ME)', 'Dr. Chandrashekar K. M.', 'Mechanical & Workshop Block');

-- 2. Semesters (1 to 8)
INSERT INTO Semesters (semester_id, semester_number, semester_name) VALUES
(1, 1, 'Semester 1'),
(2, 2, 'Semester 2'),
(3, 3, 'Semester 3'),
(4, 4, 'Semester 4'),
(5, 5, 'Semester 5'),
(6, 6, 'Semester 6'),
(7, 7, 'Semester 7'),
(8, 8, 'Semester 8');

-- 3. Librarians (Password: admin123)
INSERT INTO Librarians (librarian_id, username, full_name, email, phone, password_hash, role) VALUES
(1, 'librarian', 'Smt. Rajeshwari M. Gowda', 'librarian@gechassan.ac.in', '9845123401', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Chief Librarian'),
(2, 'admin',     'Sri. Shivakumar B. N.',   'admin.library@gechassan.ac.in', '9845123402', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'System Administrator');

-- 4. Students (Password: student123)
INSERT INTO Students (student_id, full_name, email, phone, dept_id, semester_id, password_hash) VALUES
('4GH23CS001', 'Aarav Gowda H. S.',      '4gh23cs001@gechassan.ac.in', '9900112201', 2, 5, '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b'),
('4GH23CS002', 'Niharika Shetty',        '4gh23cs002@gechassan.ac.in', '9900112202', 2, 5, '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b'),
('4GH24CS015', 'Rohan Kulkarni',         '4gh24cs015@gechassan.ac.in', '9900112203', 2, 3, '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b'),
('4GH23AI001', 'Divya Lakshmi K.',       '4gh23ai001@gechassan.ac.in', '9900112204', 1, 5, '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b'),
('4GH24AI012', 'Karthikeya Prasad',      '4gh24ai012@gechassan.ac.in', '9900112205', 1, 3, '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b'),
('4GH23EE001', 'Sneha Deshpande',        '4gh23ee001@gechassan.ac.in', '9900112206', 3, 5, '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b'),
('4GH23EE010', 'Vinayak Hegde',          '4gh23ee010@gechassan.ac.in', '9900112207', 3, 6, '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b'),
('4GH23ME001', 'Prajwal Naik',           '4gh23me001@gechassan.ac.in', '9900112208', 4, 5, '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b'),
('4GH22ME012', 'Harshitha B. R.',        '4gh22me012@gechassan.ac.in', '9900112209', 4, 7, '703b0a3d6ad75b649a28adde7d83c6251da457549263bc7ff45ec709b0a8448b');

-- 5. Teachers (Password: teacher123)
INSERT INTO Teachers (teacher_id, full_name, designation, email, phone, dept_id, password_hash) VALUES
('GECH-AIML-T01', 'Prof. Anitha Kumari N.',   'Associate Professor', 'anitha.aiml@gechassan.ac.in',   '9845001101', 1, 'cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416'),
('GECH-CSE-T01',  'Prof. Mahesh Kumar S.',    'Assistant Professor', 'mahesh.cse@gechassan.ac.in',    '9845001102', 2, 'cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416'),
('GECH-CSE-T02',  'Dr. Deepa Shree V.',       'Professor',           'deepa.cse@gechassan.ac.in',     '9845001103', 2, 'cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416'),
('GECH-EEE-T01',  'Prof. Raghuveer Acharya',  'Associate Professor', 'raghuveer.eee@gechassan.ac.in', '9845001104', 3, 'cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416'),
('GECH-ME-T01',   'Prof. Naveen Kumar G. T.', 'Assistant Professor', 'naveen.me@gechassan.ac.in',     '9845001105', 4, 'cde383eee8ee7a4400adf7a15f716f179a2eb97646b37e089eb8d6d04e663416');

-- 6. Books (All 4 Departments x All 8 Semesters = 64 VTU Textbooks)
-- ============================================================================
-- DEPARTMENT 1: AI & ML (dept_id = 1)
-- ============================================================================
INSERT INTO Books (book_id, book_name, author_name, edition, publication, isbn, dept_id, semester_id, total_copies, available_copies, status, rack_location) VALUES
('AI-S1-001', 'Engineering Mathematics - I', 'B. S. Grewal', '44th Edition', 'Khanna Publishers', '978-8174091956', 1, 1, 12, 10, 'Available', 'AI-R1'),
('AI-S1-002', 'Principles of Programming Using C', 'Reema Thareja', '2nd Edition', 'Oxford University Press', '978-0199456147', 1, 1, 10, 8, 'Available', 'AI-R1'),
('AI-S2-001', 'Engineering Mathematics - II', 'N. P. Bali & Manish Goyal', '9th Edition', 'Laxmi Publications', '978-8131808320', 1, 2, 10, 9, 'Available', 'AI-R1'),
('AI-S2-002', 'Introduction to Python Programming', 'Y. Daniel Liang', '1st Edition', 'Pearson Education', '978-0132747189', 1, 2, 8, 6, 'Available', 'AI-R2'),
('AI-S3-001', 'Data Structures and Applications', 'Ellis Horowitz & Sartaj Sahni', '2nd Edition', 'Universities Press', '978-8173716164', 1, 3, 10, 7, 'Available', 'AI-R2'),
('AI-S3-002', 'Object Oriented Programming with Java', 'Herbert Schildt', '12th Edition', 'McGraw Hill Education', '978-1260463415', 1, 3, 12, 9, 'Available', 'AI-R2'),
('AI-S4-001', 'Analysis and Design of Algorithms', 'Anany Levitin', '3rd Edition', 'Pearson Education', '978-0132316811', 1, 4, 8, 5, 'Available', 'AI-R3'),
('AI-S4-002', 'Discrete Mathematical Structures', 'Kenneth H. Rosen', '8th Edition', 'McGraw Hill Education', '978-1259676512', 1, 4, 8, 6, 'Available', 'AI-R3'),
('AI-S5-001', 'Artificial Intelligence: A Modern Approach', 'Stuart Russell & Peter Norvig', '4th Edition', 'Pearson Education', '978-0134610993', 1, 5, 6, 3, 'Available', 'AI-R4'),
('AI-S5-002', 'Machine Learning', 'Tom M. Mitchell', '1st Edition', 'McGraw Hill Education', '978-0070428072', 1, 5, 5, 0, 'Issued',    'AI-R4'),
('AI-S6-001', 'Deep Learning', 'Ian Goodfellow & Yoshua Bengio', '1st Edition', 'MIT Press', '978-0262035613', 1, 6, 6, 4, 'Available', 'AI-R5'),
('AI-S6-002', 'Natural Language Processing with Python', 'Steven Bird & Ewan Klein', '1st Edition', 'O''Reilly Media', '978-0596516499', 1, 6, 5, 4, 'Available', 'AI-R5'),
('AI-S7-001', 'Reinforcement Learning: An Introduction', 'Richard S. Sutton & Andrew G. Barto', '2nd Edition', 'MIT Press', '978-0262039246', 1, 7, 5, 4, 'Available', 'AI-R6'),
('AI-S7-002', 'Computer Vision: Algorithms and Applications', 'Richard Szeliski', '2nd Edition', 'Springer', '978-3030343712', 1, 7, 4, 3, 'Available', 'AI-R6'),
('AI-S8-001', 'Big Data Analytics', 'Seema Acharya & Subhashini Chellappan', '2nd Edition', 'Wiley India', '978-8126579518', 1, 8, 6, 5, 'Available', 'AI-R7'),
('AI-S8-002', 'Ethics of Artificial Intelligence and Robotics', 'Vincent C. Muller', '1st Edition', 'Oxford University Press', '978-0198852391', 1, 8, 4, 4, 'Available', 'AI-R7');

-- ============================================================================
-- DEPARTMENT 2: CSE (dept_id = 2)
-- ============================================================================
INSERT INTO Books (book_id, book_name, author_name, edition, publication, isbn, dept_id, semester_id, total_copies, available_copies, status, rack_location) VALUES
('CS-S1-001', 'Applied Physics for Engineers', 'M. N. Avadhanulu & P. G. Kshirsagar', '11th Edition', 'S. Chand Publishing', '978-8121908177', 2, 1, 12, 10, 'Available', 'CS-R1'),
('CS-S1-002', 'Problem Solving Through C Programming', 'E. Balagurusamy', '8th Edition', 'McGraw Hill Education', '978-9353165130', 2, 1, 14, 11, 'Available', 'CS-R1'),
('CS-S2-001', 'Basic Electronics & Communication Engineering', 'D. C. Kulshreshtha', '1st Edition', 'McGraw Hill Education', '978-0071329460', 2, 2, 10, 8, 'Available', 'CS-R1'),
('CS-S2-002', 'Web Technologies: HTML5, CSS3 & JavaScript', 'Uttam K. Roy', '2nd Edition', 'Oxford University Press', '978-0198066224', 2, 2, 9, 7, 'Available', 'CS-R2'),
('CS-S3-001', 'Digital Design and Computer Organization', 'M. Morris Mano', '6th Edition', 'Pearson Education', '978-0134549897', 2, 3, 10, 7, 'Available', 'CS-R2'),
('CS-S3-002', 'Operating System Concepts', 'Abraham Silberschatz & Peter Galvin', '10th Edition', 'Wiley India', '978-1119456339', 2, 3, 10, 6, 'Available', 'CS-R2'),
('CS-S4-001', 'Database Management Systems', 'Ramez Elmasri & Shamkant Navathe', '7th Edition', 'Pearson Education', '978-0133970777', 2, 4, 10, 7, 'Available', 'CS-R3'),
('CS-S4-002', 'Microcontrollers and Embedded Systems', 'Muhammad Ali Mazidi', '2nd Edition', 'Pearson Education', '978-0131194021', 2, 4, 8, 6, 'Available', 'CS-R3'),
('CS-S5-001', 'Computer Networks', 'Andrew S. Tanenbaum & David J. Wetherall', '6th Edition', 'Pearson Education', '978-0132126953', 2, 5, 8, 5, 'Available', 'CS-R4'),
('CS-S5-002', 'Software Engineering: A Practitioner''s Approach', 'Roger S. Pressman', '8th Edition', 'McGraw Hill Education', '978-0078022128', 2, 5, 6, 0, 'Issued',    'CS-R4'),
('CS-S6-001', 'Compilers: Principles, Techniques, and Tools', 'Alfred V. Aho & Jeffrey D. Ullman', '2nd Edition', 'Pearson Education', '978-0321486813', 2, 6, 7, 5, 'Available', 'CS-R5'),
('CS-S6-002', 'Full Stack Java & Spring Boot Development', 'Craig Walls', '6th Edition', 'Manning Publications', '978-1617297571', 2, 6, 7, 5, 'Available', 'CS-R5'),
('CS-S7-001', 'Cloud Computing: Concepts, Technology & Architecture', 'Thomas Erl', '1st Edition', 'Prentice Hall', '978-0133387520', 2, 7, 6, 4, 'Available', 'CS-R6'),
('CS-S7-002', 'Cryptography and Network Security', 'William Stallings', '8th Edition', 'Pearson Education', '978-0134444284', 2, 7, 6, 4, 'Available', 'CS-R6'),
('CS-S8-001', 'Internet of Things: Architecture & Design', 'Raj Kamal', '1st Edition', 'McGraw Hill Education', '978-9352605224', 2, 8, 5, 4, 'Available', 'CS-R7'),
('CS-S8-002', 'Distributed Systems: Principles and Paradigms', 'Maarten van Steen & Andrew S. Tanenbaum', '3rd Edition', 'Pearson Education', '978-1543057386', 2, 8, 5, 5, 'Available', 'CS-R7');

-- ============================================================================
-- DEPARTMENT 3: EEE (dept_id = 3)
-- ============================================================================
INSERT INTO Books (book_id, book_name, author_name, edition, publication, isbn, dept_id, semester_id, total_copies, available_copies, status, rack_location) VALUES
('EE-S1-001', 'Basic Electrical Engineering', 'D. C. Kulshreshtha', '2nd Edition', 'McGraw Hill Education', '978-9353166700', 3, 1, 10, 8, 'Available', 'EE-R1'),
('EE-S1-002', 'Engineering Chemistry', 'P. C. Jain & Monika Jain', '17th Edition', 'Dhanpat Rai Publishing', '978-9352160006', 3, 1, 10, 9, 'Available', 'EE-R1'),
('EE-S2-001', 'Engineering Circuit Analysis', 'William H. Hayt & Jack E. Kemmerly', '9th Edition', 'McGraw Hill Education', '978-1259989025', 3, 2, 9, 7, 'Available', 'EE-R1'),
('EE-S2-002', 'Engineering Mechanics', 'S. S. Bhavikatti', '5th Edition', 'New Age International', '978-8122439557', 3, 2, 8, 6, 'Available', 'EE-R2'),
('EE-S3-001', 'Electric Circuit Analysis', 'A. Sudhakar & Shyammohan S. Palli', '5th Edition', 'McGraw Hill Education', '978-9339219604', 3, 3, 8, 6, 'Available', 'EE-R2'),
('EE-S3-002', 'Analog Electronic Circuits', 'Robert L. Boylestad & Louis Nashelsky', '11th Edition', 'Pearson Education', '978-0132622264', 3, 3, 8, 5, 'Available', 'EE-R2'),
('EE-S4-001', 'Electric Machinery Fundamentals', 'Stephen J. Chapman', '5th Edition', 'McGraw Hill Education', '978-0073529547', 3, 4, 8, 6, 'Available', 'EE-R3'),
('EE-S4-002', 'Electromagnetic Fields and Waves', 'Matthew N. O. Sadiku', '7th Edition', 'Oxford University Press', '978-0190698614', 3, 4, 7, 5, 'Available', 'EE-R3'),
('EE-S5-001', 'Power System Analysis', 'Hadi Saadat', '3rd Edition', 'PSA Publishing', '978-0984543809', 3, 5, 7, 5, 'Available', 'EE-R4'),
('EE-S5-002', 'Control Systems Engineering', 'I. J. Nagrath & M. Gopal', '6th Edition', 'New Age International', '978-9386070111', 3, 5, 6, 0, 'Issued',    'EE-R4'),
('EE-S6-001', 'Power Electronics: Circuits, Devices & Applications', 'Muhammad H. Rashid', '4th Edition', 'Pearson Education', '978-0133125900', 3, 6, 6, 4, 'Available', 'EE-R5'),
('EE-S6-002', 'Digital Signal Processing', 'John G. Proakis & Dimitris Manolakis', '4th Edition', 'Pearson Education', '978-0131873742', 3, 6, 6, 5, 'Available', 'EE-R5'),
('EE-S7-001', 'Switchgear and Protection', 'Sunil S. Rao', '13th Edition', 'Khanna Publishers', '978-8174092328', 3, 7, 5, 4, 'Available', 'EE-R6'),
('EE-S7-002', 'High Voltage Engineering', 'M. S. Naidu & V. Kamaraju', '5th Edition', 'McGraw Hill Education', '978-1259062896', 3, 7, 5, 4, 'Available', 'EE-R6'),
('EE-S8-001', 'Smart Grid: Fundamentals of Design & Analysis', 'James Momoh', '1st Edition', 'Wiley-IEEE Press', '978-0470889398', 3, 8, 4, 3, 'Available', 'EE-R7'),
('EE-S8-002', 'Electric and Hybrid Vehicles', 'Iqbal Husain', '3rd Edition', 'CRC Press', '978-1138042483', 3, 8, 5, 4, 'Available', 'EE-R7');

-- ============================================================================
-- DEPARTMENT 4: ME (dept_id = 4)
-- ============================================================================
INSERT INTO Books (book_id, book_name, author_name, edition, publication, isbn, dept_id, semester_id, total_copies, available_copies, status, rack_location) VALUES
('ME-S1-001', 'Elements of Mechanical Engineering', 'K. R. Gopalakrishna', '14th Edition', 'Subhas Stores', '978-8190445306', 4, 1, 12, 10, 'Available', 'ME-R1'),
('ME-S1-002', 'Computer Aided Engineering Drawing', 'K. R. Gopalakrishna', '10th Edition', 'Subhas Stores', '978-8190445320', 4, 1, 10, 8, 'Available', 'ME-R1'),
('ME-S2-001', 'Engineering Physics & Materials', 'S. O. Pillai', '8th Edition', 'New Age International', '978-9386418500', 4, 2, 10, 9, 'Available', 'ME-R1'),
('ME-S2-002', 'Workshop & Manufacturing Technology', 'Hajra Choudhury', '15th Edition', 'Media Promoters', '978-8185099149', 4, 2, 9, 7, 'Available', 'ME-R2'),
('ME-S3-001', 'Basic and Applied Thermodynamics', 'P. K. Nag', '6th Edition', 'McGraw Hill Education', '978-9352606429', 4, 3, 10, 7, 'Available', 'ME-R2'),
('ME-S3-002', 'Strength of Materials', 'R. K. Bansal', '6th Edition', 'Laxmi Publications', '978-8131808146', 4, 3, 9, 7, 'Available', 'ME-R2'),
('ME-S4-001', 'Fluid Mechanics and Hydraulic Machines', 'R. K. Bansal', '10th Edition', 'Laxmi Publications', '978-8131808153', 4, 4, 9, 6, 'Available', 'ME-R3'),
('ME-S4-002', 'Kinematics of Machinery', 'S. S. Rattan', '5th Edition', 'McGraw Hill Education', '978-9353166281', 4, 4, 8, 6, 'Available', 'ME-R3'),
('ME-S5-001', 'Design of Machine Elements', 'V. B. Bhandari', '5th Edition', 'McGraw Hill Education', '978-9390113439', 4, 5, 8, 6, 'Available', 'ME-R4'),
('ME-S5-002', 'Heat and Mass Transfer', 'R. K. Rajput', '7th Edition', 'S. Chand Publishing', '978-8121926171', 4, 5, 5, 0, 'Issued',    'ME-R4'),
('ME-S6-001', 'Finite Element Method in Engineering', 'S. S. Rao', '6th Edition', 'Butterworth-Heinemann', '978-0128117682', 4, 6, 6, 4, 'Available', 'ME-R5'),
('ME-S6-002', 'CAD/CAM: Principles and Applications', 'P. N. Rao', '3rd Edition', 'McGraw Hill Education', '978-0070681934', 4, 6, 6, 5, 'Available', 'ME-R5'),
('ME-S7-001', 'Control Engineering & Mechatronics', 'W. Bolton', '7th Edition', 'Pearson Education', '978-1292247991', 4, 7, 5, 4, 'Available', 'ME-R6'),
('ME-S7-002', 'Operations Research', 'Hamdy A. Taha', '10th Edition', 'Pearson Education', '978-0134444017', 4, 7, 6, 5, 'Available', 'ME-R6'),
('ME-S8-001', 'Additive Manufacturing Technologies', 'Ian Gibson & David Rosen', '3rd Edition', 'Springer', '978-3030561260', 4, 8, 4, 3, 'Available', 'ME-R7'),
('ME-S8-002', 'Renewable Energy Sources & Systems', 'G. D. Rai', '5th Edition', 'Khanna Publishers', '978-8174091734', 4, 8, 5, 5, 'Available', 'ME-R7');

-- 7. Sample Book_Issue Records (Relative to CURDATE() so overdue & due-soon notifications always work)
INSERT INTO Book_Issue (issue_id, book_id, user_type, borrower_id, request_type, request_date, issue_date, due_date, approved_by, status, remarks) VALUES
-- Active Issued (On-time, due in 2 days -> triggers "Due Soon" notification for 4GH23CS001)
(1, 'CS-S5-001', 'STUDENT', '4GH23CS001', 'ISSUE', DATE_SUB(CURDATE(), INTERVAL 12 DAY), DATE_SUB(CURDATE(), INTERVAL 12 DAY), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 1, 'ISSUED', 'Regular semester textbook issue'),
-- Active Issued (Overdue by 5 days -> triggers "Overdue" notification + Fine alert for 4GH23CS001)
(2, 'CS-S5-002', 'STUDENT', '4GH23CS001', 'ISSUE', DATE_SUB(CURDATE(), INTERVAL 19 DAY), DATE_SUB(CURDATE(), INTERVAL 19 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 1, 'ISSUED', 'Overdue textbook - fine accruing'),
-- Active Issued (Overdue by 3 days for AI student)
(3, 'AI-S5-002', 'STUDENT', '4GH23AI001', 'ISSUE', DATE_SUB(CURDATE(), INTERVAL 17 DAY), DATE_SUB(CURDATE(), INTERVAL 17 DAY), DATE_SUB(CURDATE(), INTERVAL 3 DAY), 1, 'ISSUED', 'AI&ML Lab reference'),
-- Active Issued (Due in 9 days for EEE student)
(4, 'EE-S5-002', 'STUDENT', '4GH23EE001', 'ISSUE', DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 9 DAY), 1, 'ISSUED', 'Control Systems textbook'),
-- Active Issued (Due in 1 day for ME student)
(5, 'ME-S5-002', 'STUDENT', '4GH23ME001', 'ISSUE', DATE_SUB(CURDATE(), INTERVAL 13 DAY), DATE_SUB(CURDATE(), INTERVAL 13 DAY), DATE_ADD(CURDATE(), INTERVAL 1 DAY), 2, 'ISSUED', 'Thermal lab preparation'),
-- Teacher Reservation (RESERVED)
(6, 'CS-S6-002', 'TEACHER', 'GECH-CSE-T01', 'RESERVE', DATE_SUB(CURDATE(), INTERVAL 2 DAY), NULL, DATE_ADD(CURDATE(), INTERVAL 7 DAY), 1, 'RESERVED', 'Reserved for Java Activity demo'),
-- Pending Student Issue Request (PENDING for Librarian approval)
(7, 'CS-S4-001', 'STUDENT', '4GH23CS002', 'ISSUE', CURDATE(), NULL, NULL, NULL, 'PENDING', 'Requested for DBMS preparation'),
-- Pending Student Issue Request (PENDING for Librarian approval)
(8, 'AI-S5-001', 'STUDENT', '4GH23AI001', 'ISSUE', CURDATE(), NULL, NULL, NULL, 'PENDING', 'Requested for AI module study'),
-- Returned Books (Historical)
(9,  'CS-S3-002', 'STUDENT', '4GH23CS001', 'ISSUE', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_SUB(CURDATE(), INTERVAL 16 DAY), 1, 'RETURNED', 'Returned with late fine'),
(10, 'AI-S3-001', 'STUDENT', '4GH24AI012', 'ISSUE', DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 6 DAY),  1, 'RETURNED', 'Returned on time'),
(11, 'EE-S3-001', 'STUDENT', '4GH23EE010', 'ISSUE', DATE_SUB(CURDATE(), INTERVAL 25 DAY), DATE_SUB(CURDATE(), INTERVAL 25 DAY), DATE_SUB(CURDATE(), INTERVAL 11 DAY), 2, 'RETURNED', 'Returned on time'),
(12, 'ME-S3-001', 'TEACHER', 'GECH-ME-T01', 'ISSUE', DATE_SUB(CURDATE(), INTERVAL 40 DAY), DATE_SUB(CURDATE(), INTERVAL 40 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY), 1, 'RETURNED', 'Faculty reference returned');

-- 8. Sample Book_Return Records
INSERT INTO Book_Return (return_id, issue_id, book_id, user_type, borrower_id, return_date, days_overdue, fine_amount, received_by, remarks) VALUES
(1, 9,  'CS-S3-002', 'STUDENT', '4GH23CS001', DATE_SUB(CURDATE(), INTERVAL 13 DAY), 3, 15.00, 1, 'Returned 3 days late - Rs. 15 fine collected'),
(2, 10, 'AI-S3-001', 'STUDENT', '4GH24AI012', DATE_SUB(CURDATE(), INTERVAL 8 DAY),  0, 0.00,  1, 'Returned in good condition'),
(3, 11, 'EE-S3-001', 'STUDENT', '4GH23EE010', DATE_SUB(CURDATE(), INTERVAL 12 DAY), 0, 0.00,  2, 'Returned before due date'),
(4, 12, 'ME-S3-001', 'TEACHER', 'GECH-ME-T01', DATE_SUB(CURDATE(), INTERVAL 11 DAY), 0, 0.00,  1, 'Faculty reference returned');
