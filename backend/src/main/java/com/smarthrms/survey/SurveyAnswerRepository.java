package com.smarthrms.survey;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyAnswerRepository extends JpaRepository<SurveyAnswer, String> {
    java.util.List<SurveyAnswer> findByResponseId(String responseId); java.util.List<SurveyAnswer> findByQuestionId(String questionId);
}
