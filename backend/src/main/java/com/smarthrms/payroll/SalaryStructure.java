package com.smarthrms.payroll;

import jakarta.persistence.*;

@Entity
@Table(name = "salary_structures")
public class SalaryStructure {
    @Id @Column(name = "user_id", length = 36) private String userId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false) private int basic;
    @Column(nullable = false) private int hra;
    @Column(nullable = false) private int other;
    @Column(nullable = false) private int tds;
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public int getBasic() { return basic; } public void setBasic(int basic) { this.basic = basic; }
    public int getHra() { return hra; } public void setHra(int hra) { this.hra = hra; }
    public int getOther() { return other; } public void setOther(int other) { this.other = other; }
    public int getTds() { return tds; } public void setTds(int tds) { this.tds = tds; }
}
