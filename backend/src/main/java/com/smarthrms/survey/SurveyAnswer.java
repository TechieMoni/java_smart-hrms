package com.smarthrms.survey;

import jakarta.persistence.*;

@Entity
@Table(name = "survey_answers")
public class SurveyAnswer {
    @Id @Column(length = 36) private String id;
    @Column(name = "response_id", nullable = false, length = 36) private String responseId;
    @Column(name = "question_id", nullable = false, length = 36) private String questionId;
    @Column(name = "company_id", nullable = false, length = 36) private String companyId;
    @Column(name = "answer_value", length = 2000) private String value;
    public String getId() { return id; } public void setId(String id) { this.id = id; }
    public String getResponseId() { return responseId; } public void setResponseId(String responseId) { this.responseId = responseId; }
    public String getQuestionId() { return questionId; } public void setQuestionId(String questionId) { this.questionId = questionId; }
    public String getCompanyId() { return companyId; } public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getValue() { return value; } public void setValue(String value) { this.value = value; }
}
