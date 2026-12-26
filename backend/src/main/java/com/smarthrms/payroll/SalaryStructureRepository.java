package com.smarthrms.payroll;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SalaryStructureRepository extends JpaRepository<SalaryStructure, String> {
    java.util.List<SalaryStructure> findByCompanyId(String companyId);
}
