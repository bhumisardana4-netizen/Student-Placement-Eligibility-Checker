# Student Placement Eligibility Checker

## 1. Problem Statement

The Student Placement Eligibility Checker is a Java-based application designed to help administrators check whether students are eligible for different company placement criteria.

The system stores student academic details and company eligibility requirements. It automatically compares student details with company criteria and displays the eligibility result along with rejection reasons when the student is not eligible.

## 2. Objectives

- Maintain student academic and skill details.
- Maintain company placement eligibility criteria.
- Check student eligibility automatically.
- Display individual eligibility checks.
- Display rejection reasons for ineligible students.
- Store student and company data using file persistence.
- Demonstrate core Java concepts such as OOP, collections, exception handling and file handling.

## 3. Current Scope

### Student Management
- Add Student
- View Students
- Update Student
- Delete Student

### Company Management
- Add Company
- View Companies

### Eligibility Checking
The system checks:

- CGPA
- 10th percentage
- 12th percentage
- Attendance
- Backlogs
- Technical Skill

The final result is displayed as:

- ELIGIBLE
- NOT ELIGIBLE

For an ineligible student, the system also displays the reasons for rejection.

## 4. Technology Used

- Java
- ArrayList
- FileWriter
- FileReader
- BufferedReader
- Exception Handling
- Object-Oriented Programming
- VS Code
- Git & GitHub

## 5. Application Flow

```text
Start Application
       |
       v
Admin Dashboard
       |
       +---- Add/View/Update/Delete Student
       |
       +---- Add/View Company
       |
       +---- Check Eligibility
                    |
                    v
          Compare Student Data
          with Company Criteria
                    |
             +------+------+
             |             |
             v             v
         ELIGIBLE     NOT ELIGIBLE
                           |
                           v
                    Show Rejection
                       Reasons
```

## 6. File Persistence

The application uses text files to preserve data between program executions.

Files used:

- `students.txt`
- `companies.txt`

Student and company data is loaded when the application starts and saved after relevant operations.

Therefore, data is not lost when the application is closed.

## 7. Java Concepts Demonstrated

### OOP
- Classes and Objects
- Encapsulation
- Constructors
- Getters and Setters

### Collections
- ArrayList

### Exception Handling
- try-catch
- Handling invalid user input

### File Handling
- FileWriter
- FileReader
- BufferedReader

### Methods
Separate methods are used for different operations such as adding, viewing, updating, deleting and checking eligibility.

## 8. Current Status

The following modules are currently implemented:

- Admin Dashboard
- Student Management
- Company Management
- Eligibility Checking
- Rejection Reason Display
- Exception Handling
- File Persistence

## 9. Future Scope

The following features can be integrated in later project evaluation stages:

- MySQL database integration using JDBC
- Frontend interface
- Advanced reports
- Additional placement and scholarship modules

## 10. How to Run

Open the project in VS Code.

Compile:

```bash
javac *.java
```

Run:

```bash
java Main
```

The application runs through a console-based Admin Dashboard.