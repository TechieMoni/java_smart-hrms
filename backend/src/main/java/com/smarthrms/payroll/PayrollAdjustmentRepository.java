package com.smarthrms.payroll;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PayrollAdjustmentRepository extends JpaRepository<PayrollAdjustment, String> {
    java.util.Optional<PayrollAdjustment> findByCompanyIdAndMonthAndUserId(String companyId, String month, String userId); java.util.List<PayrollAdjustment> findByCompanyIdAndMonth(String companyId, String month);
}
