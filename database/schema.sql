-- ============================================================================
-- Student Placement Eligibility Checker - MySQL Database Schema
-- Database: student_eligibility_db
-- ============================================================================

CREATE DATABASE IF NOT EXISTS student_eligibility_db;
USE student_eligibility_db;

-- 1. Admin table for administrator authentication
CREATE TABLE IF NOT EXISTS admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Students table for academic, skill, and optional family income details
-- Note: StudentDAO explicitly allocates the smallest available positive student_id
-- inside a transaction (reusing deleted IDs); AUTO_INCREMENT is retained only
-- for compatibility with direct SQL inserts.
CREATE TABLE IF NOT EXISTS students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    cgpa DECIMAL(4,2) NOT NULL,
    marks_10th DECIMAL(5,2) NOT NULL,
    marks_12th DECIMAL(5,2) NOT NULL,
    attendance DECIMAL(5,2) NOT NULL,
    backlogs INT NOT NULL DEFAULT 0,
    technical_skills VARCHAR(255) NOT NULL,
    family_income DECIMAL(12,2) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_student_age CHECK (age > 0),
    CONSTRAINT chk_student_cgpa CHECK (cgpa >= 0 AND cgpa <= 10),
    CONSTRAINT chk_student_10th CHECK (marks_10th >= 0 AND marks_10th <= 100),
    CONSTRAINT chk_student_12th CHECK (marks_12th >= 0 AND marks_12th <= 100),
    CONSTRAINT chk_student_attendance CHECK (attendance >= 0 AND attendance <= 100),
    CONSTRAINT chk_student_backlogs CHECK (backlogs >= 0),
    CONSTRAINT chk_student_income CHECK (family_income IS NULL OR family_income >= 0)
);

-- 3. Companies table for recruiting companies
-- Note: CompanyDAO explicitly allocates the smallest available positive company_id
-- inside a transaction (reusing deleted IDs) and supports atomic company +
-- eligibility_criteria insertion; AUTO_INCREMENT is retained only for compatibility
-- with direct SQL inserts.
CREATE TABLE IF NOT EXISTS companies (
    company_id INT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL UNIQUE,
    job_role VARCHAR(100) NOT NULL DEFAULT 'Software Engineer',
    location VARCHAR(100) NOT NULL DEFAULT 'India',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 4. Eligibility criteria table linked 1-to-1 with companies
CREATE TABLE IF NOT EXISTS eligibility_criteria (
    criteria_id INT AUTO_INCREMENT PRIMARY KEY,
    company_id INT NOT NULL UNIQUE,
    min_cgpa DECIMAL(4,2) NOT NULL,
    min_10th DECIMAL(5,2) NOT NULL,
    min_12th DECIMAL(5,2) NOT NULL,
    min_attendance DECIMAL(5,2) NOT NULL,
    max_backlogs INT NOT NULL DEFAULT 0,
    required_skills VARCHAR(255) NOT NULL,
    CONSTRAINT fk_criteria_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON DELETE CASCADE,
    CONSTRAINT chk_criteria_cgpa CHECK (min_cgpa >= 0 AND min_cgpa <= 10),
    CONSTRAINT chk_criteria_10th CHECK (min_10th >= 0 AND min_10th <= 100),
    CONSTRAINT chk_criteria_12th CHECK (min_12th >= 0 AND min_12th <= 100),
    CONSTRAINT chk_criteria_attendance CHECK (min_attendance >= 0 AND min_attendance <= 100),
    CONSTRAINT chk_criteria_backlogs CHECK (max_backlogs >= 0)
);

-- 5. Eligibility results table storing placement check status and rejection reasons
CREATE TABLE IF NOT EXISTS eligibility_results (
    result_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    company_id INT NOT NULL,
    cgpa_passed BOOLEAN NOT NULL,
    tenth_passed BOOLEAN NOT NULL,
    twelfth_passed BOOLEAN NOT NULL,
    attendance_passed BOOLEAN NOT NULL,
    backlogs_passed BOOLEAN NOT NULL,
    skills_passed BOOLEAN NOT NULL,
    is_eligible BOOLEAN NOT NULL,
    rejection_reasons TEXT NULL,
    checked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_result_student
        FOREIGN KEY (student_id) REFERENCES students(student_id)
        ON DELETE CASCADE,
    CONSTRAINT fk_result_company
        FOREIGN KEY (company_id) REFERENCES companies(company_id)
        ON DELETE CASCADE,
    CONSTRAINT uq_student_company UNIQUE (student_id, company_id)
);
