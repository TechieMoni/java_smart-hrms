package com.smarthrms.leave;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, String> {
    java.util.List<LeaveType> findByCompanyId(String companyId); java.util.Optional<LeaveType> findByCompanyIdAndNameIgnoreCase(String companyId, String name);
}
