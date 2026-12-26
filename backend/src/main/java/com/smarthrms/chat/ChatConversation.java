package com.smarthrms.chat;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "chat_conversations")
public class ChatConversation {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 20) private String kind;
    @Column(length = 160) private String name;
    @Column(name = "created_by", length = 36) private String createdBy;
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getKind() { return kind; } public void setKind(String kind) { this.kind = kind; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getCreatedBy() { return createdBy; } public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
