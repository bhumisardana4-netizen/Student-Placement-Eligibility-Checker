package service;

import dao.CompanyDAO;
import model.Company;
import util.InputValidator;

import java.util.List;

/**
 * Handles company validation and CRUD business logic.
 */
public class CompanyService {

    private final CompanyDAO companyDAO;

    public CompanyService() {
        this.companyDAO = new CompanyDAO();
    }

    public boolean addCompany(Company company) {
        String error = validateCompany(company, false);
        if (error != null) {
            System.out.println("Validation Error: " + error);
            return false;
        }
        return companyDAO.addCompany(company);
    }

    public List<Company> getAllCompanies() {
        return companyDAO.getAllCompanies();
    }

    public Company getCompanyById(int companyId) {
        if (companyId <= 0) {
            return null;
        }
        return companyDAO.getCompanyById(companyId);
    }

    public boolean updateCompany(Company company) {
        if (company == null || company.getCompanyId() <= 0) {
            System.out.println("Validation Error: Invalid company ID.");
            return false;
        }
        if (companyDAO.getCompanyById(company.getCompanyId()) == null) {
            System.out.println("Company with ID " + company.getCompanyId() + " does not exist.");
            return false;
        }

        String error = validateCompany(company, true);
        if (error != null) {
            System.out.println("Validation Error: " + error);
            return false;
        }
        return companyDAO.updateCompany(company);
    }

    public boolean deleteCompany(int companyId) {
        if (companyId <= 0) {
            return false;
        }
        if (companyDAO.getCompanyById(companyId) == null) {
            System.out.println("Company with ID " + companyId + " does not exist.");
            return false;
        }
        return companyDAO.deleteCompany(companyId);
    }

    public String validateCompany(Company company, boolean isUpdate) {
        if (company == null) {
            return "Company details cannot be empty.";
        }
        if (!InputValidator.isNotBlank(company.getCompanyName())) {
            return "Company name cannot be empty.";
        }
        if (!InputValidator.isNotBlank(company.getJobRole())) {
            return "Job role cannot be empty.";
        }
        if (!InputValidator.isNotBlank(company.getLocation())) {
            return "Location cannot be empty.";
        }

        Integer excludeId = isUpdate ? company.getCompanyId() : null;
        if (companyDAO.companyNameExists(company.getCompanyName().trim(), excludeId)) {
            return "Company '" + company.getCompanyName().trim() + "' already exists.";
        }

        return null;
    }
}
