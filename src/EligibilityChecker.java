public class EligibilityChecker {

    public static boolean checkCgpa(Student student, Company company) {
        return student.getCgpa() >= company.getMinCgpa();
    }

    public static boolean check10th(Student student, Company company) {
        return student.getMarks10th() >= company.getMin10th();
    }

    public static boolean check12th(Student student, Company company) {
        return student.getMarks12th() >= company.getMin12th();
    }

    public static boolean checkAttendance(Student student, Company company) {
        return student.getAttendance() >= company.getMinAttendance();
    }

    public static boolean checkBacklogs(Student student, Company company) {
        return student.getBacklogs() <= company.getMaxBacklogs();
    }

    public static boolean checkSkill(Student student, Company company) {
        return student.getSkill().toLowerCase()
                .contains(company.getRequiredSkill().toLowerCase());
    }

    public static boolean isEligible(Student student, Company company) {

        boolean cgpaPassed = checkCgpa(student, company);
        boolean tenthPassed = check10th(student, company);
        boolean twelfthPassed = check12th(student, company);
        boolean attendancePassed = checkAttendance(student, company);
        boolean backlogsPassed = checkBacklogs(student, company);
        boolean skillPassed = checkSkill(student, company);

        return cgpaPassed
                && tenthPassed
                && twelfthPassed
                && attendancePassed
                && backlogsPassed
                && skillPassed;
    }

    public static void showRejectionReasons(Student student, Company company) {

    System.out.println();
    System.out.println("--------- REJECTION REASONS ---------");

    boolean hasReason = false;

    if (!checkCgpa(student, company)) {
        System.out.println("- CGPA is below the required "
                + company.getMinCgpa());
        hasReason = true;
    }

    if (!check10th(student, company)) {
        System.out.println("- 10th percentage is below the required "
                + company.getMin10th() + "%");
        hasReason = true;
    }

    if (!check12th(student, company)) {
        System.out.println("- 12th percentage is below the required "
                + company.getMin12th() + "%");
        hasReason = true;
    }

    if (!checkAttendance(student, company)) {
        System.out.println("- Attendance is below the required "
                + company.getMinAttendance() + "%");
        hasReason = true;
    }

    if (!checkBacklogs(student, company)) {
        System.out.println("- Number of backlogs is greater than the allowed "
                + company.getMaxBacklogs());
        hasReason = true;
    }

    if (!checkSkill(student, company)) {
        System.out.println("- Required skill is: "
                + company.getRequiredSkill());
        hasReason = true;
    }

    if (!hasReason) {
        System.out.println("No rejection reasons.");
    }
}
}