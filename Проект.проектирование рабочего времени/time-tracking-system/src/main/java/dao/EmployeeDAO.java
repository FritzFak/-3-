package timetracking.dao;

import timetracking.Database;
import timetracking.models.Employee;
import java.sql.*;

public class EmployeeDAO {

    public Employee findByEmail(String email) {
        String sql = "SELECT * FROM employees WHERE email = ? AND active = true";

        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Employee emp = new Employee();
                emp.setId(rs.getInt("id"));
                emp.setName(rs.getString("name"));
                emp.setEmail(rs.getString("email"));
                emp.setPassword(rs.getString("password"));
                emp.setRole(rs.getString("role"));
                emp.setDepartment(rs.getString("department"));
                emp.setActive(rs.getBoolean("active"));
                return emp;
            }
        } catch (SQLException e) {
            System.err.println("Ошибка поиска сотрудника: " + e.getMessage());
        }
        return null;
    }
}