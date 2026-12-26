package com.smarthrms.report;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportSnapshotRepository extends JpaRepository<ReportSnapshot, String> {
    java.util.List<ReportSnapshot> findByCompanyIdOrderByAtDesc(String companyId);
}
