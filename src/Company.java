public class Company {

    private String companyName;
    private double minCgpa;
    private double min10th;
    private double min12th;
    private double minAttendance;
    private int maxBacklogs;
    private String requiredSkill;

    Company(String companyName, double minCgpa, double min10th,
            double min12th, double minAttendance, int maxBacklogs,
            String requiredSkill) {

        this.companyName = companyName;
        this.minCgpa = minCgpa;
        this.min10th = min10th;
        this.min12th = min12th;
        this.minAttendance = minAttendance;
        this.maxBacklogs = maxBacklogs;
        this.requiredSkill = requiredSkill;
    }

    public String getCompanyName() {
        return companyName;
    }

    public double getMinCgpa() {
        return minCgpa;
    }

    public double getMin10th() {
        return min10th;
    }

    public double getMin12th() {
        return min12th;
    }

    public double getMinAttendance() {
        return minAttendance;
    }

    public int getMaxBacklogs() {
        return maxBacklogs;
    }

    public String getRequiredSkill() {
        return requiredSkill;
    }

    
}