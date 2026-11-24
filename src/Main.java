import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Student> students = new ArrayList<>();
    static ArrayList<Company> companies = new ArrayList<>();

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" STUDENT PLACEMENT ELIGIBILITY CHECKER");
        System.out.println("========================================");

         FileManager.loadStudents(students);
    FileManager.loadCompanies(companies);

        int choice;

        do {

            System.out.println();
            System.out.println("--------- ADMIN DASHBOARD ---------");
            System.out.println("1. Add Student");
            System.out.println("2. View Students");
            System.out.println("3. Update Student");
            System.out.println("4. Delete Student");
            System.out.println("5. Add Company");
            System.out.println("6. View Companies");
            System.out.println("7. Check Eligibility");
            System.out.println("8. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    addStudent();
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    updateStudent();
                    break;

                case 4:
                    deleteStudent();
                    break;

                case 5:
                    addCompany();
                    break;

                case 6:
                    viewCompanies();
                    break;

                case 7:
                    checkEligibility();
                    break;

                case 8:
                    System.out.println();
                    System.out.println("Thank you for using the system!");
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 8);

        sc.close();
    }


    // ================= ADD STUDENT =================

    static void addStudent() {

    try {

        System.out.print("Enter student name: ");
        String name = sc.nextLine();

        System.out.print("Enter CGPA: ");
        double cgpa = sc.nextDouble();

        System.out.print("Enter number of backlogs: ");
        int backlogs = sc.nextInt();

        System.out.print("Enter 10th percentage: ");
        double marks10th = sc.nextDouble();

        System.out.print("Enter 12th percentage: ");
        double marks12th = sc.nextDouble();

        System.out.print("Enter attendance percentage: ");
        double attendance = sc.nextDouble();

        sc.nextLine();

        System.out.print("Enter technical skill: ");
        String skill = sc.nextLine();

        Student student = new Student(
                name,
                cgpa,
                backlogs,
                marks10th,
                marks12th,
                attendance,
                skill
        );

        students.add(student);

        FileManager.saveStudents(students);

        System.out.println();
        System.out.println("Student added successfully!");
        System.out.println(
                "Total Students: " + students.size()
        );

    }
    catch (Exception e) {

        System.out.println();
        System.out.println("Invalid input!");
        System.out.println(
                "Please enter valid data."
        );

        sc.nextLine();
    }
}


    // ================= VIEW STUDENTS =================

    static void viewStudents() {

        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println();
        System.out.println("--------- STUDENT LIST ---------");

        for (Student student : students) {

            System.out.println("Name: " + student.getName());
            System.out.println("CGPA: " + student.getCgpa());
            System.out.println("Backlogs: " + student.getBacklogs());
            System.out.println("10th Percentage: " + student.getMarks10th());
            System.out.println("12th Percentage: " + student.getMarks12th());
            System.out.println("Attendance: " + student.getAttendance());
            System.out.println("Skill: " + student.getSkill());

            System.out.println("-------------------------------");
        }
    }


    // ================= UPDATE STUDENT =================

    static void updateStudent() {

        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println();
        System.out.println("--------- SELECT STUDENT TO UPDATE ---------");

        for (int i = 0; i < students.size(); i++) {

            System.out.println(
                    (i + 1) + ". " + students.get(i).getName()
            );
        }

        System.out.print("Enter student number: ");
        int choice = sc.nextInt();
        sc.nextLine();

        if (choice < 1 || choice > students.size()) {

            System.out.println("Invalid student choice!");
            return;
        }

        Student student = students.get(choice - 1);

        System.out.println();
        System.out.println("--------- ENTER NEW DETAILS ---------");

        System.out.print("Enter name: ");
        String name = sc.nextLine();

        System.out.print("Enter CGPA: ");
        double cgpa = sc.nextDouble();

        System.out.print("Enter number of backlogs: ");
        int backlogs = sc.nextInt();

        System.out.print("Enter 10th percentage: ");
        double marks10th = sc.nextDouble();

        System.out.print("Enter 12th percentage: ");
        double marks12th = sc.nextDouble();

        System.out.print("Enter attendance percentage: ");
        double attendance = sc.nextDouble();

        sc.nextLine();

        System.out.print("Enter technical skill: ");
        String skill = sc.nextLine();

        student.setName(name);
        student.setCgpa(cgpa);
        student.setBacklogs(backlogs);
        student.setMarks10th(marks10th);
        student.setMarks12th(marks12th);
        student.setAttendance(attendance);
        student.setSkill(skill);

        System.out.println();

        FileManager.saveStudents(students);
        System.out.println("Student updated successfully!");
    }


    // ================= DELETE STUDENT =================

    static void deleteStudent() {

        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        System.out.println();
        System.out.println("--------- SELECT STUDENT TO DELETE ---------");

        for (int i = 0; i < students.size(); i++) {

            System.out.println(
                    (i + 1) + ". " + students.get(i).getName()
            );
        }

        System.out.print("Enter student number: ");
        int choice = sc.nextInt();
        sc.nextLine();

        if (choice < 1 || choice > students.size()) {

            System.out.println("Invalid student choice!");
            return;
        }

        Student student = students.get(choice - 1);

        System.out.println();
        System.out.println(
                "Are you sure you want to delete "
                        + student.getName() + "? (yes/no)"
        );

        String confirmation = sc.nextLine();

        if (confirmation.equalsIgnoreCase("yes")) {

            students.remove(choice - 1);

            System.out.println();
            FileManager.saveStudents(students);
            System.out.println("Student deleted successfully!");
            System.out.println(
                    "Total Students: " + students.size()
            );

        } else {

            System.out.println();
            System.out.println("Delete operation cancelled.");
        }
    }


    // ================= ADD COMPANY =================

    static void addCompany() {

        System.out.print("Enter company name: ");
        String companyName = sc.nextLine();

        System.out.print("Enter minimum CGPA: ");
        double minCgpa = sc.nextDouble();

        System.out.print("Enter minimum 10th percentage: ");
        double min10th = sc.nextDouble();

        System.out.print("Enter minimum 12th percentage: ");
        double min12th = sc.nextDouble();

        System.out.print("Enter minimum attendance: ");
        double minAttendance = sc.nextDouble();

        System.out.print("Enter maximum backlogs allowed: ");
        int maxBacklogs = sc.nextInt();

        sc.nextLine();

        System.out.print("Enter required technical skill: ");
        String requiredSkill = sc.nextLine();

        Company company = new Company(
                companyName,
                minCgpa,
                min10th,
                min12th,
                minAttendance,
                maxBacklogs,
                requiredSkill
        );

        companies.add(company);

        System.out.println();
        FileManager.saveCompanies(companies);
        System.out.println("Company added successfully!");
        System.out.println("Total Companies: " + companies.size());
    }


    // ================= VIEW COMPANIES =================

    static void viewCompanies() {

        if (companies.isEmpty()) {
            System.out.println("No companies found.");
            return;
        }

        System.out.println();
        System.out.println("--------- COMPANY LIST ---------");

        for (Company company : companies) {

            System.out.println("Company: " + company.getCompanyName());
            System.out.println("Minimum CGPA: " + company.getMinCgpa());
            System.out.println("Minimum 10th: " + company.getMin10th());
            System.out.println("Minimum 12th: " + company.getMin12th());
            System.out.println(
                    "Minimum Attendance: "
                            + company.getMinAttendance()
            );
            System.out.println(
                    "Maximum Backlogs: "
                            + company.getMaxBacklogs()
            );
            System.out.println(
                    "Required Skill: "
                            + company.getRequiredSkill()
            );

            System.out.println("-------------------------------");
        }
    }


    // ================= CHECK ELIGIBILITY =================

    static void checkEligibility() {

        if (students.isEmpty()) {

            System.out.println("No students available.");
            return;
        }

        if (companies.isEmpty()) {

            System.out.println("No companies available.");
            return;
        }

        System.out.println();
        System.out.println("--------- SELECT STUDENT ---------");

        for (int i = 0; i < students.size(); i++) {

            System.out.println(
                    (i + 1) + ". " + students.get(i).getName()
            );
        }

        System.out.print("Enter student number: ");
        int studentChoice = sc.nextInt();

        if (studentChoice < 1
                || studentChoice > students.size()) {

            System.out.println("Invalid student choice!");
            return;
        }

        Student student = students.get(studentChoice - 1);

        System.out.println();
        System.out.println("--------- SELECT COMPANY ---------");

        for (int i = 0; i < companies.size(); i++) {

            System.out.println(
                    (i + 1)
                            + ". "
                            + companies.get(i).getCompanyName()
            );
        }

        System.out.print("Enter company number: ");
        int companyChoice = sc.nextInt();

        if (companyChoice < 1
                || companyChoice > companies.size()) {

            System.out.println("Invalid company choice!");
            return;
        }

        Company company = companies.get(companyChoice - 1);


        // -------- INDIVIDUAL CHECKS --------

        boolean cgpaPassed =
                EligibilityChecker.checkCgpa(
                        student, company
                );

        boolean tenthPassed =
                EligibilityChecker.check10th(
                        student, company
                );

        boolean twelfthPassed =
                EligibilityChecker.check12th(
                        student, company
                );

        boolean attendancePassed =
                EligibilityChecker.checkAttendance(
                        student, company
                );

        boolean backlogsPassed =
                EligibilityChecker.checkBacklogs(
                        student, company
                );

        boolean skillPassed =
                EligibilityChecker.checkSkill(
                        student, company
                );


        // -------- DISPLAY RESULT --------

        System.out.println();
        System.out.println("--------- ELIGIBILITY RESULT ---------");

        System.out.println(
                "Student: " + student.getName()
        );

        System.out.println(
                "Company: " + company.getCompanyName()
        );

        System.out.println(
                "CGPA Check: "
                        + (cgpaPassed ? "PASS" : "FAIL")
        );

        System.out.println(
                "10th Check: "
                        + (tenthPassed ? "PASS" : "FAIL")
        );

        System.out.println(
                "12th Check: "
                        + (twelfthPassed ? "PASS" : "FAIL")
        );

        System.out.println(
                "Attendance Check: "
                        + (attendancePassed ? "PASS" : "FAIL")
        );

        System.out.println(
                "Backlog Check: "
                        + (backlogsPassed ? "PASS" : "FAIL")
        );

        System.out.println(
                "Skill Check: "
                        + (skillPassed ? "PASS" : "FAIL")
        );


        // -------- OVERALL RESULT --------

        if (EligibilityChecker.isEligible(
                student, company)) {

            System.out.println(
                    "Overall Result: ELIGIBLE"
            );

        } else {

            System.out.println(
                    "Overall Result: NOT ELIGIBLE"
            );

            EligibilityChecker.showRejectionReasons(
                    student, company
            );
        }
    }
}