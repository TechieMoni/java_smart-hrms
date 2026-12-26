package com.smarthrms.report;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportScheduleRepository extends JpaRepository<ReportSchedule, String> {
    java.util.List<ReportSchedule> findByCompanyId(String companyId);
}
