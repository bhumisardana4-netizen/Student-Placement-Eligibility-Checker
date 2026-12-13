package model;

/**
 * Model class representing a Student record in the students table.
 */
public class Student implements Comparable<Student> {

    private int studentId;
    private String name;
    private int age;
    private String email;
    private double cgpa;
    private double tenthPercentage;
    private double twelfthPercentage;
    private double attendance;
    private int backlogs;
    private String technicalSkills;
    private Double familyIncome;

    public Student() {
    }

    public Student(String name, int age, String email, double cgpa,
                   double tenthPercentage, double twelfthPercentage,
                   double attendance, int backlogs, String technicalSkills,
                   Double familyIncome) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.cgpa = cgpa;
        this.tenthPercentage = tenthPercentage;
        this.twelfthPercentage = twelfthPercentage;
        this.attendance = attendance;
        this.backlogs = backlogs;
        this.technicalSkills = technicalSkills;
        this.familyIncome = familyIncome;
    }

    public Student(int studentId, String name, int age, String email, double cgpa,
                   double tenthPercentage, double twelfthPercentage,
                   double attendance, int backlogs, String technicalSkills,
                   Double familyIncome) {
        this(name, age, email, cgpa, tenthPercentage, twelfthPercentage,
                attendance, backlogs, technicalSkills, familyIncome);
        this.studentId = studentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getCgpa() {
        return cgpa;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    public double getTenthPercentage() {
        return tenthPercentage;
    }

    public void setTenthPercentage(double tenthPercentage) {
        this.tenthPercentage = tenthPercentage;
    }

    public double getTwelfthPercentage() {
        return twelfthPercentage;
    }

    public void setTwelfthPercentage(double twelfthPercentage) {
        this.twelfthPercentage = twelfthPercentage;
    }

    public double getAttendance() {
        return attendance;
    }

    public void setAttendance(double attendance) {
        this.attendance = attendance;
    }

    public int getBacklogs() {
        return backlogs;
    }

    public void setBacklogs(int backlogs) {
        this.backlogs = backlogs;
    }

    public String getTechnicalSkills() {
        return technicalSkills;
    }

    public void setTechnicalSkills(String technicalSkills) {
        this.technicalSkills = technicalSkills;
    }

    public Double getFamilyIncome() {
        return familyIncome;
    }

    public void setFamilyIncome(Double familyIncome) {
        this.familyIncome = familyIncome;
    }

    @Override
    public int compareTo(Student other) {
        return Integer.compare(this.studentId, other.studentId);
    }

    @Override
    public String toString() {
        String incomeText = (familyIncome != null)
                ? String.format("%.2f", familyIncome)
                : "Not Provided";

        return "Student ID       : " + studentId + "\n"
                + "Name             : " + name + "\n"
                + "Age              : " + age + "\n"
                + "Email            : " + email + "\n"
                + "CGPA             : " + String.format("%.2f", cgpa) + "\n"
                + "10th Percentage  : " + String.format("%.2f", tenthPercentage) + "%\n"
                + "12th Percentage  : " + String.format("%.2f", twelfthPercentage) + "%\n"
                + "Attendance       : " + String.format("%.2f", attendance) + "%\n"
                + "Backlogs         : " + backlogs + "\n"
                + "Technical Skills : " + technicalSkills + "\n"
                + "Family Income    : " + incomeText;
    }
}
