package com.smarthrms.announcement;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "announcements")
public class Announcement {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 200) private String title;
    @Column(nullable = false, length = 4000) private String body;
    @Column(nullable = false, length = 40) private String kind = "General";
    @Column(nullable = false) private boolean pinned;
    @Column(name = "author_id", length = 36) private String authorId;
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getBody() { return body; } public void setBody(String body) { this.body = body; }
    public String getKind() { return kind; } public void setKind(String kind) { this.kind = kind; }
    public boolean isPinned() { return pinned; } public void setPinned(boolean pinned) { this.pinned = pinned; }
    public String getAuthorId() { return authorId; } public void setAuthorId(String authorId) { this.authorId = authorId; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
