-- ============================================================================
-- Assignment 5 — SQL and Database
-- 1. Tables: Student, Course, Enrollment (PK & FK relationships)
-- 2. Seed Data: 12 Student records, 6 Course records, Enrollment records
-- 3. Filtering Queries: WHERE, IN, BETWEEN, LIKE
-- 4. Join Queries: INNER JOIN, LEFT JOIN
-- 5. Aggregation Report: GROUP BY, HAVING, COUNT, AVG
-- 6. Transaction Demo: COMMIT and ROLLBACK
-- ============================================================================

-- 1. Schema Design
CREATE TABLE Student (
    student_id   INT PRIMARY KEY,
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(120) NOT NULL UNIQUE,
    department   VARCHAR(50)  NOT NULL,
    gpa          DECIMAL(3, 2) NOT NULL CHECK (gpa BETWEEN 0.00 AND 10.00),
    enrolled_yr  INT NOT NULL
);

CREATE TABLE Course (
    course_id    VARCHAR(10) PRIMARY KEY,
    course_title VARCHAR(100) NOT NULL,
    department   VARCHAR(50)  NOT NULL,
    credits      INT NOT NULL CHECK (credits > 0),
    fee          DECIMAL(8, 2) NOT NULL CHECK (fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id    INT NOT NULL,
    course_id     VARCHAR(10) NOT NULL,
    score         DECIMAL(5, 2) NOT NULL CHECK (score BETWEEN 0.00 AND 100.00),
    enrolled_on   DATE NOT NULL,
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES Student(student_id),
    CONSTRAINT fk_enrollment_course  FOREIGN KEY (course_id)  REFERENCES Course(course_id)
);

-- 2. Insert 12 Student records (>= 10 required) and 6 Course records (>= 5 required)
INSERT INTO Student (student_id, full_name, email, department, gpa, enrolled_yr) VALUES
    (101, 'Aarav Sharma',    'aarav.sharma@hcl.edu',    'CSE', 9.15, 2024),
    (102, 'Bhavya Nair',     'bhavya.nair@hcl.edu',     'ECE', 8.40, 2024),
    (103, 'Chirag Patel',    'chirag.patel@hcl.edu',    'IT',  7.85, 2023),
    (104, 'Divya Iyer',      'divya.iyer@hcl.edu',      'CSE', 9.45, 2024),
    (105, 'Eshan Verma',     'eshan.verma@hcl.edu',     'MECH',7.10, 2023),
    (106, 'Farah Khan',      'farah.khan@hcl.edu',      'IT',  8.75, 2024),
    (107, 'Gautam Rao',      'gautam.rao@hcl.edu',      'ECE', 6.95, 2022),
    (108, 'Harini Menon',    'harini.menon@hcl.edu',    'CSE', 9.60, 2024),
    (109, 'Ishaan Gupta',    'ishaan.gupta@hcl.edu',    'IT',  7.50, 2023),
    (110, 'Jhanvi Reddy',    'jhanvi.reddy@hcl.edu',    'CSE', 8.90, 2024),
    (111, 'Kiran Das',       'kiran.das@hcl.edu',       'MECH',6.80, 2022),
    (112, 'Lavanya Joshi',   'lavanya.joshi@hcl.edu',   'ECE', 8.20, 2024);

INSERT INTO Course (course_id, course_title, department, credits, fee) VALUES
    ('CS301', 'Database Systems',          'CSE',  4, 15000.00),
    ('CS302', 'Modern Java Programming',   'CSE',  4, 16000.00),
    ('IT204', 'Web Engineering',           'IT',   3, 12500.00),
    ('EC201', 'Digital Signal Processing', 'ECE',  4, 14000.00),
    ('ME105', 'Thermodynamics',            'MECH', 3, 11000.00),
    ('CS410', 'Cloud Native Systems',      'CSE',  4, 18000.00);

-- Note: Student 111 (Kiran Das) and Course CS410 intentionally have no enrollments
-- to demonstrate LEFT JOIN NULL rows clearly.
INSERT INTO Enrollment (enrollment_id, student_id, course_id, score, enrolled_on) VALUES
    (1,  101, 'CS301', 92.00, '2026-01-10'),
    (2,  101, 'CS302', 94.50, '2026-01-10'),
    (3,  102, 'EC201', 84.00, '2026-01-11'),
    (4,  102, 'CS301', 79.00, '2026-01-11'),
    (5,  103, 'IT204', 76.50, '2026-01-12'),
    (6,  103, 'CS302', 81.00, '2026-01-12'),
    (7,  104, 'CS301', 95.00, '2026-01-12'),
    (8,  104, 'CS302', 91.00, '2026-01-12'),
    (9,  105, 'ME105', 68.00, '2026-01-13'),
    (10, 106, 'IT204', 88.00, '2026-01-14'),
    (11, 107, 'EC201', 71.00, '2026-01-14'),
    (12, 108, 'CS301', 97.00, '2026-01-15'),
    (13, 108, 'CS302', 93.00, '2026-01-15'),
    (14, 109, 'IT204', 74.00, '2026-01-16'),
    (15, 110, 'CS302', 89.00, '2026-01-16'),
    (16, 112, 'EC201', 83.00, '2026-01-17');

-- 3. SELECT Queries using WHERE, IN, BETWEEN, and LIKE
-- 3a. WHERE + IN
SELECT student_id, full_name, department, gpa
FROM Student
WHERE department IN ('CSE', 'IT')
ORDER BY gpa DESC;

-- 3b. WHERE + BETWEEN
SELECT student_id, full_name, department, gpa
FROM Student
WHERE gpa BETWEEN 8.00 AND 9.20
ORDER BY gpa DESC;

-- 3c. WHERE + LIKE
SELECT student_id, full_name, email
FROM Student
WHERE full_name LIKE 'A%' OR full_name LIKE '%an%'
ORDER BY student_id;

-- 4. JOIN Queries: INNER JOIN and LEFT JOIN
-- 4a. INNER JOIN: students with active course enrollments
SELECT s.student_id, s.full_name, c.course_id, c.course_title, e.score
FROM Student s
INNER JOIN Enrollment e ON s.student_id = e.student_id
INNER JOIN Course c     ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_id;

-- 4b. LEFT JOIN: all students including those without enrollments (Kiran Das -> NULL)
SELECT s.student_id, s.full_name, s.department, c.course_id, c.course_title, e.score
FROM Student s
LEFT JOIN Enrollment e ON s.student_id = e.student_id
LEFT JOIN Course c     ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_id;

-- 5. Course-wise Report using GROUP BY, HAVING, COUNT, and AVG
SELECT c.course_id,
       c.course_title,
       COUNT(e.enrollment_id)        AS enrolled_count,
       ROUND(AVG(e.score), 2)        AS avg_score
FROM Course c
INNER JOIN Enrollment e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_title
HAVING COUNT(e.enrollment_id) >= 3 AND AVG(e.score) >= 80.00
ORDER BY avg_score DESC;

-- 6. Transaction Demonstration (COMMIT and ROLLBACK)
-- 6a. Successful Transaction (COMMIT)
START TRANSACTION;
INSERT INTO Enrollment (enrollment_id, student_id, course_id, score, enrolled_on)
VALUES (17, 111, 'CS410', 85.00, '2026-01-20');
UPDATE Student SET gpa = 7.35 WHERE student_id = 111;
COMMIT;

-- Verify committed changes persist
SELECT s.student_id, s.full_name, s.gpa, e.course_id, e.score
FROM Student s
JOIN Enrollment e ON s.student_id = e.student_id
WHERE s.student_id = 111;

-- 6b. Rolled-back Transaction (ROLLBACK)
START TRANSACTION;
UPDATE Student SET gpa = 0.00 WHERE student_id = 101;
DELETE FROM Enrollment WHERE enrollment_id = 1;
ROLLBACK;

-- Verify rolled-back changes did NOT persist
SELECT s.student_id, s.full_name, s.gpa, e.enrollment_id, e.course_id
FROM Student s
JOIN Enrollment e ON s.student_id = e.student_id
WHERE s.student_id = 101
ORDER BY e.enrollment_id;
