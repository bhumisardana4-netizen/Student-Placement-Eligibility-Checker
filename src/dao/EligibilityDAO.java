package dao;

import model.EligibilityResult;
import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for saving and querying placement results in eligibility_results.
 */
public class EligibilityDAO {

    private static final String BASE_SELECT =
            "SELECT er.result_id, er.student_id, er.company_id, "
                    + "er.cgpa_passed, er.tenth_passed, er.twelfth_passed, "
                    + "er.attendance_passed, er.backlogs_passed, er.skills_passed, "
                    + "er.is_eligible, er.rejection_reasons, er.checked_at, "
                    + "s.name AS student_name, c.company_name "
                    + "FROM eligibility_results er "
                    + "JOIN students s ON er.student_id = s.student_id "
                    + "JOIN companies c ON er.company_id = c.company_id ";

    /**
     * Inserts a new result or updates the existing row if (student_id, company_id) already exists.
     */
    public boolean saveEligibilityResult(EligibilityResult result) {
        EligibilityResult existing = getResultByStudentAndCompany(result.getStudentId(), result.getCompanyId());
        boolean isUpdate = (existing != null);

        String sql = isUpdate
                ? "UPDATE eligibility_results SET cgpa_passed = ?, tenth_passed = ?, twelfth_passed = ?, "
                    + "attendance_passed = ?, backlogs_passed = ?, skills_passed = ?, "
                    + "is_eligible = ?, rejection_reasons = ? WHERE student_id = ? AND company_id = ?"
                : "INSERT INTO eligibility_results (cgpa_passed, tenth_passed, twelfth_passed, attendance_passed, "
                    + "backlogs_passed, skills_passed, is_eligible, rejection_reasons, student_id, company_id) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindCheckParameters(ps, result);
            ps.setInt(9, result.getStudentId());
            ps.setInt(10, result.getCompanyId());

            if (ps.executeUpdate() > 0) {
                if (isUpdate) {
                    result.setResultId(existing.getResultId());
                } else {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            result.setResultId(keys.getInt(1));
                        }
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.out.println("Database error while saving eligibility result: " + e.getMessage());
        }
        return false;
    }

    public EligibilityResult getResultByStudentAndCompany(int studentId, int companyId) {
        String sql = BASE_SELECT + "WHERE er.student_id = ? AND er.company_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, companyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToResult(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while fetching eligibility result: " + e.getMessage());
        }
        return null;
    }

    public List<EligibilityResult> getAllResults() {
        return fetchResultList(BASE_SELECT + "ORDER BY er.result_id", null);
    }

    public List<EligibilityResult> getResultsByStudentId(int studentId) {
        return fetchResultList(BASE_SELECT + "WHERE er.student_id = ? ORDER BY er.company_id", studentId);
    }

    public List<EligibilityResult> getResultsByCompanyId(int companyId) {
        return fetchResultList(BASE_SELECT + "WHERE er.company_id = ? ORDER BY er.student_id", companyId);
    }

    private List<EligibilityResult> fetchResultList(String sql, Integer idParam) {
        List<EligibilityResult> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (idParam != null) {
                ps.setInt(1, idParam);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRowToResult(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while fetching eligibility results: " + e.getMessage());
        }
        return results;
    }

    private void bindCheckParameters(PreparedStatement ps, EligibilityResult result) throws SQLException {
        ps.setBoolean(1, result.isCgpaPassed());
        ps.setBoolean(2, result.isTenthPassed());
        ps.setBoolean(3, result.isTwelfthPassed());
        ps.setBoolean(4, result.isAttendancePassed());
        ps.setBoolean(5, result.isBacklogsPassed());
        ps.setBoolean(6, result.isSkillsPassed());
        ps.setBoolean(7, result.isOverallEligible());

        if (result.getRejectionReasons() != null && !result.getRejectionReasons().trim().isEmpty()) {
            ps.setString(8, result.getRejectionReasons());
        } else {
            ps.setNull(8, Types.VARCHAR);
        }
    }

    private EligibilityResult mapRowToResult(ResultSet rs) throws SQLException {
        EligibilityResult result = new EligibilityResult(
                rs.getInt("student_id"),
                rs.getInt("company_id"),
                rs.getBoolean("cgpa_passed"),
                rs.getBoolean("tenth_passed"),
                rs.getBoolean("twelfth_passed"),
                rs.getBoolean("attendance_passed"),
                rs.getBoolean("backlogs_passed"),
                rs.getBoolean("skills_passed"),
                rs.getBoolean("is_eligible"),
                rs.getString("rejection_reasons")
        );
        result.setResultId(rs.getInt("result_id"));
        result.setCheckedAt(rs.getTimestamp("checked_at"));
        result.setStudentName(rs.getString("student_name"));
        result.setCompanyName(rs.getString("company_name"));
        return result;
    }
}
