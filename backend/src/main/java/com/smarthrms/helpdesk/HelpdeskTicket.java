package com.smarthrms.helpdesk;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "helpdesk_tickets")
public class HelpdeskTicket {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 200) private String title;
    @Column(nullable = false, length = 2000) private String body;
    @Column(nullable = false, length = 40) private String category = "General";
    @Column(nullable = false, length = 20) private String status = "Open";
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getBody() { return body; } public void setBody(String body) { this.body = body; }
    public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
