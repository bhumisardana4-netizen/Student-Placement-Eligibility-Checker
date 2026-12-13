-- ============================================================================
-- Student Placement Eligibility Checker - Sample Seed Data
-- Run schema.sql first, then run this file inside student_eligibility_db.
-- Uses INSERT IGNORE so re-running does not create duplicate records.
-- ============================================================================

USE student_eligibility_db;

-- 1. Initial Admin Account (default credentials: admin / admin123)
-- To change credentials later in MySQL:
--   UPDATE admin
--   SET username = 'new_user', password = 'new_password'
--   WHERE admin_id = 1;
INSERT IGNORE INTO admin (username, password, full_name)
VALUES ('admin', 'admin123', 'Placement Administrator');

-- 2. Sample Students (includes optional family_income values and NULL case)
INSERT IGNORE INTO students
    (name, age, email, cgpa, marks_10th, marks_12th, attendance, backlogs, technical_skills, family_income)
VALUES
    ('Bhumi Sharma', 19, 'bhumi.sharma@college.edu', 8.75, 92.00, 84.50, 88.00, 0, 'Java, SQL, Python', 320000.00),
    ('Aarav Patel', 20, 'aarav.patel@college.edu', 7.40, 85.00, 78.00, 76.00, 1, 'C++, Python', 450000.00),
    ('Sneha Nair', 19, 'sneha.nair@college.edu', 6.40, 72.00, 68.00, 70.00, 2, 'HTML, CSS', 180000.00),
    ('Rohan Verma', 20, 'rohan.verma@college.edu', 9.10, 94.00, 91.00, 92.00, 0, 'Java, SQL, DSA', 750000.00),
    ('Kavya Iyer', 19, 'kavya.iyer@college.edu', 8.20, 88.00, 86.00, 84.00, 0, 'Java, Web Development', NULL);

-- 3. Sample Companies
INSERT IGNORE INTO companies (company_name, job_role, location)
VALUES
    ('TCS', 'Assistant System Engineer', 'Bengaluru'),
    ('Infosys', 'Systems Engineer', 'Pune'),
    ('Wipro', 'Project Engineer', 'Hyderabad'),
    ('Zoho', 'Software Developer', 'Chennai');

-- 4. Sample Eligibility Criteria (every sample company has matching criteria)
INSERT IGNORE INTO eligibility_criteria
    (company_id, min_cgpa, min_10th, min_12th, min_attendance, max_backlogs, required_skills)
SELECT company_id, 7.00, 75.00, 75.00, 75.00, 1, 'Java'
FROM companies WHERE company_name = 'TCS';

INSERT IGNORE INTO eligibility_criteria
    (company_id, min_cgpa, min_10th, min_12th, min_attendance, max_backlogs, required_skills)
SELECT company_id, 7.50, 80.00, 80.00, 80.00, 0, 'Java, SQL'
FROM companies WHERE company_name = 'Infosys';

INSERT IGNORE INTO eligibility_criteria
    (company_id, min_cgpa, min_10th, min_12th, min_attendance, max_backlogs, required_skills)
SELECT company_id, 6.50, 65.00, 65.00, 75.00, 1, 'Python'
FROM companies WHERE company_name = 'Wipro';

INSERT IGNORE INTO eligibility_criteria
    (company_id, min_cgpa, min_10th, min_12th, min_attendance, max_backlogs, required_skills)
SELECT company_id, 8.50, 85.00, 85.00, 85.00, 0, 'DSA'
FROM companies WHERE company_name = 'Zoho';
