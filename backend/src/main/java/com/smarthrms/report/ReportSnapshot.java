package com.smarthrms.report;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "report_snapshots")
public class ReportSnapshot {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "report_key", nullable = false, length = 40) private String reportKey;
    @Column(length = 7) private String month;
    @Lob @Column(name = "csv_text") private String csvText;
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getReportKey() { return reportKey; } public void setReportKey(String reportKey) { this.reportKey = reportKey; }
    public String getMonth() { return month; } public void setMonth(String month) { this.month = month; }
    public String getCsvText() { return csvText; } public void setCsvText(String csvText) { this.csvText = csvText; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
