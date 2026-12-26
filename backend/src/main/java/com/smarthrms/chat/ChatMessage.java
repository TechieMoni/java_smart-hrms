package com.smarthrms.chat;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id @Column(length = 36) private String id;
    @Column(name = "conversation_id", nullable = false, length = 36) private String conversationId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "sender_id", nullable = false, length = 36) private String senderId;
    @Column(length = 2000) private String text;
    @Column(name = "attachment_id", length = 36) private String attachmentId;
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getConversationId() { return conversationId; } public void setConversationId(String conversationId) { this.conversationId = conversationId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getSenderId() { return senderId; } public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getText() { return text; } public void setText(String text) { this.text = text; }
    public String getAttachmentId() { return attachmentId; } public void setAttachmentId(String attachmentId) { this.attachmentId = attachmentId; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
