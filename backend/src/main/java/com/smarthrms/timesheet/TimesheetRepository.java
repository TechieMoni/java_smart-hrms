package com.smarthrms.timesheet;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TimesheetRepository extends JpaRepository<Timesheet, String> {
    java.util.Optional<Timesheet> findByCompanyIdAndUserIdAndWeekStart(String companyId, String userId, java.time.LocalDate weekStart); java.util.List<Timesheet> findByCompanyIdAndStatus(String companyId, String status); java.util.List<Timesheet> findByCompanyIdAndWeekStart(String companyId, java.time.LocalDate weekStart);
}
