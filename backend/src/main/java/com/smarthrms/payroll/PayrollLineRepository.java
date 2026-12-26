package com.smarthrms.payroll;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollLineRepository extends JpaRepository<PayrollLine, String> {
    java.util.List<PayrollLine> findByRunId(String runId); java.util.List<PayrollLine> findByCompanyIdAndUserId(String companyId, String userId); void deleteByRunId(String runId);
}
