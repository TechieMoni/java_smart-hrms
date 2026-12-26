package com.smarthrms.asset;

import jakarta.persistence.*;

@Entity
@Table(name = "assets")
public class Asset {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 40) private String type;
    @Column(nullable = false, length = 160) private String name;
    @Column(name = "serial_no", length = 80) private String serialNo;
    @Column(nullable = false, length = 20) private String status = "Available";
    @Column(name = "assigned_to", length = 36) private String assignedTo;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getSerialNo() { return serialNo; } public void setSerialNo(String serialNo) { this.serialNo = serialNo; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getAssignedTo() { return assignedTo; } public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }
}
