package com.smarthrms.timesheet;

import jakarta.persistence.*;

@Entity
@Table(name = "projects", uniqueConstraints = @UniqueConstraint(columnNames = {"company_id", "code"}))
public class Project {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 40) private String code;
    @Column(nullable = false, length = 160) private String name;
    @Column(nullable = false) private boolean billable = true;
    @Column(nullable = false) private boolean active = true;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getCode() { return code; } public void setCode(String code) { this.code = code; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public boolean isBillable() { return billable; } public void setBillable(boolean billable) { this.billable = billable; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }
}
