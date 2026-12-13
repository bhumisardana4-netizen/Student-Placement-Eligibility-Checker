package model;

/**
 * Model class representing placement eligibility criteria for a company.
 */
public class EligibilityCriteria {

    private int criteriaId;
    private int companyId;
    private double minCgpa;
    private double min10th;
    private double min12th;
    private double minAttendance;
    private int maxBacklogs;
    private String requiredSkills;

    public EligibilityCriteria() {
    }

    public EligibilityCriteria(int companyId, double minCgpa, double min10th,
                               double min12th, double minAttendance,
                               int maxBacklogs, String requiredSkills) {
        this.companyId = companyId;
        this.minCgpa = minCgpa;
        this.min10th = min10th;
        this.min12th = min12th;
        this.minAttendance = minAttendance;
        this.maxBacklogs = maxBacklogs;
        this.requiredSkills = requiredSkills;
    }

    public EligibilityCriteria(int criteriaId, int companyId, double minCgpa, double min10th,
                               double min12th, double minAttendance,
                               int maxBacklogs, String requiredSkills) {
        this(companyId, minCgpa, min10th, min12th, minAttendance, maxBacklogs, requiredSkills);
        this.criteriaId = criteriaId;
    }

    public int getCriteriaId() {
        return criteriaId;
    }

    public void setCriteriaId(int criteriaId) {
        this.criteriaId = criteriaId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public double getMinCgpa() {
        return minCgpa;
    }

    public void setMinCgpa(double minCgpa) {
        this.minCgpa = minCgpa;
    }

    public double getMin10th() {
        return min10th;
    }

    public void setMin10th(double min10th) {
        this.min10th = min10th;
    }

    public double getMin12th() {
        return min12th;
    }

    public void setMin12th(double min12th) {
        this.min12th = min12th;
    }

    public double getMinAttendance() {
        return minAttendance;
    }

    public void setMinAttendance(double minAttendance) {
        this.minAttendance = minAttendance;
    }

    public int getMaxBacklogs() {
        return maxBacklogs;
    }

    public void setMaxBacklogs(int maxBacklogs) {
        this.maxBacklogs = maxBacklogs;
    }

    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }

    @Override
    public String toString() {
        return "Criteria ID      : " + criteriaId + "\n"
                + "Company ID       : " + companyId + "\n"
                + "Minimum CGPA     : " + String.format("%.2f", minCgpa) + "\n"
                + "Minimum 10th %   : " + String.format("%.2f", min10th) + "%\n"
                + "Minimum 12th %   : " + String.format("%.2f", min12th) + "%\n"
                + "Min Attendance % : " + String.format("%.2f", minAttendance) + "%\n"
                + "Maximum Backlogs : " + maxBacklogs + "\n"
                + "Required Skills  : " + requiredSkills;
    }
}
