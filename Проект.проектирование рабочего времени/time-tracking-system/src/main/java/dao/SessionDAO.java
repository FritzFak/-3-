package timetracking.dao;

import timetracking.Database;
import timetracking.models.Session;
import java.sql.*;
import java.time.LocalDateTime;

public class SessionDAO {

    public boolean save(Session session) {
        String sql = "INSERT INTO sessions (employee_id, start_time, type, status) VALUES (?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, session.getEmployeeId());
            stmt.setTimestamp(2, Timestamp.valueOf(session.getStartTime()));
            stmt.setString(3, session.getType());
            stmt.setString(4, session.getStatus());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    session.setId(rs.getInt(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Ошибка сохранения сессии: " + e.getMessage());
            return false;
        }
    }

    public Session findActiveSession(int employeeId) {
        String sql = "SELECT * FROM sessions WHERE employee_id = ? AND status = 'ACTIVE' ORDER BY start_time DESC LIMIT 1";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employeeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToSession(rs);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска активной сессии: " + e.getMessage());
        }
        return null;
    }

    public boolean update(Session session) {
        String sql = "UPDATE sessions SET end_time = ?, status = ?, duration_minutes = ? WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (session.getEndTime() != null) {
                stmt.setTimestamp(1, Timestamp.valueOf(session.getEndTime()));
            } else {
                stmt.setNull(1, Types.TIMESTAMP);
            }

            stmt.setString(2, session.getStatus());
            stmt.setInt(3, session.getDurationMinutes());
            stmt.setInt(4, session.getId());

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Ошибка обновления сессии: " + e.getMessage());
            return false;
        }
    }

    private Session mapResultSetToSession(ResultSet rs) throws SQLException {
        Session session = new Session();
        session.setId(rs.getInt("id"));
        session.setEmployeeId(rs.getInt("employee_id"));

        Timestamp start = rs.getTimestamp("start_time");
        if (start != null) session.setStartTime(start.toLocalDateTime());

        Timestamp end = rs.getTimestamp("end_time");
        if (end != null) session.setEndTime(end.toLocalDateTime());

        session.setType(rs.getString("type"));
        session.setStatus(rs.getString("status"));
        session.setDurationMinutes(rs.getInt("duration_minutes"));
        return session;
    }
}