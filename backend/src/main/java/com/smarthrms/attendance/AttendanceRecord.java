package com.smarthrms.attendance;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "attendance_records", uniqueConstraints = @UniqueConstraint(columnNames = {"company_id", "user_id", "work_date"}))
public class AttendanceRecord {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "work_date", nullable = false) private LocalDate workDate;
    @Column(name = "punch_in", length = 5) private String punchIn;
    @Column(name = "punch_out", length = 5) private String punchOut;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public LocalDate getWorkDate() { return workDate; } public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
    public String getPunchIn() { return punchIn; } public void setPunchIn(String punchIn) { this.punchIn = punchIn; }
    public String getPunchOut() { return punchOut; } public void setPunchOut(String punchOut) { this.punchOut = punchOut; }
}
