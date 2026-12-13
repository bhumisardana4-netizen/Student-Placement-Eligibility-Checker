# Student Placement Eligibility Checker

A console-based Java + MySQL + JDBC application built for **3rd Semester B.E. CSE (Continuous Evaluation 4)** to help placement administrators manage student records, company requirements, eligibility checks, and placement reports.

---

## 1. Problem Statement

Placement cells evaluate many students against different company eligibility rules (CGPA, 10th/12th marks, attendance, backlogs, and technical skills). Checking these conditions manually is slow and error-prone. This application stores student and company data in MySQL, evaluates each condition automatically through Java, explains exact rejection reasons when a student is not eligible, and saves results for reporting.

---

## 2. Features

1. **Admin Authentication:** Login with MySQL-backed credentials (`admin` table), maximum 3 login attempts, personalized welcome message, and Logout.
2. **Student Management (CRUD):** Add, view all, search by ID, search by name, update, and delete students (with confirmation, input validation, and sequential ID allocation that reuses deleted IDs).
3. **Company & Eligibility Criteria Management (CRUD):** Add, view, search, update, and delete companies (with sequential ID allocation reusing deleted IDs), plus manage per-company eligibility criteria stored in MySQL (`ON DELETE CASCADE` respected).
4. **Placement Eligibility Engine:** Evaluates CGPA, 10th%, 12th%, attendance, backlogs, and comma-separated case-insensitive technical skills (`Java` will not falsely match `JavaScript`), displays `PASS`/`FAIL` per check and rejection reasons, and saves/updates results in `eligibility_results`.
5. **Placement Reports:** Placement summary with totals and eligibility rate, eligible students for a selected company, non-eligible students report, individual student eligibility report, and company-wise statistics.

---

## 3. Technology Stack

- **Language:** Java (Java 17+ compatible)
- **Database:** MySQL 8.0 (`student_eligibility_db`)
- **Connectivity:** JDBC + MySQL Connector/J (`lib/mysql-connector-j-*.jar`)
- **Core Concepts:** OOP, Encapsulation, `ArrayList`, `HashMap`, `HashSet`, `Comparable`, Exception Handling, `PreparedStatement`, `try-with-resources`, and basic Stream API filtering.

---

## 4. Project Folder Structure

```text
StudentPlacementEligibilityChecker/
├── database/
│   ├── schema.sql
│   └── sample_data.sql
├── lib/
│   └── mysql-connector-j-26.10.0.jar   (placed locally, ignored by Git)
├── src/
│   ├── app/
│   │   └── Main.java
│   ├── dao/
│   │   ├── AdminDAO.java
│   │   ├── CompanyDAO.java
│   │   ├── EligibilityCriteriaDAO.java
│   │   ├── EligibilityDAO.java
│   │   ├── IdAllocator.java
│   │   └── StudentDAO.java
│   ├── model/
│   │   ├── Admin.java
│   │   ├── Company.java
│   │   ├── EligibilityCriteria.java
│   │   ├── EligibilityResult.java
│   │   └── Student.java
│   ├── service/
│   │   ├── AuthService.java
│   │   ├── CompanyService.java
│   │   ├── EligibilityCriteriaService.java
│   │   ├── EligibilityService.java
│   │   ├── ReportService.java
│   │   └── StudentService.java
│   └── util/
│       ├── DBConnection.java
│       └── InputValidator.java
├── db.properties.example
├── .gitignore
└── README.md
```

---

## 5. MySQL Database Design (`student_eligibility_db`)

Defined in [schema.sql](database/schema.sql) and seeded by [sample_data.sql](database/sample_data.sql):

1. **`admin`** — `admin_id` (PK), `username` (UNIQUE), `password`, `full_name`, `created_at`
2. **`students`** — `student_id` (PK), `name`, `age`, `email` (UNIQUE), `cgpa`, `marks_10th`, `marks_12th`, `attendance`, `backlogs`, `technical_skills`, `family_income` (nullable), `created_at`
3. **`companies`** — `company_id` (PK), `company_name` (UNIQUE), `job_role`, `location`, `created_at`
4. **`eligibility_criteria`** — `criteria_id` (PK), `company_id` (UNIQUE FK → `companies`), `min_cgpa`, `min_10th`, `min_12th`, `min_attendance`, `max_backlogs`, `required_skills`
5. **`eligibility_results`** — `result_id` (PK), `student_id` (FK → `students`), `company_id` (FK → `companies`), 6 check flags, `is_eligible`, `rejection_reasons`, `checked_at`, `UNIQUE (student_id, company_id)`

---

## 6. Setup & How to Run

### Step 1: Create the MySQL Database
Open MySQL Workbench (or `mysql` CLI) and execute:
1. `database/schema.sql`
2. `database/sample_data.sql`

> **Demo Admin Login Credentials (seeded by `database/sample_data.sql`):**
> - **Username:** `admin`
> - **Password:** `admin123`
> - **Full Name:** `Placement Administrator`
>
> To change credentials in MySQL:
> ```sql
> UPDATE admin SET username = 'new_admin', password = 'new_password' WHERE admin_id = 1;
> ```

### Step 2: Configure JDBC (`db.properties`)
1. Download/place `mysql-connector-j-*.jar` inside `lib/`.
2. Copy `db.properties.example` to `db.properties`:
   ```properties
   db.url=jdbc:mysql://localhost:3306/student_eligibility_db
   db.username=root
   db.password=YOUR_MYSQL_PASSWORD
   ```
   *(Note: `db.properties` is listed in `.gitignore` so your password is never pushed to GitHub.)*

### Step 3: Compile and Run
**Using Terminal (from project root):**
```powershell
mkdir out -Force
javac -d out -cp "lib/*" -sourcepath src src/app/Main.java
java -cp "out;lib/*" app.Main
```

**Using VS Code or Eclipse:**
- **VS Code:** Open the `StudentPlacementEligibilityChecker` root folder; `.vscode/settings.json` configures `src` as source path, `out` as output, and `lib/**/*.jar` as referenced libraries.
- **Eclipse:** `File -> Import -> Existing Projects into Workspace` (or Java Project from existing source), set `src` as Source Folder, and add `lib/mysql-connector-j-*.jar` to `Build Path -> Libraries`.

---

## 7. Sample Console Output

```text
========================================
 STUDENT PLACEMENT ELIGIBILITY CHECKER
========================================
Welcome to the Student Placement Eligibility Checker!

Connecting to MySQL...
Database Connected Successfully!
Database: student_eligibility_db

--------- ADMIN LOGIN ---------
Username: admin
Password: ********

Login successful! Welcome, Placement Administrator.

========================================
 ADMIN DASHBOARD
 Logged in as: Placement Administrator
========================================
1. Manage Students
2. Manage Companies
3. Check Eligibility
4. Generate Reports
5. Logout
6. Exit
Enter your choice: 3
...
========================================
 STUDENT ELIGIBILITY REPORT
========================================
Student: Rohan Verma (ID: 4)
Company: Wipro (ID: 3)

CGPA Check       : PASS
10th Check       : PASS
12th Check       : PASS
Attendance Check : PASS
Backlog Check    : PASS
Technical Skills : FAIL

Overall Result: NOT ELIGIBLE
Rejection Reasons:
- Missing required technical skill(s): Python
Result saved to MySQL (Result ID: 2).
```

---

## 8. Future Improvements

- Password hashing (e.g., SHA-256 / BCrypt) for admin credentials
- Exporting placement eligibility reports to CSV
- Bulk student import and student-facing console/portal view
