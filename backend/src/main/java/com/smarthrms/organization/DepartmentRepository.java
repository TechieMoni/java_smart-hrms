package com.smarthrms.organization;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, String> {
    java.util.List<Department> findByCompanyIdOrderByNameAsc(String companyId); java.util.Optional<Department> findByCompanyIdAndNameIgnoreCase(String companyId, String name);
}
