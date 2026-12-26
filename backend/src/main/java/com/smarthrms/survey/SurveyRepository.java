package com.smarthrms.survey;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SurveyRepository extends JpaRepository<Survey, String> {
    java.util.List<Survey> findByCompanyId(String companyId);
}
