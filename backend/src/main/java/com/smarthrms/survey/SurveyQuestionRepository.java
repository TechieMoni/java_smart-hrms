package com.smarthrms.survey;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyQuestionRepository extends JpaRepository<SurveyQuestion, String> {
    java.util.List<SurveyQuestion> findBySurveyIdOrderBySortOrderAsc(String surveyId);
}
