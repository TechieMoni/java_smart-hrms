package com.smarthrms.employee;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "employee_offboarding")
public class Offboarding {
    @Id @Column(name = "user_id", length = 36) private String userId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 40) private String reason;
    @Column(name = "last_day", nullable = false) private LocalDate lastDay;
    @Column(nullable = false) private boolean completed;
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
    public LocalDate getLastDay() { return lastDay; } public void setLastDay(LocalDate lastDay) { this.lastDay = lastDay; }
    public boolean isCompleted() { return completed; } public void setCompleted(boolean completed) { this.completed = completed; }
}
