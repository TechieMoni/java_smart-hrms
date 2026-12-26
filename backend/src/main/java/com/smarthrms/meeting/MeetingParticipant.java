package com.smarthrms.meeting;

import jakarta.persistence.*;

@Entity
@Table(name = "meeting_participants", uniqueConstraints = @UniqueConstraint(columnNames = {"meeting_id", "user_id"}))
public class MeetingParticipant {
    @Id @Column(length = 36) private String id;
    @Column(name = "meeting_id", nullable = false, length = 36) private String meetingId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false) private boolean joined;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getMeetingId() { return meetingId; } public void setMeetingId(String meetingId) { this.meetingId = meetingId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public boolean isJoined() { return joined; } public void setJoined(boolean joined) { this.joined = joined; }
}
