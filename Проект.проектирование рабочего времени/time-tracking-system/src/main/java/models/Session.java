package timetracking.models;

import java.time.LocalDateTime;

public class Session {
    private int id;
    private int employeeId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String type;
    private String status;
    private int durationMinutes;

    public Session() {}

    public Session(int employeeId, String type) {
        this.employeeId = employeeId;
        this.type = type;
        this.startTime = LocalDateTime.now();
        this.status = "ACTIVE";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
}