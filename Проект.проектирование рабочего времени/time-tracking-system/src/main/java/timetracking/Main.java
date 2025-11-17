package timetracking;

import timetracking.ui.LoginWindow;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        System.out.println(" Проверка подключения к базе данных...");
        Database.testConnection();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Ошибка настройки внешнего вида: " + e.getMessage());
            }

            System.out.println(" Запуск приложения...");
            new LoginWindow().setVisible(true);
        });
    }
}