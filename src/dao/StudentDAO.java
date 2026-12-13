package dao;

import model.Student;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for CRUD operations on the MySQL students table.
 */
public class StudentDAO {

    private static final String STUDENT_ID_LOCK = "student_placement_student_id_lock";

    private static final String SELECT_ALL_COLS =
            "SELECT student_id, name, age, email, cgpa, marks_10th, marks_12th, "
                    + "attendance, backlogs, technical_skills, family_income FROM students ";

    public boolean addStudent(Student student) {
        String insertSql = "INSERT INTO students "
                + "(student_id, name, age, email, cgpa, marks_10th, marks_12th, attendance, backlogs, technical_skills, family_income) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            boolean lockAcquired = false;
            conn.setAutoCommit(false);

            try {
                lockAcquired = IdAllocator.acquireLock(conn, STUDENT_ID_LOCK);
                if (!lockAcquired) {
                    IdAllocator.rollbackQuietly(conn);
                    System.out.println("Database error while adding student: Could not acquire ID allocation lock.");
                    return false;
                }

                int nextStudentId = IdAllocator.findSmallestAvailableId(conn, "students", "student_id");

                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setInt(1, nextStudentId);
                    bindStudentParameters(ps, student, 2);
                    if (ps.executeUpdate() > 0) {
                        conn.commit();
                        student.setStudentId(nextStudentId);
                        return true;
                    }
                }
                IdAllocator.rollbackQuietly(conn);
            } catch (SQLException e) {
                IdAllocator.rollbackQuietly(conn);
                System.out.println("Database error while adding student: " + e.getMessage());
            } finally {
                if (lockAcquired) {
                    IdAllocator.releaseLockQuietly(conn, STUDENT_ID_LOCK);
                }
                IdAllocator.restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        } catch (SQLException e) {
            System.out.println("Database error while adding student: " + e.getMessage());
        }
        return false;
    }

    public List<Student> getAllStudents() {
        return fetchStudents(SELECT_ALL_COLS + "ORDER BY student_id", null);
    }

    public List<Student> searchStudentsByName(String nameKeyword) {
        return fetchStudents(
                SELECT_ALL_COLS + "WHERE LOWER(name) LIKE LOWER(?) ORDER BY student_id",
                "%" + nameKeyword + "%"
        );
    }

    public Student getStudentById(int studentId) {
        String sql = SELECT_ALL_COLS + "WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToStudent(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while searching student: " + e.getMessage());
        }
        return null;
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET name = ?, age = ?, email = ?, cgpa = ?, "
                + "marks_10th = ?, marks_12th = ?, attendance = ?, backlogs = ?, "
                + "technical_skills = ?, family_income = ? WHERE student_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindStudentParameters(ps, student, 1);
            ps.setInt(11, student.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Database error while updating student: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteStudent(int studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Database error while deleting student: " + e.getMessage());
        }
        return false;
    }

    public int getTotalStudentCount() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.out.println("Database error while counting students: " + e.getMessage());
        }
        return 0;
    }

    public boolean emailExists(String email, Integer excludeStudentId) {
        String sql = (excludeStudentId == null)
                ? "SELECT 1 FROM students WHERE LOWER(email) = LOWER(?)"
                : "SELECT 1 FROM students WHERE LOWER(email) = LOWER(?) AND student_id <> ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            if (excludeStudentId != null) {
                ps.setInt(2, excludeStudentId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database error while checking email uniqueness: " + e.getMessage());
        }
        return false;
    }

    private List<Student> fetchStudents(String sql, String likeParam) {
        List<Student> students = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (likeParam != null) {
                ps.setString(1, likeParam);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRowToStudent(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error while fetching students: " + e.getMessage());
        }
        return students;
    }

    private void bindStudentParameters(PreparedStatement ps, Student student, int startIndex) throws SQLException {
        ps.setString(startIndex, student.getName());
        ps.setInt(startIndex + 1, student.getAge());
        ps.setString(startIndex + 2, student.getEmail());
        ps.setDouble(startIndex + 3, student.getCgpa());
        ps.setDouble(startIndex + 4, student.getTenthPercentage());
        ps.setDouble(startIndex + 5, student.getTwelfthPercentage());
        ps.setDouble(startIndex + 6, student.getAttendance());
        ps.setInt(startIndex + 7, student.getBacklogs());
        ps.setString(startIndex + 8, student.getTechnicalSkills());

        if (student.getFamilyIncome() != null) {
            ps.setDouble(startIndex + 9, student.getFamilyIncome());
        } else {
            ps.setNull(startIndex + 9, Types.DECIMAL);
        }
    }

    private Student mapRowToStudent(ResultSet rs) throws SQLException {
        BigDecimal incomeBd = rs.getBigDecimal("family_income");
        Double familyIncome = (incomeBd != null) ? incomeBd.doubleValue() : null;

        return new Student(
                rs.getInt("student_id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("email"),
                rs.getDouble("cgpa"),
                rs.getDouble("marks_10th"),
                rs.getDouble("marks_12th"),
                rs.getDouble("attendance"),
                rs.getInt("backlogs"),
                rs.getString("technical_skills"),
                familyIncome
        );
    }
}
