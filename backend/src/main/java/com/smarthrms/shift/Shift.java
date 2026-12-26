package com.smarthrms.shift;

import jakarta.persistence.*;

@Entity
@Table(name = "shifts", uniqueConstraints = @UniqueConstraint(columnNames = {"company_id", "name"}))
public class Shift {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 80) private String name;
    @Column(name = "start_time", nullable = false, length = 5) private String startTime;
    @Column(name = "end_time", nullable = false, length = 5) private String endTime;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getStartTime() { return startTime; } public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; } public void setEndTime(String endTime) { this.endTime = endTime; }
}
