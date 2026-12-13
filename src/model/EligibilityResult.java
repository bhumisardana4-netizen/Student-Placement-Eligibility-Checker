package model;

import java.sql.Timestamp;

/**
 * Model class representing a stored placement eligibility check result
 * from the eligibility_results table.
 */
public class EligibilityResult {

    private int resultId;
    private int studentId;
    private int companyId;
    private boolean cgpaPassed;
    private boolean tenthPassed;
    private boolean twelfthPassed;
    private boolean attendancePassed;
    private boolean backlogsPassed;
    private boolean skillsPassed;
    private boolean overallEligible;
    private String rejectionReasons;
    private Timestamp checkedAt;

    // Display-only fields populated via SQL JOIN queries
    private String studentName;
    private String companyName;

    public EligibilityResult() {
    }

    public EligibilityResult(int studentId, int companyId,
                             boolean cgpaPassed, boolean tenthPassed, boolean twelfthPassed,
                             boolean attendancePassed, boolean backlogsPassed, boolean skillsPassed,
                             boolean overallEligible, String rejectionReasons) {
        this.studentId = studentId;
        this.companyId = companyId;
        this.cgpaPassed = cgpaPassed;
        this.tenthPassed = tenthPassed;
        this.twelfthPassed = twelfthPassed;
        this.attendancePassed = attendancePassed;
        this.backlogsPassed = backlogsPassed;
        this.skillsPassed = skillsPassed;
        this.overallEligible = overallEligible;
        this.rejectionReasons = rejectionReasons;
    }

    public int getResultId() {
        return resultId;
    }

    public void setResultId(int resultId) {
        this.resultId = resultId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public boolean isCgpaPassed() {
        return cgpaPassed;
    }

    public void setCgpaPassed(boolean cgpaPassed) {
        this.cgpaPassed = cgpaPassed;
    }

    public boolean isTenthPassed() {
        return tenthPassed;
    }

    public void setTenthPassed(boolean tenthPassed) {
        this.tenthPassed = tenthPassed;
    }

    public boolean isTwelfthPassed() {
        return twelfthPassed;
    }

    public void setTwelfthPassed(boolean twelfthPassed) {
        this.twelfthPassed = twelfthPassed;
    }

    public boolean isAttendancePassed() {
        return attendancePassed;
    }

    public void setAttendancePassed(boolean attendancePassed) {
        this.attendancePassed = attendancePassed;
    }

    public boolean isBacklogsPassed() {
        return backlogsPassed;
    }

    public void setBacklogsPassed(boolean backlogsPassed) {
        this.backlogsPassed = backlogsPassed;
    }

    public boolean isSkillsPassed() {
        return skillsPassed;
    }

    public void setSkillsPassed(boolean skillsPassed) {
        this.skillsPassed = skillsPassed;
    }

    public boolean isOverallEligible() {
        return overallEligible;
    }

    public void setOverallEligible(boolean overallEligible) {
        this.overallEligible = overallEligible;
    }

    public String getRejectionReasons() {
        return rejectionReasons;
    }

    public void setRejectionReasons(String rejectionReasons) {
        this.rejectionReasons = rejectionReasons;
    }

    public Timestamp getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(Timestamp checkedAt) {
        this.checkedAt = checkedAt;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    @Override
    public String toString() {
        return "Result ID        : " + resultId + "\n"
                + "Student          : " + (studentName != null ? studentName : ("ID " + studentId)) + "\n"
                + "Company          : " + (companyName != null ? companyName : ("ID " + companyId)) + "\n"
                + "CGPA Check       : " + (cgpaPassed ? "PASS" : "FAIL") + "\n"
                + "10th Check       : " + (tenthPassed ? "PASS" : "FAIL") + "\n"
                + "12th Check       : " + (twelfthPassed ? "PASS" : "FAIL") + "\n"
                + "Attendance Check : " + (attendancePassed ? "PASS" : "FAIL") + "\n"
                + "Backlog Check    : " + (backlogsPassed ? "PASS" : "FAIL") + "\n"
                + "Technical Skills : " + (skillsPassed ? "PASS" : "FAIL") + "\n"
                + "Overall Result   : " + (overallEligible ? "ELIGIBLE" : "NOT ELIGIBLE") + "\n"
                + "Rejection Reasons: " + (rejectionReasons != null && !rejectionReasons.isEmpty() ? rejectionReasons : "None") + "\n"
                + "Checked At       : " + checkedAt;
    }
}
