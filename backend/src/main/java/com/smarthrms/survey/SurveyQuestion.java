package com.smarthrms.survey;

import jakarta.persistence.*;

@Entity
@Table(name = "survey_questions")
public class SurveyQuestion {
    @Id @Column(length = 36) private String id;
    @Column(name = "survey_id", nullable = false, length = 36) private String surveyId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(nullable = false, length = 500) private String text;
    @Column(nullable = false, length = 20) private String type;
    @Column(name = "sort_order") private int sortOrder;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getSurveyId() { return surveyId; } public void setSurveyId(String surveyId) { this.surveyId = surveyId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getText() { return text; } public void setText(String text) { this.text = text; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
    public int getSortOrder() { return sortOrder; } public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
}
