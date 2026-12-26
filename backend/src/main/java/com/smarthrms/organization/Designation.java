package com.smarthrms.organization;

import jakarta.persistence.*;

@Entity
@Table(name = "designations", uniqueConstraints = @UniqueConstraint(columnNames = {"company_id", "name"}))
public class Designation {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 120) private String name;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
}
