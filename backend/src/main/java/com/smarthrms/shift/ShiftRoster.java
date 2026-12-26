package com.smarthrms.shift;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "shift_roster", uniqueConstraints = @UniqueConstraint(columnNames = {"company_id", "user_id", "work_date"}))
public class ShiftRoster {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "work_date", nullable = false) private LocalDate workDate;
    @Column(name = "shift_id", length = 36) private String shiftId;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public LocalDate getWorkDate() { return workDate; } public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
    public String getShiftId() { return shiftId; } public void setShiftId(String shiftId) { this.shiftId = shiftId; }
}
