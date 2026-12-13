package app;

import model.Admin;
import model.Company;
import model.EligibilityCriteria;
import model.EligibilityResult;
import model.Student;
import service.AuthService;
import service.CompanyService;
import service.EligibilityCriteriaService;
import service.EligibilityService;
import service.ReportService;
import service.StudentService;
import util.DBConnection;
import util.InputValidator;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console entry point for the Student Placement Eligibility Checker.
 */
public class Main {

    private static final int MAX_LOGIN_ATTEMPTS = 3;

    private static final Scanner sc = new Scanner(System.in);
    private static final AuthService authService = new AuthService();
    private static final StudentService studentService = new StudentService();
    private static final CompanyService companyService = new CompanyService();
    private static final EligibilityCriteriaService criteriaService = new EligibilityCriteriaService();
    private static final EligibilityService eligibilityService = new EligibilityService();
    private static final ReportService reportService = new ReportService();

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println(" STUDENT PLACEMENT ELIGIBILITY CHECKER");
        System.out.println("========================================");
        System.out.println("Welcome to the Student Placement Eligibility Checker!\n");

        if (!DBConnection.testConnection()) {
            System.out.println("Unable to start application. Please check MySQL and db.properties.");
            sc.close();
            return;
        }

        while (true) {
            Admin loggedInAdmin = performLogin();
            if (loggedInAdmin == null) {
                System.out.println("\nMaximum login attempts (" + MAX_LOGIN_ATTEMPTS + ") exceeded. Terminating application.");
                break;
            }

            System.out.println("\nLogin successful! Welcome, " + loggedInAdmin.getFullName() + ".");
            boolean loggedOut = showDashboard();
            if (!loggedOut || !confirm("Do you want to login again? (yes/no): ")) {
                break;
            }
        }

        System.out.println("Thank you for using the system. Goodbye!");
        sc.close();
    }

    // ================= AUTHENTICATION =================

    private static Admin performLogin() {
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            System.out.println("\n--------- ADMIN LOGIN ---------");
            System.out.print("Username: ");
            String username = sc.nextLine();
            System.out.print("Password: ");
            String password = sc.nextLine();

            Admin admin = authService.login(username, password);
            if (admin != null) {
                return admin;
            }

            int remaining = MAX_LOGIN_ATTEMPTS - attempt;
            System.out.println(remaining > 0
                    ? "Invalid username or password. Attempts remaining: " + remaining
                    : "Invalid username or password.");
        }
        return null;
    }

    private static boolean showDashboard() {
        while (authService.isLoggedIn()) {
            System.out.println("\n========================================");
            System.out.println(" ADMIN DASHBOARD");
            System.out.println(" Logged in as: " + authService.getLoggedInAdmin().getFullName());
            System.out.println("========================================");
            int choice = printOptionsAndReadChoice(
                    "1. Manage Students",
                    "2. Manage Companies",
                    "3. Check Eligibility",
                    "4. Generate Reports",
                    "5. Logout",
                    "6. Exit"
            );

            switch (choice) {
                case 1 -> manageStudentsMenu();
                case 2 -> manageCompaniesMenu();
                case 3 -> checkEligibilityMenu();
                case 4 -> reportsMenu();
                case 5 -> {
                    authService.logout();
                    System.out.println("Logged out successfully.");
                    return true;
                }
                case 6 -> {
                    authService.logout();
                    System.out.println("Exiting application...");
                    return false;
                }
                default -> System.out.println("Invalid choice! Please select an option from 1 to 6.");
            }
        }
        return false;
    }

    // ================= STUDENT MANAGEMENT =================

    private static void manageStudentsMenu() {
        while (true) {
            int choice = showMenu("===== STUDENT MANAGEMENT =====",
                    "1. Add Student",
                    "2. View All Students",
                    "3. Search Student by ID",
                    "4. Search Student by Name",
                    "5. Update Student",
                    "6. Delete Student",
                    "7. Back to Admin Dashboard");

            switch (choice) {
                case 1 -> addStudentUI();
                case 2 -> printStudentsTable(studentService.getAllStudents());
                case 3 -> searchStudentByIdUI();
                case 4 -> searchStudentByNameUI();
                case 5 -> updateStudentUI();
                case 6 -> deleteStudentUI();
                case 7 -> { return; }
                default -> System.out.println("Invalid choice! Please select an option from 1 to 7.");
            }
        }
    }

    private static void addStudentUI() {
        System.out.println("\n--------- ADD NEW STUDENT ---------");
        Student student = promptStudentDetails(false);
        System.out.println(studentService.addStudent(student)
                ? "Student added successfully! Assigned Student ID: " + student.getStudentId()
                : "Failed to add student.");
    }

    private static void searchStudentByIdUI() {
        Student student = findStudent("\nEnter Student ID to search: ");
        if (student != null) {
            System.out.println("\n--------- STUDENT DETAILS ---------");
            System.out.println(student);
            System.out.println("-----------------------------------");
        }
    }

    private static void searchStudentByNameUI() {
        String keyword = InputValidator.readString(sc, "\nEnter student name (or part of name) to search: ");
        if (!InputValidator.isNotBlank(keyword)) {
            System.out.println("Search keyword cannot be empty.");
            return;
        }
        printStudentsTable(studentService.searchStudentsByName(keyword));
    }

    private static void updateStudentUI() {
        Student existing = findStudent("\nEnter Student ID to update: ");
        if (existing == null) {
            return;
        }

        System.out.println("\nCurrent Details:\n" + existing);
        System.out.println("\n--------- ENTER UPDATED DETAILS ---------");
        Student updated = promptStudentDetails(true);
        updated.setStudentId(existing.getStudentId());

        System.out.println(studentService.updateStudent(updated)
                ? "Student ID " + existing.getStudentId() + " updated successfully!"
                : "Failed to update student.");
    }

    private static void deleteStudentUI() {
        Student existing = findStudent("\nEnter Student ID to delete: ");
        if (existing == null) {
            return;
        }

        System.out.println("Selected Student: " + existing.getName()
                + " (ID: " + existing.getStudentId() + ", Email: " + existing.getEmail() + ")");
        if (confirm("Are you sure you want to delete this student? (yes/no): ")) {
            System.out.println(studentService.deleteStudent(existing.getStudentId())
                    ? "Student deleted successfully!"
                    : "Failed to delete student.");
        } else {
            System.out.println("Delete operation cancelled.");
        }
    }

    private static Student promptStudentDetails(boolean includeFamilyIncome) {
        String name = InputValidator.readString(sc, "Enter Name: ");
        int age = InputValidator.readInt(sc, "Enter Age: ");
        String email = InputValidator.readString(sc, "Enter Email: ");
        double cgpa = InputValidator.readDouble(sc, "Enter CGPA (0 - 10): ");
        double tenthPercentage = InputValidator.readDouble(sc, "Enter 10th Percentage (0 - 100): ");
        double twelfthPercentage = InputValidator.readDouble(sc, "Enter 12th Percentage (0 - 100): ");
        double attendance = InputValidator.readDouble(sc, "Enter Attendance Percentage (0 - 100): ");
        int backlogs = InputValidator.readInt(sc, "Enter Number of Backlogs: ");
        String technicalSkills = InputValidator.readString(sc, "Enter Technical Skills (comma-separated): ");
        Double familyIncome = includeFamilyIncome
                ? InputValidator.readOptionalDouble(sc, "Enter Annual Family Income (optional, press Enter to skip): ")
                : null;

        return new Student(
                name, age, email, cgpa, tenthPercentage, twelfthPercentage,
                attendance, backlogs, technicalSkills, familyIncome
        );
    }

    private static void printStudentsTable(List<Student> students) {
        System.out.println();
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        String line = "-----------------------------------------------------------------------------------------------------------------------";
        System.out.println(line);
        System.out.printf("%-4s | %-18s | %-3s | %-26s | %-5s | %-6s | %-6s | %-6s | %-4s | %-12s | %-20s%n",
                "ID", "Name", "Age", "Email", "CGPA", "10th%", "12th%", "Att%", "Bklg", "Income", "Technical Skills");
        System.out.println(line);

        for (Student s : students) {
            String income = (s.getFamilyIncome() != null) ? String.format("%.2f", s.getFamilyIncome()) : "N/A";
            System.out.printf("%-4d | %-18s | %-3d | %-26s | %-5.2f | %-6.2f | %-6.2f | %-6.2f | %-4d | %-12s | %-20s%n",
                    s.getStudentId(), truncate(s.getName(), 18), s.getAge(), truncate(s.getEmail(), 26),
                    s.getCgpa(), s.getTenthPercentage(), s.getTwelfthPercentage(), s.getAttendance(),
                    s.getBacklogs(), income, truncate(s.getTechnicalSkills(), 20));
        }
        System.out.println(line);
        System.out.println("Total Students: " + students.size());
    }

    // ================= COMPANY & CRITERIA MANAGEMENT =================

    private static void manageCompaniesMenu() {
        while (true) {
            int choice = showMenu("===== COMPANY MANAGEMENT =====",
                    "1. Add Company",
                    "2. View All Companies",
                    "3. Search Company by ID",
                    "4. Update Company",
                    "5. Delete Company",
                    "6. Manage Eligibility Criteria",
                    "7. View Company-wise Criteria",
                    "8. Back to Admin Dashboard");

            switch (choice) {
                case 1 -> addCompanyUI();
                case 2 -> printCompaniesTable(companyService.getAllCompanies());
                case 3 -> searchCompanyByIdUI();
                case 4 -> updateCompanyUI();
                case 5 -> deleteCompanyUI();
                case 6 -> manageCriteriaMenu();
                case 7 -> viewCompanyWiseCriteriaUI();
                case 8 -> { return; }
                default -> System.out.println("Invalid choice! Please select an option from 1 to 8.");
            }
        }
    }

    private static void addCompanyUI() {
        System.out.println("\n--------- ADD NEW COMPANY ---------");
        Company company = promptCompanyDetails(null);
        if (companyService.addCompany(company)) {
            System.out.println("Company added successfully! Assigned Company ID: " + company.getCompanyId());
            System.out.println("Reminder: Add eligibility criteria via option 6 (Manage Eligibility Criteria).");
        } else {
            System.out.println("Failed to add company.");
        }
    }

    private static void searchCompanyByIdUI() {
        Company company = findCompany("\nEnter Company ID to search: ");
        if (company != null) {
            System.out.println("\n--------- COMPANY DETAILS ---------");
            System.out.println(company);
            System.out.println("-----------------------------------");
        }
    }

    private static void updateCompanyUI() {
        Company existing = findCompany("\nEnter Company ID to update: ");
        if (existing == null) {
            return;
        }

        System.out.println("\nCurrent Details:\n" + existing);
        System.out.println("\n--------- ENTER UPDATED DETAILS ---------");
        Company updated = promptCompanyDetails(existing.getCompanyId());

        System.out.println(companyService.updateCompany(updated)
                ? "Company ID " + existing.getCompanyId() + " updated successfully!"
                : "Failed to update company.");
    }

    private static void deleteCompanyUI() {
        Company existing = findCompany("\nEnter Company ID to delete: ");
        if (existing == null) {
            return;
        }

        System.out.println("Selected Company: " + existing.getCompanyName() + " (ID: " + existing.getCompanyId() + ")");
        System.out.println("Warning: Deleting this company will also remove its linked eligibility criteria and placement results (ON DELETE CASCADE).");
        if (confirm("Are you sure you want to delete this company? (yes/no): ")) {
            System.out.println(companyService.deleteCompany(existing.getCompanyId())
                    ? "Company deleted successfully!"
                    : "Failed to delete company.");
        } else {
            System.out.println("Delete operation cancelled.");
        }
    }

    private static Company promptCompanyDetails(Integer companyId) {
        String name = InputValidator.readString(sc, "Enter Company Name: ");
        String role = InputValidator.readString(sc, "Enter Job Role: ");
        String location = InputValidator.readString(sc, "Enter Location: ");
        return (companyId == null) ? new Company(name, role, location) : new Company(companyId, name, role, location);
    }

    private static void printCompaniesTable(List<Company> companies) {
        System.out.println();
        if (companies.isEmpty()) {
            System.out.println("No companies found in the database.");
            return;
        }

        String line = "---------------------------------------------------------------------------";
        System.out.println(line);
        System.out.printf("%-4s | %-20s | %-28s | %-15s%n", "ID", "Company Name", "Job Role", "Location");
        System.out.println(line);
        for (Company c : companies) {
            System.out.printf("%-4d | %-20s | %-28s | %-15s%n",
                    c.getCompanyId(), truncate(c.getCompanyName(), 20),
                    truncate(c.getJobRole(), 28), truncate(c.getLocation(), 15));
        }
        System.out.println(line);
        System.out.println("Total Companies: " + companies.size());
    }

    private static void manageCriteriaMenu() {
        while (true) {
            int choice = showMenu("===== ELIGIBILITY CRITERIA MANAGEMENT =====",
                    "1. Add Criteria",
                    "2. Update Criteria",
                    "3. View Criteria by Company ID",
                    "4. Delete Criteria",
                    "5. Back");

            switch (choice) {
                case 1 -> addCriteriaUI();
                case 2 -> updateCriteriaUI();
                case 3 -> viewCriteriaByCompanyIdUI();
                case 4 -> deleteCriteriaUI();
                case 5 -> { return; }
                default -> System.out.println("Invalid choice! Please select an option from 1 to 5.");
            }
        }
    }

    private static void addCriteriaUI() {
        Company company = findCompany("\nEnter Company ID to add criteria for: ");
        if (company == null) {
            return;
        }
        if (criteriaService.getCriteriaByCompanyId(company.getCompanyId()) != null) {
            System.out.println("Validation Error: Eligibility criteria already exist for " + company.getCompanyName()
                    + " (ID: " + company.getCompanyId() + "). Use Update Criteria instead.");
            return;
        }

        System.out.println("Adding criteria for: " + company.getCompanyName());
        EligibilityCriteria criteria = promptCriteriaDetails(company.getCompanyId());
        System.out.println(criteriaService.addCriteria(criteria)
                ? "Eligibility criteria added successfully! Criteria ID: " + criteria.getCriteriaId()
                : "Failed to add eligibility criteria.");
    }

    private static void updateCriteriaUI() {
        Company company = findCompany("\nEnter Company ID to update criteria for: ");
        if (company == null) {
            return;
        }

        EligibilityCriteria existing = criteriaService.getCriteriaByCompanyId(company.getCompanyId());
        if (existing == null) {
            System.out.println("No eligibility criteria found for " + company.getCompanyName()
                    + " (ID: " + company.getCompanyId() + "). Use Add Criteria first.");
            return;
        }

        System.out.println("\nCurrent Criteria for " + company.getCompanyName() + ":\n" + existing);
        System.out.println("\n--------- ENTER UPDATED CRITERIA ---------");
        EligibilityCriteria updated = promptCriteriaDetails(company.getCompanyId());
        System.out.println(criteriaService.updateCriteria(updated)
                ? "Eligibility criteria updated successfully for " + company.getCompanyName() + "!"
                : "Failed to update eligibility criteria.");
    }

    private static void viewCriteriaByCompanyIdUI() {
        Company company = findCompany("\nEnter Company ID: ");
        if (company == null) {
            return;
        }

        EligibilityCriteria criteria = criteriaService.getCriteriaByCompanyId(company.getCompanyId());
        if (criteria == null) {
            System.out.println("No eligibility criteria defined yet for " + company.getCompanyName() + ".");
            return;
        }

        System.out.println("\n--------- ELIGIBILITY CRITERIA (" + company.getCompanyName() + ") ---------");
        System.out.println(criteria);
        System.out.println("---------------------------------------------------");
    }

    private static void deleteCriteriaUI() {
        Company company = findCompany("\nEnter Company ID whose criteria you want to delete: ");
        if (company == null) {
            return;
        }

        EligibilityCriteria existing = criteriaService.getCriteriaByCompanyId(company.getCompanyId());
        if (existing == null) {
            System.out.println("No eligibility criteria found for " + company.getCompanyName() + ".");
            return;
        }

        System.out.println("Criteria to delete for " + company.getCompanyName()
                + " (Criteria ID: " + existing.getCriteriaId() + ")");
        if (confirm("Are you sure you want to delete these criteria? (yes/no): ")) {
            System.out.println(criteriaService.deleteCriteria(company.getCompanyId())
                    ? "Eligibility criteria deleted successfully!"
                    : "Failed to delete eligibility criteria.");
        } else {
            System.out.println("Delete operation cancelled.");
        }
    }

    private static void viewCompanyWiseCriteriaUI() {
        List<Company> companies = companyService.getAllCompanies();
        Map<Integer, EligibilityCriteria> criteriaMap = criteriaService.getAllCriteriaMap();

        System.out.println();
        if (companies.isEmpty()) {
            System.out.println("No companies found in the database.");
            return;
        }

        String line = "-----------------------------------------------------------------------------------------------------------";
        System.out.println(line);
        System.out.printf("%-4s | %-16s | %-8s | %-7s | %-7s | %-7s | %-8s | %-25s%n",
                "ID", "Company", "Min CGPA", "Min 10%", "Min 12%", "Min Att", "Max Bklg", "Required Skills");
        System.out.println(line);

        for (Company c : companies) {
            EligibilityCriteria ec = criteriaMap.get(c.getCompanyId());
            if (ec == null) {
                System.out.printf("%-4d | %-16s | %-8s | %-7s | %-7s | %-7s | %-8s | %-25s%n",
                        c.getCompanyId(), truncate(c.getCompanyName(), 16),
                        "-", "-", "-", "-", "-", "(Criteria Not Assigned)");
            } else {
                System.out.printf("%-4d | %-16s | %-8.2f | %-7.2f | %-7.2f | %-7.2f | %-8d | %-25s%n",
                        c.getCompanyId(), truncate(c.getCompanyName(), 16), ec.getMinCgpa(), ec.getMin10th(),
                        ec.getMin12th(), ec.getMinAttendance(), ec.getMaxBacklogs(),
                        truncate(ec.getRequiredSkills(), 25));
            }
        }
        System.out.println(line);
    }

    private static EligibilityCriteria promptCriteriaDetails(int companyId) {
        return new EligibilityCriteria(
                companyId,
                InputValidator.readDouble(sc, "Enter Minimum CGPA (0 - 10): "),
                InputValidator.readDouble(sc, "Enter Minimum 10th Percentage (0 - 100): "),
                InputValidator.readDouble(sc, "Enter Minimum 12th Percentage (0 - 100): "),
                InputValidator.readDouble(sc, "Enter Minimum Attendance Percentage (0 - 100): "),
                InputValidator.readInt(sc, "Enter Maximum Allowed Backlogs: "),
                InputValidator.readString(sc, "Enter Required Technical Skills (comma-separated): ")
        );
    }

    // ================= PLACEMENT ELIGIBILITY CHECKING =================

    private static void checkEligibilityMenu() {
        while (true) {
            int choice = showMenu("===== PLACEMENT ELIGIBILITY CHECKER =====",
                    "1. Check Eligibility for a Student",
                    "2. View All Eligibility Results",
                    "3. View Results by Student ID",
                    "4. View Results by Company ID",
                    "5. Back to Admin Dashboard");

            switch (choice) {
                case 1 -> runEligibilityCheckUI();
                case 2 -> displayEligibilityResultsTable(eligibilityService.getAllResults(), "ALL ELIGIBILITY RESULTS");
                case 3 -> viewResultsByStudentUI();
                case 4 -> viewResultsByCompanyUI();
                case 5 -> { return; }
                default -> System.out.println("Invalid choice! Please select an option from 1 to 5.");
            }
        }
    }

    private static void runEligibilityCheckUI() {
        System.out.println("\nAvailable Students:");
        printStudentsTable(studentService.getAllStudents());
        System.out.println("\nAvailable Companies:");
        printCompaniesTable(companyService.getAllCompanies());

        Student student = findStudent("\nEnter Student ID: ");
        if (student == null) {
            return;
        }
        Company company = findCompany("Enter Company ID: ");
        if (company == null) {
            return;
        }

        EligibilityCriteria criteria = eligibilityService.findCriteria(company.getCompanyId());
        if (criteria == null) {
            System.out.println("No eligibility criteria defined for " + company.getCompanyName()
                    + " (ID: " + company.getCompanyId() + "). Please add criteria under Manage Companies first.");
            return;
        }

        EligibilityResult result = eligibilityService.evaluateAndSave(student, company, criteria);
        printEligibilityReport(student, company, result);
    }

    private static void printEligibilityReport(Student student, Company company, EligibilityResult result) {
        System.out.println("\n========================================");
        System.out.println(" STUDENT ELIGIBILITY REPORT");
        System.out.println("========================================");
        System.out.println("Student: " + student.getName() + " (ID: " + student.getStudentId() + ")");
        System.out.println("Company: " + company.getCompanyName() + " (ID: " + company.getCompanyId() + ")\n");
        System.out.println("CGPA Check       : " + (result.isCgpaPassed() ? "PASS" : "FAIL"));
        System.out.println("10th Check       : " + (result.isTenthPassed() ? "PASS" : "FAIL"));
        System.out.println("12th Check       : " + (result.isTwelfthPassed() ? "PASS" : "FAIL"));
        System.out.println("Attendance Check : " + (result.isAttendancePassed() ? "PASS" : "FAIL"));
        System.out.println("Backlog Check    : " + (result.isBacklogsPassed() ? "PASS" : "FAIL"));
        System.out.println("Technical Skills : " + (result.isSkillsPassed() ? "PASS" : "FAIL"));
        System.out.println("\nOverall Result: " + (result.isOverallEligible() ? "ELIGIBLE" : "NOT ELIGIBLE"));

        if (result.isOverallEligible()) {
            System.out.println("Rejection Reasons: None");
        } else {
            System.out.println("Rejection Reasons:");
            for (String reason : result.getRejectionReasons().split("; ")) {
                System.out.println("- " + reason);
            }
        }
        System.out.println("Result saved to MySQL (Result ID: " + result.getResultId() + ").");
    }

    private static void viewResultsByStudentUI() {
        Student student = findStudent("\nEnter Student ID: ");
        if (student != null) {
            displayEligibilityResultsTable(
                    eligibilityService.getResultsByStudentId(student.getStudentId()),
                    "ELIGIBILITY RESULTS FOR " + student.getName().toUpperCase());
        }
    }

    private static void viewResultsByCompanyUI() {
        Company company = findCompany("\nEnter Company ID: ");
        if (company != null) {
            displayEligibilityResultsTable(
                    eligibilityService.getResultsByCompanyId(company.getCompanyId()),
                    "ELIGIBILITY RESULTS FOR " + company.getCompanyName().toUpperCase());
        }
    }

    private static void displayEligibilityResultsTable(List<EligibilityResult> results, String title) {
        System.out.println("\n--------- " + title + " ---------");
        if (results.isEmpty()) {
            System.out.println("No eligibility results found.");
            return;
        }

        String line = "--------------------------------------------------------------------------------------------------------------";
        System.out.println(line);
        System.out.printf("%-4s | %-18s | %-14s | %-12s | %-48s%n",
                "ID", "Student", "Company", "Status", "Rejection Reasons");
        System.out.println(line);

        for (EligibilityResult r : results) {
            String status = r.isOverallEligible() ? "ELIGIBLE" : "NOT ELIGIBLE";
            String reasons = (r.getRejectionReasons() != null && !r.getRejectionReasons().isEmpty())
                    ? r.getRejectionReasons() : "None";
            System.out.printf("%-4d | %-18s | %-14s | %-12s | %-48s%n",
                    r.getResultId(), truncate(r.getStudentName(), 18),
                    truncate(r.getCompanyName(), 14), status, truncate(reasons, 48));
        }
        System.out.println(line);
        System.out.println("Total Records: " + results.size());
    }

    // ================= PLACEMENT REPORTS =================

    private static void reportsMenu() {
        while (true) {
            int choice = showMenu("===== PLACEMENT REPORTS =====",
                    "1. Placement Summary (Totals & Overall Statistics)",
                    "2. Eligible Students for a Company",
                    "3. Non-Eligible Students",
                    "4. Individual Student Eligibility Report",
                    "5. Company-wise Eligibility Statistics",
                    "6. Back to Admin Dashboard");

            switch (choice) {
                case 1 -> showPlacementSummaryUI();
                case 2 -> showEligibleStudentsForCompanyUI();
                case 3 -> displayEligibilityResultsTable(reportService.getNonEligibleResults(), "NON-ELIGIBLE STUDENTS REPORT");
                case 4 -> showIndividualStudentReportUI();
                case 5 -> showCompanyWiseStatsUI();
                case 6 -> { return; }
                default -> System.out.println("Invalid choice! Please select an option from 1 to 6.");
            }
        }
    }

    private static void showPlacementSummaryUI() {
        List<EligibilityResult> allResults = reportService.getAllResults();
        long eligibleCount = allResults.stream().filter(EligibilityResult::isOverallEligible).count();
        long notEligibleCount = allResults.size() - eligibleCount;
        double passRate = allResults.isEmpty() ? 0.0 : (eligibleCount * 100.0) / allResults.size();

        System.out.println("\n--------- PLACEMENT SUMMARY REPORT ---------");
        System.out.println("Total Registered Students : " + reportService.getTotalStudents());
        System.out.println("Total Companies           : " + reportService.getTotalCompanies());
        System.out.println("Total Checks Recorded     : " + allResults.size());
        System.out.println("Total Eligible Results    : " + eligibleCount);
        System.out.println("Total Non-Eligible Results: " + notEligibleCount);
        System.out.printf("Overall Eligibility Rate  : %.2f%%%n", passRate);
        System.out.println("--------------------------------------------");
    }

    private static void showEligibleStudentsForCompanyUI() {
        Company company = findCompany("\nEnter Company ID: ");
        if (company != null) {
            displayEligibilityResultsTable(
                    reportService.getEligibleStudentsForCompany(company.getCompanyId()),
                    "ELIGIBLE STUDENTS FOR " + company.getCompanyName().toUpperCase());
        }
    }

    private static void showIndividualStudentReportUI() {
        Student student = findStudent("\nEnter Student ID: ");
        if (student == null) {
            return;
        }

        System.out.println("\n--------- STUDENT PROFILE ---------");
        System.out.println(student);
        System.out.println("-----------------------------------");
        displayEligibilityResultsTable(
                reportService.getResultsByStudentId(student.getStudentId()),
                "PLACEMENT ELIGIBILITY HISTORY FOR " + student.getName().toUpperCase());
    }

    private static void showCompanyWiseStatsUI() {
        List<Company> companies = reportService.getAllCompanies();
        Map<Integer, int[]> statsMap = reportService.getCompanyWiseStats();

        System.out.println("\n--------- COMPANY-WISE ELIGIBILITY STATISTICS ---------");
        if (companies.isEmpty()) {
            System.out.println("No companies found.");
            return;
        }

        String line = "------------------------------------------------------------------";
        System.out.println(line);
        System.out.printf("%-4s | %-20s | %-10s | %-12s | %-10s%n",
                "ID", "Company Name", "Eligible", "Not Eligible", "Checked");
        System.out.println(line);

        for (Company c : companies) {
            int[] counts = statsMap.getOrDefault(c.getCompanyId(), new int[]{0, 0});
            System.out.printf("%-4d | %-20s | %-10d | %-12d | %-10d%n",
                    c.getCompanyId(), truncate(c.getCompanyName(), 20),
                    counts[0], counts[1], counts[0] + counts[1]);
        }
        System.out.println(line);
    }

    // ================= COMMON UI HELPERS =================

    private static int showMenu(String title, String... options) {
        System.out.println("\n" + title);
        return printOptionsAndReadChoice(options);
    }

    private static int printOptionsAndReadChoice(String... options) {
        for (String option : options) {
            System.out.println(option);
        }
        return InputValidator.readInt(sc, "Enter your choice: ");
    }

    private static boolean confirm(String prompt) {
        System.out.print(prompt);
        String ans = sc.nextLine().trim();
        return ans.equalsIgnoreCase("yes") || ans.equalsIgnoreCase("y");
    }

    private static Student findStudent(String prompt) {
        int id = InputValidator.readInt(sc, prompt);
        Student student = studentService.getStudentById(id);
        if (student == null) {
            System.out.println("No student found with ID: " + id);
        }
        return student;
    }

    private static Company findCompany(String prompt) {
        int id = InputValidator.readInt(sc, prompt);
        Company company = companyService.getCompanyById(id);
        if (company == null) {
            System.out.println("No company found with ID: " + id);
        }
        return company;
    }

    private static String truncate(String value, int maxLen) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLen ? value : value.substring(0, maxLen - 3) + "...";
    }
}
