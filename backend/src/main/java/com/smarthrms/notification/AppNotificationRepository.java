package com.smarthrms.notification;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AppNotificationRepository extends JpaRepository<AppNotification, String> {
    java.util.List<AppNotification> findByUserIdOrderByAtDesc(String userId); long countByUserIdAndReadFlagFalse(String userId); void deleteByUserId(String userId);
}
