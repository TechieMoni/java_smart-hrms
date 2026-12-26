package com.smarthrms.notification;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications")
public class AppNotification {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 200) private String title;
    @Column(length = 1000) private String body;
    @Column(length = 40) private String kind;
    @Column(nullable = false) private boolean readFlag;
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getBody() { return body; } public void setBody(String body) { this.body = body; }
    public String getKind() { return kind; } public void setKind(String kind) { this.kind = kind; }
    public boolean isReadFlag() { return readFlag; } public void setReadFlag(boolean readFlag) { this.readFlag = readFlag; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
