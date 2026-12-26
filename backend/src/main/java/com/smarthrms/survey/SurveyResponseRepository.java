package com.smarthrms.survey;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyResponseRepository extends JpaRepository<SurveyResponse, String> {
    java.util.Optional<SurveyResponse> findBySurveyIdAndUserId(String surveyId, String userId); java.util.List<SurveyResponse> findBySurveyId(String surveyId);
}
