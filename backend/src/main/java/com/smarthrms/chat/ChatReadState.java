package com.smarthrms.chat;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "chat_read_state", uniqueConstraints = @UniqueConstraint(columnNames = {"conversation_id", "user_id"}))
public class ChatReadState {
    @Id @Column(length = 36) private String id;
    @Column(name = "conversation_id", nullable = false, length = 36) private String conversationId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "last_read_at") private Instant lastReadAt;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getConversationId() { return conversationId; } public void setConversationId(String conversationId) { this.conversationId = conversationId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public Instant getLastReadAt() { return lastReadAt; } public void setLastReadAt(Instant lastReadAt) { this.lastReadAt = lastReadAt; }
}
