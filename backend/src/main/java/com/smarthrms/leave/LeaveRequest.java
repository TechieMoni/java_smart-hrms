package com.smarthrms.leave;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "leave_requests")
public class LeaveRequest {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 40) private String type;
    @Column(name = "from_date", nullable = false) private LocalDate fromDate;
    @Column(name = "to_date", nullable = false) private LocalDate toDate;
    @Column(nullable = false) private double days;
    @Column(name = "half_day", length = 20) private String halfDay;
    @Column(nullable = false, length = 500) private String reason;
    @Column(nullable = false, length = 20) private String status = "Pending";
    @Column(name = "decided_by", length = 36) private String decidedBy;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
    public LocalDate getFromDate() { return fromDate; } public void setFromDate(LocalDate fromDate) { this.fromDate = fromDate; }
    public LocalDate getToDate() { return toDate; } public void setToDate(LocalDate toDate) { this.toDate = toDate; }
    public double getDays() { return days; } public void setDays(double days) { this.days = days; }
    public String getHalfDay() { return halfDay; } public void setHalfDay(String halfDay) { this.halfDay = halfDay; }
    public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getDecidedBy() { return decidedBy; } public void setDecidedBy(String decidedBy) { this.decidedBy = decidedBy; }
}
