package service;

import dao.CompanyDAO;
import dao.EligibilityCriteriaDAO;
import dao.EligibilityDAO;
import dao.StudentDAO;
import model.Company;
import model.EligibilityCriteria;
import model.EligibilityResult;
import model.Student;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Evaluates student placement eligibility against company criteria and saves results in MySQL.
 */
public class EligibilityService {

    private final StudentDAO studentDAO = new StudentDAO();
    private final CompanyDAO companyDAO = new CompanyDAO();
    private final EligibilityCriteriaDAO criteriaDAO = new EligibilityCriteriaDAO();
    private final EligibilityDAO eligibilityDAO = new EligibilityDAO();

    public boolean checkCgpa(Student student, EligibilityCriteria criteria) {
        return student.getCgpa() >= criteria.getMinCgpa();
    }

    public boolean check10th(Student student, EligibilityCriteria criteria) {
        return student.getTenthPercentage() >= criteria.getMin10th();
    }

    public boolean check12th(Student student, EligibilityCriteria criteria) {
        return student.getTwelfthPercentage() >= criteria.getMin12th();
    }

    public boolean checkAttendance(Student student, EligibilityCriteria criteria) {
        return student.getAttendance() >= criteria.getMinAttendance();
    }

    public boolean checkBacklogs(Student student, EligibilityCriteria criteria) {
        return student.getBacklogs() <= criteria.getMaxBacklogs();
    }

    /**
     * Exact case-insensitive skill matching so "Java" does not match "JavaScript".
     */
    public boolean checkSkills(Student student, EligibilityCriteria criteria) {
        return getMissingSkills(student, criteria).isEmpty();
    }

    public List<String> getMissingSkills(Student student, EligibilityCriteria criteria) {
        Set<String> studentSkills = new HashSet<>();
        for (String skill : parseSkills(student.getTechnicalSkills())) {
            studentSkills.add(skill.toLowerCase());
        }

        List<String> missing = new ArrayList<>();
        for (String required : parseSkills(criteria.getRequiredSkills())) {
            if (!studentSkills.contains(required.toLowerCase())) {
                missing.add(required);
            }
        }
        return missing;
    }

    /**
     * Evaluates all 6 conditions independently, collects rejection reasons, and saves to MySQL.
     */
    public EligibilityResult evaluateAndSave(Student student, Company company, EligibilityCriteria criteria) {
        boolean cgpaPassed = checkCgpa(student, criteria);
        boolean tenthPassed = check10th(student, criteria);
        boolean twelfthPassed = check12th(student, criteria);
        boolean attendancePassed = checkAttendance(student, criteria);
        boolean backlogsPassed = checkBacklogs(student, criteria);
        List<String> missingSkills = getMissingSkills(student, criteria);
        boolean skillsPassed = missingSkills.isEmpty();

        boolean overallEligible = cgpaPassed && tenthPassed && twelfthPassed
                && attendancePassed && backlogsPassed && skillsPassed;

        List<String> reasons = new ArrayList<>();
        if (!cgpaPassed) {
            reasons.add(String.format("CGPA (%.2f) is below required %.2f", student.getCgpa(), criteria.getMinCgpa()));
        }
        if (!tenthPassed) {
            reasons.add(String.format("10th percentage (%.2f%%) is below required %.2f%%",
                    student.getTenthPercentage(), criteria.getMin10th()));
        }
        if (!twelfthPassed) {
            reasons.add(String.format("12th percentage (%.2f%%) is below required %.2f%%",
                    student.getTwelfthPercentage(), criteria.getMin12th()));
        }
        if (!attendancePassed) {
            reasons.add(String.format("Attendance (%.2f%%) is below required %.2f%%",
                    student.getAttendance(), criteria.getMinAttendance()));
        }
        if (!backlogsPassed) {
            reasons.add("Backlogs (" + student.getBacklogs() + ") exceed maximum allowed " + criteria.getMaxBacklogs());
        }
        if (!skillsPassed) {
            reasons.add("Missing required technical skill(s): " + String.join(", ", missingSkills));
        }

        String rejectionText = overallEligible ? null : String.join("; ", reasons);
        EligibilityResult result = new EligibilityResult(
                student.getStudentId(), company.getCompanyId(),
                cgpaPassed, tenthPassed, twelfthPassed,
                attendancePassed, backlogsPassed, skillsPassed,
                overallEligible, rejectionText
        );
        result.setStudentName(student.getName());
        result.setCompanyName(company.getCompanyName());

        if (eligibilityDAO.saveEligibilityResult(result)) {
            EligibilityResult saved = eligibilityDAO.getResultByStudentAndCompany(
                    student.getStudentId(), company.getCompanyId());
            if (saved != null) {
                return saved;
            }
        }
        return result;
    }

    public Student findStudent(int studentId) {
        return studentId > 0 ? studentDAO.getStudentById(studentId) : null;
    }

    public Company findCompany(int companyId) {
        return companyId > 0 ? companyDAO.getCompanyById(companyId) : null;
    }

    public EligibilityCriteria findCriteria(int companyId) {
        return companyId > 0 ? criteriaDAO.getCriteriaByCompanyId(companyId) : null;
    }

    public List<EligibilityResult> getAllResults() {
        return eligibilityDAO.getAllResults();
    }

    public List<EligibilityResult> getResultsByStudentId(int studentId) {
        return studentId > 0 ? eligibilityDAO.getResultsByStudentId(studentId) : new ArrayList<>();
    }

    public List<EligibilityResult> getResultsByCompanyId(int companyId) {
        return companyId > 0 ? eligibilityDAO.getResultsByCompanyId(companyId) : new ArrayList<>();
    }

    private List<String> parseSkills(String skillsCsv) {
        List<String> list = new ArrayList<>();
        if (skillsCsv == null || skillsCsv.trim().isEmpty()) {
            return list;
        }
        for (String part : skillsCsv.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                list.add(trimmed);
            }
        }
        return list;
    }
}
