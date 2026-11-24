public class Student {

    private String name;
    private double cgpa;
    private int backlogs;
    private double marks10th;
    private double marks12th;
    private double attendance;
    private String skill;

    // Constructor
    Student(String name, double cgpa, int backlogs,
            double marks10th, double marks12th,
            double attendance, String skill) {

        this.name = name;
        this.cgpa = cgpa;
        this.backlogs = backlogs;
        this.marks10th = marks10th;
        this.marks12th = marks12th;
        this.attendance = attendance;
        this.skill = skill;
    }

    // Getters

    public String getName() {
        return name;
    }

    public double getCgpa() {
        return cgpa;
    }

    public int getBacklogs() {
        return backlogs;
    }

    public double getMarks10th() {
        return marks10th;
    }

    public double getMarks12th() {
        return marks12th;
    }

    public double getAttendance() {
        return attendance;
    }

    public String getSkill() {
        return skill;
    }

    // Setters

    public void setName(String name) {
        this.name = name;
    }

    public void setCgpa(double cgpa) {
        this.cgpa = cgpa;
    }

    public void setBacklogs(int backlogs) {
        this.backlogs = backlogs;
    }

    public void setMarks10th(double marks10th) {
        this.marks10th = marks10th;
    }

    public void setMarks12th(double marks12th) {
        this.marks12th = marks12th;
    }

    public void setAttendance(double attendance) {
        this.attendance = attendance;
    }

    public void setSkill(String skill) {
        this.skill = skill;
    }
}