package dao;

import model.Company;
import model.EligibilityCriteria;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for CRUD operations on the MySQL companies table.
 */
public class CompanyDAO {

    private static final String COMPANY_ID_LOCK = "student_placement_company_id_lock";

    public boolean addCompany(Company company) {
        return addCompanyWithCriteria(company, null);
    }

    /**
     * Inserts a company with the smallest available positive company_id inside a transaction,
     * optionally inserting its linked eligibility_criteria in the same atomic transaction.
     */
    public boolean addCompanyWithCriteria(Company company, EligibilityCriteria criteria) {
        String insertCompanySql = "INSERT INTO companies (company_id, company_name, job_role, location) VALUES (?, ?, ?, ?)";
        String insertCriteriaSql = "INSERT INTO eligibility_criteria "
                + "(company_id, min_cgpa, min_10th, min_12th, min_attendance, max_backlogs, required_skills) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            boolean lockAcquired = false;
            conn.setAutoCommit(false);

            try {
                lockAcquired = IdAllocator.acquireLock(conn, COMPANY_ID_LOCK);
                if (!lockAcquired) {
                    IdAllocator.rollbackQuietly(conn);
                    System.out.println("Database error while adding company: Could not acquire ID allocation lock.");
                    return false;
                }

                int nextCompanyId = IdAllocator.findSmallestAvailableId(conn, "companies", "company_id");

                try (PreparedStatement ps = conn.prepareStatement(insertCompanySql)) {
                    ps.setInt(1, nextCompanyId);
                    ps.setString(2, company.getCompanyName());
                    ps.setString(3, company.getJobRole());
                    ps.setString(4, company.getLocation());

                    if (ps.executeUpdate() == 0) {
                        IdAllocator.rollbackQuietly(conn);
                        return false;
                    }
                }

                if (criteria != null) {
                    criteria.setCompanyId(nextCompanyId);
                    try (PreparedStatement psCriteria = conn.prepareStatement(insertCriteriaSql, Statement.RETURN_GENERATED_KEYS)) {
                        psCriteria.setInt(1, nextCompanyId);
                        psCriteria.setDouble(2, criteria.getMinCgpa());
                        psCriteria.setDouble(3, criteria.getMin10th());
                        psCriteria.setDouble(4, criteria.getMin12th());
                        psCriteria.setDouble(5, criteria.getMinAttendance());
                        psCriteria.setInt(6, criteria.getMaxBacklogs());
                        psCriteria.setString(7, criteria.getRequiredSkills());

                        if (psCriteria.executeUpdate() == 0) {
                            IdAllocator.rollbackQuietly(conn);
                            return false;
                        }
                        try (ResultSet keys = psCriteria.getGeneratedKeys()) {
                            if (keys.next()) {
                                criteria.setCriteriaId(keys.getInt(1));
                            }
                        }
                    }
                }

                conn.commit();
                company.setCompanyId(nextCompanyId);
                return true;

            } catch (SQLException e) {
                IdAllocator.rollbackQuietly(conn);
                System.out.println("Database error while adding company: " + e.getMessage());
            } finally {
                if (lockAcquired) {
                    IdAllocator.releaseLockQuietly(conn, COMPANY_ID_LOCK);
                }
                IdAllocator.restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        } catch (SQLException e) {
            System.out.println("Database error while adding company: " + e.getMessage());
        }

        return false;
    }

    public List<Company> getAllCompanies() {
        List<Company> companies = new ArrayList<>();
        String sql = "SELECT company_id, company_name, job_role, location FROM companies ORDER BY company_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                companies.add(mapRowToCompany(rs));
            }

        } catch (SQLException e) {
            System.out.println("Database error while fetching companies: " + e.getMessage());
        }

        return companies;
    }

    public Company getCompanyById(int companyId) {
        String sql = "SELECT company_id, company_name, job_role, location FROM companies WHERE company_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, companyId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCompany(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error while searching company: " + e.getMessage());
        }

        return null;
    }

    /**
     * Returns total number of registered companies using SQL COUNT(*).
     */
    public int getTotalCompanyCount() {
        String sql = "SELECT COUNT(*) FROM companies";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Database error while counting companies: " + e.getMessage());
        }

        return 0;
    }

    public boolean updateCompany(Company company) {
        String sql = "UPDATE companies SET company_name = ?, job_role = ?, location = ? WHERE company_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, company.getCompanyName());
            ps.setString(2, company.getJobRole());
            ps.setString(3, company.getLocation());
            ps.setInt(4, company.getCompanyId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Database error while updating company: " + e.getMessage());
        }

        return false;
    }

    public boolean deleteCompany(int companyId) {
        String sql = "DELETE FROM companies WHERE company_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, companyId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Database error while deleting company: " + e.getMessage());
        }

        return false;
    }

    public boolean companyNameExists(String companyName, Integer excludeCompanyId) {
        String sql = (excludeCompanyId == null)
                ? "SELECT 1 FROM companies WHERE LOWER(company_name) = LOWER(?)"
                : "SELECT 1 FROM companies WHERE LOWER(company_name) = LOWER(?) AND company_id <> ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, companyName);
            if (excludeCompanyId != null) {
                ps.setInt(2, excludeCompanyId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("Database error while checking company name: " + e.getMessage());
        }

        return false;
    }

    private Company mapRowToCompany(ResultSet rs) throws SQLException {
        return new Company(
                rs.getInt("company_id"),
                rs.getString("company_name"),
                rs.getString("job_role"),
                rs.getString("location")
        );
    }
}
