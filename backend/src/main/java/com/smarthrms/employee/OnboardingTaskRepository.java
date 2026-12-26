package com.smarthrms.employee;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OnboardingTaskRepository extends JpaRepository<OnboardingTask, String> {
    java.util.List<OnboardingTask> findByUserIdOrderByTaskIndexAsc(String userId); void deleteByUserId(String userId);
}
