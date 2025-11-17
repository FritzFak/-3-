package timetracking.ui;

import timetracking.models.Employee;
import timetracking.models.Session;
import timetracking.dao.SessionDAO;
import javax.swing.*;
import java.awt.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainWindow extends JFrame {
    private Employee employee;
    private SessionDAO sessionDAO;
    private JLabel statusLabel;
    private JLabel timeLabel;
    private Timer statusTimer;
    private JButton startWorkBtn;
    private JButton startLunchBtn;
    private JButton startBreakBtn;
    private JButton endLunchBtn;
    private JButton endBreakBtn;
    private JButton endWorkBtn;

    public MainWindow(Employee emp) {
        this.employee = emp;
        this.sessionDAO = new SessionDAO();

        setTitle("Учет времени - " + emp.getName());
        setSize(550, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
        updateStatus();
        startStatusUpdates();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel userLabel = new JLabel("Сотрудник: " + employee.getName() +
                " (" + employee.getDepartment() + ")");
        topPanel.add(userLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Выйти");
        logoutBtn.addActionListener(e -> logout());
        topPanel.add(logoutBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        JPanel statusPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        statusLabel = new JLabel("Статус: проверка...", JLabel.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 16));

        timeLabel = new JLabel("", JLabel.CENTER);
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        timeLabel.setForeground(Color.GRAY);

        statusPanel.add(statusLabel);
        statusPanel.add(timeLabel);

        add(statusPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        startWorkBtn = new JButton("🟢 Начать рабочий день");
        startWorkBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        startWorkBtn.addActionListener(e -> startWork());
        buttonPanel.add(startWorkBtn);

        startLunchBtn = new JButton("🍽️ Начать обед");
        startLunchBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        startLunchBtn.addActionListener(e -> startBreak("LUNCH"));
        buttonPanel.add(startLunchBtn);

        endLunchBtn = new JButton("🔴 Завершить обед");
        endLunchBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        endLunchBtn.addActionListener(e -> endCurrentBreak());
        buttonPanel.add(endLunchBtn);

        startBreakBtn = new JButton("☕ Технический перерыв");
        startBreakBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        startBreakBtn.addActionListener(e -> startBreak("BREAK"));
        buttonPanel.add(startBreakBtn);

        endBreakBtn = new JButton("🔴 Завершить перерыв");
        endBreakBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        endBreakBtn.addActionListener(e -> endCurrentBreak());
        buttonPanel.add(endBreakBtn);

        endWorkBtn = new JButton("⏹️ Завершить рабочий день");
        endWorkBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        endWorkBtn.addActionListener(e -> endWork());
        buttonPanel.add(endWorkBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        updateButtonStates();
    }

    private void startStatusUpdates() {
        statusTimer = new Timer(1000, e -> updateStatus()); // Обновление каждую секунду
        statusTimer.start();
    }

    private void updateStatus() {
        Session active = sessionDAO.findActiveSession(employee.getId());
        LocalDateTime now = LocalDateTime.now();

        if (active == null) {
            statusLabel.setText("Статус: Не работает");
            statusLabel.setForeground(Color.RED);
            timeLabel.setText("Время: " + now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        } else {
            String typeText = "";
            Color color = Color.BLACK;

            switch (active.getType()) {
                case "WORK":
                    typeText = "Работа";
                    color = Color.BLUE;
                    break;
                case "LUNCH":
                    typeText = "Обед";
                    color = Color.ORANGE;
                    break;
                case "BREAK":
                    typeText = "Технический перерыв";
                    color = Color.MAGENTA;
                    break;
            }

            Duration duration = Duration.between(active.getStartTime(), now);
            long hours = duration.toHours();
            long minutes = duration.toMinutesPart();
            long seconds = duration.toSecondsPart();

            statusLabel.setText(String.format("Статус: %s", typeText));
            statusLabel.setForeground(color);
            timeLabel.setText(String.format("Длительность: %d ч. %d мин. %d сек. | Начало: %s",
                    hours, minutes, seconds,
                    active.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm:ss"))));
        }

        updateButtonStates();
    }

    private void updateButtonStates() {
        Session active = sessionDAO.findActiveSession(employee.getId());

        if (active == null) {
            startWorkBtn.setEnabled(true);
            startLunchBtn.setEnabled(false);
            startBreakBtn.setEnabled(false);
            endLunchBtn.setEnabled(false);
            endBreakBtn.setEnabled(false);
            endWorkBtn.setEnabled(false);
        } else {
            switch (active.getType()) {
                case "WORK":
                    startWorkBtn.setEnabled(false);
                    startLunchBtn.setEnabled(true);
                    startBreakBtn.setEnabled(true);
                    endLunchBtn.setEnabled(false);
                    endBreakBtn.setEnabled(false);
                    endWorkBtn.setEnabled(true);
                    break;

                case "LUNCH":
                    startWorkBtn.setEnabled(false);
                    startLunchBtn.setEnabled(false);
                    startBreakBtn.setEnabled(false);
                    endLunchBtn.setEnabled(true);
                    endBreakBtn.setEnabled(false);
                    endWorkBtn.setEnabled(false);
                    break;

                case "BREAK":
                    startWorkBtn.setEnabled(false);
                    startLunchBtn.setEnabled(false);
                    startBreakBtn.setEnabled(false);
                    endLunchBtn.setEnabled(false);
                    endBreakBtn.setEnabled(true);
                    endWorkBtn.setEnabled(false);
                    break;
            }
        }
    }

    private void startWork() {
        Session active = sessionDAO.findActiveSession(employee.getId());
        if (active != null) {
            JOptionPane.showMessageDialog(this,
                    " У вас уже есть активная сессия: " + getSessionTypeName(active.getType()));
            return;
        }

        Session session = new Session(employee.getId(), "WORK");
        if (sessionDAO.save(session)) {
            showSuccessMessage(" Рабочий день начат в " +
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            updateStatus();
        } else {
            showErrorMessage(" Ошибка начала рабочего дня");
        }
    }

    private void startBreak(String breakType) {
        Session activeWork = sessionDAO.findActiveSession(employee.getId());

        if (activeWork == null || !"WORK".equals(activeWork.getType())) {
            showErrorMessage(" Сначала начните рабочий день");
            return;
        }

        activeWork.setStatus("PAUSED");
        if (sessionDAO.update(activeWork)) {
            Session breakSession = new Session(employee.getId(), breakType);
            if (sessionDAO.save(breakSession)) {
                String breakName = getSessionTypeName(breakType);
                showSuccessMessage(" " + breakName + " начат");
                updateStatus();
            }
        }
    }

    private void endCurrentBreak() {
        Session activeBreak = sessionDAO.findActiveSession(employee.getId());

        if (activeBreak == null || "WORK".equals(activeBreak.getType())) {
            showErrorMessage(" Нет активного перерыва для завершения");
            return;
        }

        endBreak(activeBreak);
    }

    private void endWork() {
        Session active = sessionDAO.findActiveSession(employee.getId());

        if (active == null) {
            showErrorMessage(" Нет активной сессии для завершения");
            return;
        }

        if ("WORK".equals(active.getType())) {
            completeSession(active, "Рабочий день");
        } else {
            showErrorMessage(" Сначала завершите текущий перерыв");
        }
    }

    private void endBreak(Session breakSession) {
        breakSession.setEndTime(LocalDateTime.now());
        breakSession.setStatus("FINISHED");

        if (breakSession.getStartTime() != null) {
            long minutes = Duration.between(breakSession.getStartTime(), breakSession.getEndTime()).toMinutes();
            breakSession.setDurationMinutes((int) minutes);
        }

        if (sessionDAO.update(breakSession)) {
            resumeWorkSession();

            String breakName = getSessionTypeName(breakSession.getType());
            showSuccessMessage(" " + breakName + " завершен\nДлительность: " + breakSession.getDurationMinutes() + " мин.");
            updateStatus();
        }
    }

    private void resumeWorkSession() {
        String sql = "SELECT * FROM sessions WHERE employee_id = ? AND type = 'WORK' AND status = 'PAUSED' ORDER BY start_time DESC LIMIT 1";

        try (var conn = timetracking.Database.getConnection();
             var stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, employee.getId());
            var rs = stmt.executeQuery();

            if (rs.next()) {
                Session workSession = new Session();
                workSession.setId(rs.getInt("id"));
                workSession.setStatus("ACTIVE");
                sessionDAO.update(workSession);
            }
        } catch (Exception e) {
            System.err.println("Ошибка возобновления работы: " + e.getMessage());
        }
    }

    private void completeSession(Session session, String sessionType) {
        session.setEndTime(LocalDateTime.now());
        session.setStatus("FINISHED");

        if (session.getStartTime() != null) {
            long minutes = Duration.between(session.getStartTime(), session.getEndTime()).toMinutes();
            session.setDurationMinutes((int) minutes);
        }

        if (sessionDAO.update(session)) {
            long hours = session.getDurationMinutes() / 60;
            long mins = session.getDurationMinutes() % 60;
            showSuccessMessage(" " + sessionType + " завершен\nОтработано: " + hours + " ч. " + mins + " мин.");
            updateStatus();
        }
    }

    private String getSessionTypeName(String type) {
        switch (type) {
            case "WORK": return "Работа";
            case "LUNCH": return "Обед";
            case "BREAK": return "Технический перерыв";
            default: return type;
        }
    }

    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Успех", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showErrorMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    private void logout() {
        if (statusTimer != null) {
            statusTimer.stop();
        }
        dispose();
        new LoginWindow().setVisible(true);
    }
}