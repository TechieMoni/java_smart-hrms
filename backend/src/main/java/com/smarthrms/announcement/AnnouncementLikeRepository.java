package com.smarthrms.announcement;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnouncementLikeRepository extends JpaRepository<AnnouncementLike, String> {
    java.util.Optional<AnnouncementLike> findByAnnouncementIdAndUserId(String announcementId, String userId); long countByAnnouncementId(String announcementId);
}
