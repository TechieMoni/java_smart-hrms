package com.smarthrms.recruitment;

import jakarta.persistence.*;

@Entity
@Table(name = "job_openings")
public class JobOpening {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 160) private String title;
    @Column(length = 120) private String dept;
    @Column(length = 120) private String location;
    @Column(nullable = false) private int openings = 1;
    @Column(nullable = false, length = 20) private String status = "Open";
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getDept() { return dept; } public void setDept(String dept) { this.dept = dept; }
    public String getLocation() { return location; } public void setLocation(String location) { this.location = location; }
    public int getOpenings() { return openings; } public void setOpenings(int openings) { this.openings = openings; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
}
