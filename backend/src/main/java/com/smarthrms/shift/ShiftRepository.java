package com.smarthrms.shift;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ShiftRepository extends JpaRepository<Shift, String> {
    java.util.List<Shift> findByCompanyIdOrderByNameAsc(String companyId);
}
