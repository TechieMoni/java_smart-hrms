package com.smarthrms.survey;

import jakarta.persistence.*;

@Entity
@Table(name = "surveys")
public class Survey {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 200) private String title;
    @Column(nullable = false) private boolean anonymous;
    @Column(nullable = false, length = 20) private String status = "Open";
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public boolean isAnonymous() { return anonymous; } public void setAnonymous(boolean anonymous) { this.anonymous = anonymous; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
}
