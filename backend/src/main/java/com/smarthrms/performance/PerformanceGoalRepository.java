package com.smarthrms.performance;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PerformanceGoalRepository extends JpaRepository<PerformanceGoal, String> {
    java.util.List<PerformanceGoal> findByCompanyIdAndUserId(String companyId, String userId); java.util.List<PerformanceGoal> findByCompanyId(String companyId);
}
