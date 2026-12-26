package com.smarthrms.report;

import jakarta.persistence.*;

@Entity
@Table(name = "report_schedules")
public class ReportSchedule {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "report_key", nullable = false, length = 40) private String reportKey;
    @Column(nullable = false, length = 20) private String cadence;
    @Column(name = "created_by", length = 36) private String createdBy;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getReportKey() { return reportKey; } public void setReportKey(String reportKey) { this.reportKey = reportKey; }
    public String getCadence() { return cadence; } public void setCadence(String cadence) { this.cadence = cadence; }
    public String getCreatedBy() { return createdBy; } public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
