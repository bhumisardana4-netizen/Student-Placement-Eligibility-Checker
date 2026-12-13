package service;

import dao.CompanyDAO;
import dao.EligibilityDAO;
import dao.StudentDAO;
import model.Company;
import model.EligibilityResult;
import model.Student;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Generates placement statistics and reports using SQL aggregate counts,
 * Collections (List, HashMap), and basic Stream API filtering.
 */
public class ReportService {

    private final StudentDAO studentDAO;
    private final CompanyDAO companyDAO;
    private final EligibilityDAO eligibilityDAO;

    public ReportService() {
        this.studentDAO = new StudentDAO();
        this.companyDAO = new CompanyDAO();
        this.eligibilityDAO = new EligibilityDAO();
    }

    public int getTotalStudents() {
        return studentDAO.getTotalStudentCount();
    }

    public int getTotalCompanies() {
        return companyDAO.getTotalCompanyCount();
    }

    public List<EligibilityResult> getAllResults() {
        return eligibilityDAO.getAllResults();
    }

    /**
     * Filters stored results for a specific company to return only eligible students.
     */
    public List<EligibilityResult> getEligibleStudentsForCompany(int companyId) {
        List<EligibilityResult> companyResults = eligibilityDAO.getResultsByCompanyId(companyId);
        return companyResults.stream()
                .filter(result -> result.isOverallEligible())
                .collect(Collectors.toList());
    }

    /**
     * Filters all stored eligibility results to return non-eligible records.
     */
    public List<EligibilityResult> getNonEligibleResults() {
        List<EligibilityResult> allResults = eligibilityDAO.getAllResults();
        return allResults.stream()
                .filter(result -> !result.isOverallEligible())
                .collect(Collectors.toList());
    }

    public Student getStudentById(int studentId) {
        return studentDAO.getStudentById(studentId);
    }

    public Company getCompanyById(int companyId) {
        return companyDAO.getCompanyById(companyId);
    }

    public List<EligibilityResult> getResultsByStudentId(int studentId) {
        return eligibilityDAO.getResultsByStudentId(studentId);
    }

    public List<Company> getAllCompanies() {
        return companyDAO.getAllCompanies();
    }

    /**
     * Organizes eligible and non-eligible counts per company ID in a HashMap.
     * int[0] = eligible count, int[1] = non-eligible count.
     */
    public Map<Integer, int[]> getCompanyWiseStats() {
        Map<Integer, int[]> statsMap = new HashMap<>();
        List<EligibilityResult> allResults = eligibilityDAO.getAllResults();

        for (EligibilityResult result : allResults) {
            int companyId = result.getCompanyId();
            int[] counts = statsMap.getOrDefault(companyId, new int[]{0, 0});
            if (result.isOverallEligible()) {
                counts[0]++;
            } else {
                counts[1]++;
            }
            statsMap.put(companyId, counts);
        }

        return statsMap;
    }
}
