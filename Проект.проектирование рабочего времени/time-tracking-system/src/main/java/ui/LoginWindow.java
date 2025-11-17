package timetracking.ui;

import timetracking.dao.EmployeeDAO;
import timetracking.models.Employee;
import javax.swing.*;
import java.awt.*;

public class LoginWindow extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;

    public LoginWindow() {
        setTitle("Учет рабочего времени - Вход");
        setSize(400, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        // Заголовок
        JLabel titleLabel = new JLabel("Вход в систему", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(titleLabel, BorderLayout.NORTH);

        // Панель формы
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Email:"));
        emailField = new JTextField();
        formPanel.add(emailField);

        formPanel.add(new JLabel("Пароль:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        JButton loginBtn = new JButton("Войти");
        formPanel.add(new JLabel()); // пустая ячейка
        formPanel.add(loginBtn);

        add(formPanel, BorderLayout.CENTER);

        // Подсказка
        JPanel hintPanel = new JPanel();
        hintPanel.add(new JLabel("Тестовые пользователи: ivan@company.com, maria@company.com, admin@company.com"));
        add(hintPanel, BorderLayout.SOUTH);

        // Обработчик входа
        loginBtn.addActionListener(e -> login());
        getRootPane().setDefaultButton(loginBtn);
    }

    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните все поля", "Ошибка", JOptionPane.WARNING_MESSAGE);
            return;
        }

        EmployeeDAO dao = new EmployeeDAO();
        Employee emp = dao.findByEmail(email);

        if (emp != null && emp.getPassword().equals(password)) {
            dispose();
            new MainWindow(emp).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Неверный email или пароль", "Ошибка входа", JOptionPane.ERROR_MESSAGE);
        }
    }
}