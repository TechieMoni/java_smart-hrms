package com.smarthrms.attendance;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, String> {
    java.util.Optional<AttendanceRecord> findByCompanyIdAndUserIdAndWorkDate(String companyId, String userId, java.time.LocalDate workDate); java.util.List<AttendanceRecord> findByCompanyIdAndUserIdAndWorkDateBetween(String companyId, String userId, java.time.LocalDate from, java.time.LocalDate to); java.util.List<AttendanceRecord> findByCompanyIdAndWorkDate(String companyId, java.time.LocalDate workDate);
}
