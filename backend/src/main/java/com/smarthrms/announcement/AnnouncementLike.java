package com.smarthrms.announcement;

import jakarta.persistence.*;

@Entity
@Table(name = "announcement_likes", uniqueConstraints = @UniqueConstraint(columnNames = {"announcement_id", "user_id"}))
public class AnnouncementLike {
    @Id @Column(length = 36) private String id;
    @Column(name = "announcement_id", nullable = false, length = 36) private String announcementId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getAnnouncementId() { return announcementId; } public void setAnnouncementId(String announcementId) { this.announcementId = announcementId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
}
