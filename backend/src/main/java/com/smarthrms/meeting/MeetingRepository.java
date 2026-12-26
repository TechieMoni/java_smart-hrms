package com.smarthrms.meeting;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingRepository extends JpaRepository<Meeting, String> {
    java.util.List<Meeting> findByCompanyIdOrderByStartsAtAsc(String companyId);
}
