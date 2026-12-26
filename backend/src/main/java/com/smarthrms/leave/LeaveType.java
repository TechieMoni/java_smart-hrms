package com.smarthrms.leave;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "leave_types", uniqueConstraints = @UniqueConstraint(columnNames = {"company_id", "name"}))
public class LeaveType {
    @Id
    @Column(length = 36)
    private String id;
    @Column(name = "company_id", nullable = false, length = 36)
    private String companyId;
    @Column(nullable = false, length = 40)
    private String name;
    @Column(nullable = false)
    private int quota;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getQuota() { return quota; }
    public void setQuota(int quota) { this.quota = quota; }
}
