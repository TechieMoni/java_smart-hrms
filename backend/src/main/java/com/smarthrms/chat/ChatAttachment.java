package com.smarthrms.chat;

import jakarta.persistence.*;

@Entity
@Table(name = "chat_attachments")
public class ChatAttachment {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "conversation_id", nullable = false, length = 36) private String conversationId;
    @Column(nullable = false, length = 260) private String name;
    @Column(name = "content_type", length = 120) private String contentType;
    @Column(name = "size_bytes") private long sizeBytes;
    @Column(name = "storage_path", nullable = false, length = 500) private String storagePath;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getConversationId() { return conversationId; } public void setConversationId(String conversationId) { this.conversationId = conversationId; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getContentType() { return contentType; } public void setContentType(String contentType) { this.contentType = contentType; }
    public long getSizeBytes() { return sizeBytes; } public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }
    public String getStoragePath() { return storagePath; } public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
}
