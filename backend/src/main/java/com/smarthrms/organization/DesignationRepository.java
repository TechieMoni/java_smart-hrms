package com.smarthrms.organization;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DesignationRepository extends JpaRepository<Designation, String> {
    java.util.List<Designation> findByCompanyIdOrderByNameAsc(String companyId); java.util.Optional<Designation> findByCompanyIdAndNameIgnoreCase(String companyId, String name);
}
