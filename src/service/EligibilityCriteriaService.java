package service;

import dao.CompanyDAO;
import dao.EligibilityCriteriaDAO;
import model.EligibilityCriteria;
import util.InputValidator;

import java.util.Map;

/**
 * Handles validation and business rules for company eligibility criteria.
 */
public class EligibilityCriteriaService {

    private final EligibilityCriteriaDAO criteriaDAO;
    private final CompanyDAO companyDAO;

    public EligibilityCriteriaService() {
        this.criteriaDAO = new EligibilityCriteriaDAO();
        this.companyDAO = new CompanyDAO();
    }

    public boolean addCriteria(EligibilityCriteria criteria) {
        if (criteria == null || criteria.getCompanyId() <= 0) {
            System.out.println("Validation Error: Invalid company ID.");
            return false;
        }
        if (companyDAO.getCompanyById(criteria.getCompanyId()) == null) {
            System.out.println("Company with ID " + criteria.getCompanyId() + " does not exist.");
            return false;
        }
        if (criteriaDAO.getCriteriaByCompanyId(criteria.getCompanyId()) != null) {
            System.out.println("Validation Error: Criteria already exist for company ID "
                    + criteria.getCompanyId() + ". Use Update Criteria instead.");
            return false;
        }

        String error = validateCriteria(criteria);
        if (error != null) {
            System.out.println("Validation Error: " + error);
            return false;
        }

        return criteriaDAO.addCriteria(criteria);
    }

    public EligibilityCriteria getCriteriaByCompanyId(int companyId) {
        if (companyId <= 0) {
            return null;
        }
        return criteriaDAO.getCriteriaByCompanyId(companyId);
    }

    public boolean updateCriteria(EligibilityCriteria criteria) {
        if (criteria == null || criteria.getCompanyId() <= 0) {
            System.out.println("Validation Error: Invalid company ID.");
            return false;
        }
        if (companyDAO.getCompanyById(criteria.getCompanyId()) == null) {
            System.out.println("Company with ID " + criteria.getCompanyId() + " does not exist.");
            return false;
        }
        if (criteriaDAO.getCriteriaByCompanyId(criteria.getCompanyId()) == null) {
            System.out.println("No eligibility criteria found for company ID "
                    + criteria.getCompanyId() + ". Use Add Criteria first.");
            return false;
        }

        String error = validateCriteria(criteria);
        if (error != null) {
            System.out.println("Validation Error: " + error);
            return false;
        }

        return criteriaDAO.updateCriteria(criteria);
    }

    public boolean deleteCriteria(int companyId) {
        if (companyId <= 0) {
            return false;
        }
        if (criteriaDAO.getCriteriaByCompanyId(companyId) == null) {
            System.out.println("No eligibility criteria found for company ID " + companyId + ".");
            return false;
        }
        return criteriaDAO.deleteCriteria(companyId);
    }

    public Map<Integer, EligibilityCriteria> getAllCriteriaMap() {
        return criteriaDAO.getAllCriteriaByCompanyId();
    }

    public String validateCriteria(EligibilityCriteria criteria) {
        if (!InputValidator.isValidCgpa(criteria.getMinCgpa())) {
            return "Minimum CGPA must be between 0.0 and 10.0.";
        }
        if (!InputValidator.isValidPercentage(criteria.getMin10th())) {
            return "Minimum 10th percentage must be between 0.0 and 100.0.";
        }
        if (!InputValidator.isValidPercentage(criteria.getMin12th())) {
            return "Minimum 12th percentage must be between 0.0 and 100.0.";
        }
        if (!InputValidator.isValidPercentage(criteria.getMinAttendance())) {
            return "Minimum attendance must be between 0.0 and 100.0.";
        }
        if (!InputValidator.isValidBacklogs(criteria.getMaxBacklogs())) {
            return "Maximum backlogs cannot be negative.";
        }
        if (!InputValidator.isNotBlank(criteria.getRequiredSkills())) {
            return "Required technical skills cannot be empty.";
        }
        return null;
    }
}
