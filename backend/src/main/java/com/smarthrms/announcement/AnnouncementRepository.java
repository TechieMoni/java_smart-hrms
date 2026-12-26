package com.smarthrms.announcement;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AnnouncementRepository extends JpaRepository<Announcement, String> {
    java.util.List<Announcement> findByCompanyIdOrderByPinnedDescAtDesc(String companyId);
}
