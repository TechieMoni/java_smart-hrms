package com.smarthrms.training;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingCompletionRepository extends JpaRepository<TrainingCompletion, String> {
    java.util.Optional<TrainingCompletion> findByCourseIdAndUserId(String courseId, String userId); java.util.List<TrainingCompletion> findByUserId(String userId);
    java.util.List<TrainingCompletion> findByCompanyId(String companyId);
    java.util.List<TrainingCompletion> findByCourseId(String courseId);
}
