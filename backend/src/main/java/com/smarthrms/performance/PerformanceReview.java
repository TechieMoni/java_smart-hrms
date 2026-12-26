package com.smarthrms.performance;

import jakarta.persistence.*;

@Entity
@Table(name = "performance_reviews", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "period"}))
public class PerformanceReview {
    @Id @Column(length = 36) private String id;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(nullable = false, length = 20) private String period;
    @Column(nullable = false) private int rating;
    @Column(name = "review_comment", length = 2000) private String comment;
    @Column(name = "reviewer_id", length = 36) private String reviewerId;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getPeriod() { return period; } public void setPeriod(String period) { this.period = period; }
    public int getRating() { return rating; } public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; } public void setComment(String comment) { this.comment = comment; }
    public String getReviewerId() { return reviewerId; } public void setReviewerId(String reviewerId) { this.reviewerId = reviewerId; }
}
