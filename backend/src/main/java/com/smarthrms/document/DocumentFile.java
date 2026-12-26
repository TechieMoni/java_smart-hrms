package com.smarthrms.document;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "documents")
public class DocumentFile {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "owner_id", length = 36) private String ownerId;
    @Column(nullable = false, length = 40) private String folder;
    @Column(nullable = false, length = 260) private String name;
    @Column(name = "content_type", length = 120) private String contentType;
    @Column(name = "size_bytes") private long sizeBytes;
    @Column(name = "storage_path", nullable = false, length = 500) private String storagePath;
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getOwnerId() { return ownerId; } public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public String getFolder() { return folder; } public void setFolder(String folder) { this.folder = folder; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getContentType() { return contentType; } public void setContentType(String contentType) { this.contentType = contentType; }
    public long getSizeBytes() { return sizeBytes; } public void setSizeBytes(long sizeBytes) { this.sizeBytes = sizeBytes; }
    public String getStoragePath() { return storagePath; } public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
