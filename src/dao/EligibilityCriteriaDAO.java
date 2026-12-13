package dao;

import model.EligibilityCriteria;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

/**
 * Data Access Object for CRUD operations on the eligibility_criteria table.
 */
public class EligibilityCriteriaDAO {

    public boolean addCriteria(EligibilityCriteria criteria) {
        String sql = "INSERT INTO eligibility_criteria "
                + "(company_id, min_cgpa, min_10th, min_12th, min_attendance, max_backlogs, required_skills) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, criteria.getCompanyId());
            ps.setDouble(2, criteria.getMinCgpa());
            ps.setDouble(3, criteria.getMin10th());
            ps.setDouble(4, criteria.getMin12th());
            ps.setDouble(5, criteria.getMinAttendance());
            ps.setInt(6, criteria.getMaxBacklogs());
            ps.setString(7, criteria.getRequiredSkills());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        criteria.setCriteriaId(keys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Database error while adding eligibility criteria: " + e.getMessage());
        }

        return false;
    }

    public EligibilityCriteria getCriteriaByCompanyId(int companyId) {
        String sql = "SELECT criteria_id, company_id, min_cgpa, min_10th, min_12th, "
                + "min_attendance, max_backlogs, required_skills "
                + "FROM eligibility_criteria WHERE company_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, companyId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToCriteria(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Database error while fetching eligibility criteria: " + e.getMessage());
        }

        return null;
    }

    public boolean updateCriteria(EligibilityCriteria criteria) {
        String sql = "UPDATE eligibility_criteria SET min_cgpa = ?, min_10th = ?, min_12th = ?, "
                + "min_attendance = ?, max_backlogs = ?, required_skills = ? WHERE company_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, criteria.getMinCgpa());
            ps.setDouble(2, criteria.getMin10th());
            ps.setDouble(3, criteria.getMin12th());
            ps.setDouble(4, criteria.getMinAttendance());
            ps.setInt(5, criteria.getMaxBacklogs());
            ps.setString(6, criteria.getRequiredSkills());
            ps.setInt(7, criteria.getCompanyId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Database error while updating eligibility criteria: " + e.getMessage());
        }

        return false;
    }

    public boolean deleteCriteria(int companyId) {
        String sql = "DELETE FROM eligibility_criteria WHERE company_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, companyId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Database error while deleting eligibility criteria: " + e.getMessage());
        }

        return false;
    }

    public Map<Integer, EligibilityCriteria> getAllCriteriaByCompanyId() {
        Map<Integer, EligibilityCriteria> criteriaMap = new HashMap<>();
        String sql = "SELECT criteria_id, company_id, min_cgpa, min_10th, min_12th, "
                + "min_attendance, max_backlogs, required_skills "
                + "FROM eligibility_criteria ORDER BY company_id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                EligibilityCriteria criteria = mapRowToCriteria(rs);
                criteriaMap.put(criteria.getCompanyId(), criteria);
            }

        } catch (SQLException e) {
            System.out.println("Database error while fetching all criteria: " + e.getMessage());
        }

        return criteriaMap;
    }

    private EligibilityCriteria mapRowToCriteria(ResultSet rs) throws SQLException {
        return new EligibilityCriteria(
                rs.getInt("criteria_id"),
                rs.getInt("company_id"),
                rs.getDouble("min_cgpa"),
                rs.getDouble("min_10th"),
                rs.getDouble("min_12th"),
                rs.getDouble("min_attendance"),
                rs.getInt("max_backlogs"),
                rs.getString("required_skills")
        );
    }
}
