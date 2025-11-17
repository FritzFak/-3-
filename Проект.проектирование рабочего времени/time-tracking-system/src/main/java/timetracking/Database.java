package timetracking;

import java.sql.*;

public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/timetracking";
    private static final String USER = "timetracking_user";
    private static final String PASSWORD = "simple_password";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Подключение к БД успешно");

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as count FROM employees");
            if (rs.next()) {
                int count = rs.getInt("count");
                System.out.println("📊 Найдено сотрудников в базе: " + count);

                if (count == 0) {
                    System.out.println("❌ В базе нет сотрудников! Нужно добавить тестовые данные.");
                } else {
                    System.out.println("👥 Сотрудники в базе:");
                    ResultSet employees = stmt.executeQuery("SELECT name, email, role FROM employees");
                    while (employees.next()) {
                        System.out.println("  - " + employees.getString("name") +
                                " (" + employees.getString("email") +
                                ") - " + employees.getString("role"));
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("❌ Ошибка подключения: " + e.getMessage());
            System.out.println("🔧 Проверьте:");
            System.out.println("1. Запущен ли MySQL сервер");
            System.out.println("2. Создана ли база 'timetracking'");
            System.out.println("3. Выполнены ли команды создания пользователя");
        }
    }
}