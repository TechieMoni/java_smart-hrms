package com.smarthrms.employee;

import jakarta.persistence.*;

@Entity
@Table(name = "employee_offboarding_tasks", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "task_index"}))
public class OffboardingTask {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "task_index", nullable = false) private int taskIndex;
    @Column(nullable = false) private boolean done;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public int getTaskIndex() { return taskIndex; } public void setTaskIndex(int taskIndex) { this.taskIndex = taskIndex; }
    public boolean isDone() { return done; } public void setDone(boolean done) { this.done = done; }
}
