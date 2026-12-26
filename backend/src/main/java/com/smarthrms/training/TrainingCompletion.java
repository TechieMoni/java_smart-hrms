package com.smarthrms.training;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "training_completions", uniqueConstraints = @UniqueConstraint(columnNames = {"course_id", "user_id"}))
public class TrainingCompletion {
    @Id @Column(length = 36) private String id;
    @Column(name = "course_id", nullable = false, length = 36) private String courseId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCourseId() { return courseId; } public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
