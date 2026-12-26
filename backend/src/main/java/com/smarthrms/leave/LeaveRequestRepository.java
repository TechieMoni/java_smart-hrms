package com.smarthrms.leave;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, String> {
    java.util.List<LeaveRequest> findByCompanyIdAndUserIdOrderByFromDateDesc(String companyId, String userId); java.util.List<LeaveRequest> findByCompanyIdAndStatus(String companyId, String status); java.util.List<LeaveRequest> findByCompanyIdAndFromDateLessThanEqualAndToDateGreaterThanEqual(String companyId, java.time.LocalDate to, java.time.LocalDate from);
}
