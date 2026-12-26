package com.smarthrms.performance;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PerformanceReviewRepository extends JpaRepository<PerformanceReview, String> {
    java.util.Optional<PerformanceReview> findByUserIdAndPeriod(String userId, String period); java.util.List<PerformanceReview> findByCompanyId(String companyId);
}
