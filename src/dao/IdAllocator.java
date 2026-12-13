package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Allocates the smallest available positive primary key ID within an active transaction
 * using a MySQL advisory lock and row-level locking to prevent concurrent ID collisions.
 */
final class IdAllocator {

    private static final int LOCK_TIMEOUT_SECONDS = 10;

    private IdAllocator() {
    }

    static boolean acquireLock(Connection conn, String lockName) throws SQLException {
        String sql = "SELECT GET_LOCK(?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, lockName);
            ps.setInt(2, LOCK_TIMEOUT_SECONDS);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) == 1;
            }
        }
    }

    static void releaseLockQuietly(Connection conn, String lockName) {
        if (conn == null) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            ps.setString(1, lockName);
            ps.execute();
        } catch (SQLException ignored) {
        }
    }

    /**
     * Scans positive IDs under an exclusive row lock and returns the smallest missing positive ID.
     * Callers must pass trusted table and column identifiers only.
     */
    static int findSmallestAvailableId(Connection conn, String tableName, String idColumn) throws SQLException {
        String sql = "SELECT " + idColumn + " FROM " + tableName
                + " WHERE " + idColumn + " > 0 ORDER BY " + idColumn + " FOR UPDATE";
        int expectedId = 1;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int currentId = rs.getInt(1);
                if (currentId > expectedId) {
                    break;
                }
                if (currentId == expectedId) {
                    expectedId++;
                }
            }
        }
        return expectedId;
    }

    static void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            if (!conn.getAutoCommit()) {
                conn.rollback();
            }
        } catch (SQLException ignored) {
        }
    }

    static void restoreAutoCommitQuietly(Connection conn, boolean originalAutoCommit) {
        if (conn == null) {
            return;
        }
        try {
            if (conn.getAutoCommit() != originalAutoCommit) {
                conn.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException ignored) {
        }
    }
}
