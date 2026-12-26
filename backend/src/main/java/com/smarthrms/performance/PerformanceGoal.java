package com.smarthrms.performance;

import jakarta.persistence.*;

@Entity
@Table(name = "performance_goals")
public class PerformanceGoal {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 200) private String title;
    @Column(length = 1000) private String detail;
    @Column(nullable = false) private int progress;
    @Column(nullable = false, length = 20) private String status = "Open";
    @Column(name = "due_date") private java.time.LocalDate dueDate;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getDetail() { return detail; } public void setDetail(String detail) { this.detail = detail; }
    public int getProgress() { return progress; } public void setProgress(int progress) { this.progress = progress; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public java.time.LocalDate getDueDate() { return dueDate; } public void setDueDate(java.time.LocalDate dueDate) { this.dueDate = dueDate; }
}
