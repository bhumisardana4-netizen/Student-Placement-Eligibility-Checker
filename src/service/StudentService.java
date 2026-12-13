package service;

import dao.StudentDAO;
import model.Student;
import util.InputValidator;

import java.util.List;

/**
 * Handles student business rules and input validation before calling StudentDAO.
 */
public class StudentService {

    private final StudentDAO studentDAO;

    public StudentService() {
        this.studentDAO = new StudentDAO();
    }

    /**
     * Validates student data and adds the student if all checks pass.
     */
    public boolean addStudent(Student student) {
        String error = validateStudent(student, false);
        if (error != null) {
            System.out.println("Validation Error: " + error);
            return false;
        }
        return studentDAO.addStudent(student);
    }

    public List<Student> getAllStudents() {
        return studentDAO.getAllStudents();
    }

    public Student getStudentById(int studentId) {
        if (studentId <= 0) {
            return null;
        }
        return studentDAO.getStudentById(studentId);
    }

    public List<Student> searchStudentsByName(String nameKeyword) {
        if (!InputValidator.isNotBlank(nameKeyword)) {
            return new java.util.ArrayList<>();
        }
        return studentDAO.searchStudentsByName(nameKeyword.trim());
    }

    /**
     * Validates updated student details and updates the record if it exists.
     */
    public boolean updateStudent(Student student) {
        if (student == null || student.getStudentId() <= 0) {
            System.out.println("Validation Error: Invalid student ID.");
            return false;
        }
        if (studentDAO.getStudentById(student.getStudentId()) == null) {
            System.out.println("Student with ID " + student.getStudentId() + " does not exist.");
            return false;
        }

        String error = validateStudent(student, true);
        if (error != null) {
            System.out.println("Validation Error: " + error);
            return false;
        }
        return studentDAO.updateStudent(student);
    }

    public boolean deleteStudent(int studentId) {
        if (studentId <= 0) {
            return false;
        }
        return studentDAO.deleteStudent(studentId);
    }

    /**
     * Validates all Student fields and checks email uniqueness against MySQL.
     * Returns null if valid, or a clear error message otherwise.
     */
    public String validateStudent(Student student, boolean isUpdate) {
        if (student == null) {
            return "Student data cannot be empty.";
        }
        if (!InputValidator.isNotBlank(student.getName())) {
            return "Student name cannot be empty.";
        }
        if (!InputValidator.isValidAge(student.getAge())) {
            return "Age must be between 1 and 100.";
        }
        if (!InputValidator.isValidEmail(student.getEmail())) {
            return "Please enter a valid email address (example: name@college.edu).";
        }
        if (!InputValidator.isValidCgpa(student.getCgpa())) {
            return "CGPA must be between 0.0 and 10.0.";
        }
        if (!InputValidator.isValidPercentage(student.getTenthPercentage())) {
            return "10th percentage must be between 0.0 and 100.0.";
        }
        if (!InputValidator.isValidPercentage(student.getTwelfthPercentage())) {
            return "12th percentage must be between 0.0 and 100.0.";
        }
        if (!InputValidator.isValidPercentage(student.getAttendance())) {
            return "Attendance percentage must be between 0.0 and 100.0.";
        }
        if (!InputValidator.isValidBacklogs(student.getBacklogs())) {
            return "Number of backlogs cannot be negative.";
        }
        if (!InputValidator.isNotBlank(student.getTechnicalSkills())) {
            return "Technical skills cannot be empty.";
        }
        if (!InputValidator.isValidFamilyIncome(student.getFamilyIncome())) {
            return "Family income cannot be negative.";
        }

        Integer excludeId = isUpdate ? student.getStudentId() : null;
        if (studentDAO.emailExists(student.getEmail().trim(), excludeId)) {
            return "A student with email '" + student.getEmail().trim() + "' already exists.";
        }

        return null;
    }
}
