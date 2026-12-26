package com.smarthrms.payroll;

import jakarta.persistence.*;

@Entity
@Table(name = "payroll_runs", uniqueConstraints = @UniqueConstraint(columnNames = {"company_id", "pay_month"}))
public class PayrollRun {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "pay_month", nullable = false, length = 7) private String month;
    @Column(nullable = false, length = 20) private String status = "Draft";
    @Column(name = "prepared_by", length = 36) private String preparedBy;
    @Column(name = "approved_by", length = 36) private String approvedBy;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getMonth() { return month; } public void setMonth(String month) { this.month = month; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getPreparedBy() { return preparedBy; } public void setPreparedBy(String preparedBy) { this.preparedBy = preparedBy; }
    public String getApprovedBy() { return approvedBy; } public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
}
