package com.smarthrms.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @Column(length = 36)
    private String id;
    @Column(name = "company_id", length = 36)
    private String companyId;
    @Column(name = "user_id", length = 36)
    private String userId;
    @Column(length = 160)
    private String name;
    @Column(nullable = false, length = 160)
    private String action;
    @Column(length = 500)
    private String detail;
    @Column(nullable = false)
    private Instant at;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
    public Instant getAt() { return at; }
    public void setAt(Instant at) { this.at = at; }
}
