package com.smarthrms.payroll;

import jakarta.persistence.*;

@Entity
@Table(name = "payroll_adjustments", uniqueConstraints = @UniqueConstraint(columnNames = {"company_id", "pay_month", "user_id"}))
public class PayrollAdjustment {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "pay_month", nullable = false, length = 7) private String month;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    private int bonus; private int ded;
    @Column(length = 300) private String note;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getMonth() { return month; } public void setMonth(String month) { this.month = month; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public int getBonus() { return bonus; } public void setBonus(int bonus) { this.bonus = bonus; }
    public int getDed() { return ded; } public void setDed(int ded) { this.ded = ded; }
    public String getNote() { return note; } public void setNote(String note) { this.note = note; }
}
