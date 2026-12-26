package com.smarthrms.timesheet;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "timesheets", uniqueConstraints = @UniqueConstraint(columnNames = {"company_id", "user_id", "week_start"}))
public class Timesheet {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "week_start", nullable = false) private LocalDate weekStart;
    @Column(nullable = false, length = 20) private String status = "Draft";
    @Column(length = 500) private String reason;
    @Column(name = "decided_by", length = 36) private String decidedBy;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public LocalDate getWeekStart() { return weekStart; } public void setWeekStart(LocalDate weekStart) { this.weekStart = weekStart; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
    public String getDecidedBy() { return decidedBy; } public void setDecidedBy(String decidedBy) { this.decidedBy = decidedBy; }
}
