package com.smarthrms.training;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainingCourseRepository extends JpaRepository<TrainingCourse, String> {
    java.util.List<TrainingCourse> findByCompanyIdOrderByTitleAsc(String companyId);
}
