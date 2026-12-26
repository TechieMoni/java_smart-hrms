package com.smarthrms.survey;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "survey_responses", uniqueConstraints = @UniqueConstraint(columnNames = {"survey_id", "user_id"}))
public class SurveyResponse {
    @Id @Column(length = 36) private String id;
    @Column(name = "survey_id", nullable = false, length = 36) private String surveyId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false) private Instant at;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getSurveyId() { return surveyId; } public void setSurveyId(String surveyId) { this.surveyId = surveyId; }
    public String getUserId() { return userId; } public void setUserId(String userId) { this.userId = userId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public Instant getAt() { return at; } public void setAt(Instant at) { this.at = at; }
}
