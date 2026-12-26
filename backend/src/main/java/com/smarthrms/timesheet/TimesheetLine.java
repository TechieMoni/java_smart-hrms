package com.smarthrms.timesheet;

import jakarta.persistence.*;

@Entity
@Table(name = "timesheet_lines")
public class TimesheetLine {
    @Id @Column(length = 36) private String id;
    @Column(name = "timesheet_id", nullable = false, length = 36) private String timesheetId;
    @Column(name = "project_id", nullable = false, length = 36) private String projectId;
    @Column(nullable = false, length = 80) private String hours;
    @Column(length = 300) private String note;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getTimesheetId() { return timesheetId; } public void setTimesheetId(String timesheetId) { this.timesheetId = timesheetId; }
    public String getProjectId() { return projectId; } public void setProjectId(String projectId) { this.projectId = projectId; }
    public String getHours() { return hours; } public void setHours(String hours) { this.hours = hours; }
    public String getNote() { return note; } public void setNote(String note) { this.note = note; }
}
