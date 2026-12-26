package com.smarthrms.meeting;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "meetings")
public class Meeting {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 200) private String title;
    @Column(name = "starts_at", nullable = false) private Instant startsAt;
    @Column(name = "ends_at") private Instant endsAt;
    @Column(length = 200) private String location;
    @Column(length = 1000) private String agenda;
    @Column(nullable = false, length = 20) private String status = "Scheduled";
    @Column(name = "created_by", length = 36) private String createdBy;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public Instant getStartsAt() { return startsAt; } public void setStartsAt(Instant startsAt) { this.startsAt = startsAt; }
    public Instant getEndsAt() { return endsAt; } public void setEndsAt(Instant endsAt) { this.endsAt = endsAt; }
    public String getLocation() { return location; } public void setLocation(String location) { this.location = location; }
    public String getAgenda() { return agenda; } public void setAgenda(String agenda) { this.agenda = agenda; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getCreatedBy() { return createdBy; } public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
