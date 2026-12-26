package com.smarthrms.attendance;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRegularizationRepository extends JpaRepository<AttendanceRegularization, String> {
    java.util.List<AttendanceRegularization> findByCompanyIdAndUserIdOrderByWorkDateDesc(String companyId, String userId); java.util.List<AttendanceRegularization> findByCompanyIdAndStatus(String companyId, String status); java.util.Optional<AttendanceRegularization> findFirstByCompanyIdAndUserIdAndWorkDateAndStatusNot(String companyId, String userId, java.time.LocalDate workDate, String status);
}
