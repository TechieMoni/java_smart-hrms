package com.smarthrms.payroll;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollRunRepository extends JpaRepository<PayrollRun, String> {
    java.util.Optional<PayrollRun> findByCompanyIdAndMonth(String companyId, String month); java.util.List<PayrollRun> findByCompanyIdOrderByMonthDesc(String companyId);
}
