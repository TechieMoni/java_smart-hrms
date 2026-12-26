package com.smarthrms.employee;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OffboardingTaskRepository extends JpaRepository<OffboardingTask, String> {
    java.util.List<OffboardingTask> findByUserIdOrderByTaskIndexAsc(String userId); void deleteByUserId(String userId);
}
