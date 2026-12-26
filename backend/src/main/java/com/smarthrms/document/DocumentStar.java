package com.smarthrms.document;

import jakarta.persistence.*;

@Entity
@Table(name = "document_stars", uniqueConstraints = @UniqueConstraint(columnNames = {"document_id", "user_id"}))
public class DocumentStar {
    @Id @Column(length = 36) private String id;
    @Column(name = "document_id", nullable = false, length = 36) private String documentId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getDocumentId() { return documentId; } public void setDocumentId(String documentId) { this.documentId = documentId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
}
