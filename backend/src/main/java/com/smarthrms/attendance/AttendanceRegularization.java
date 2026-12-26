package com.smarthrms.attendance;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "attendance_regularizations")
public class AttendanceRegularization {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "work_date", nullable = false) private LocalDate workDate;
    @Column(nullable = false, length = 40) private String category;
    @Column(name = "punch_in", nullable = false, length = 5) private String punchIn;
    @Column(name = "punch_out", nullable = false, length = 5) private String punchOut;
    @Column(nullable = false, length = 500) private String reason;
    @Column(nullable = false, length = 20) private String status = "Pending";
    @Column(name = "decided_by", length = 36) private String decidedBy;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public LocalDate getWorkDate() { return workDate; } public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
    public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
    public String getPunchIn() { return punchIn; } public void setPunchIn(String punchIn) { this.punchIn = punchIn; }
    public String getPunchOut() { return punchOut; } public void setPunchOut(String punchOut) { this.punchOut = punchOut; }
    public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getDecidedBy() { return decidedBy; } public void setDecidedBy(String decidedBy) { this.decidedBy = decidedBy; }
}
