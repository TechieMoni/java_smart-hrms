package com.smarthrms.recruitment;

import org.springframework.data.jpa.repository.JpaRepository;

public interface JobOpeningRepository extends JpaRepository<JobOpening, String> {
    java.util.List<JobOpening> findByCompanyIdOrderByTitleAsc(String companyId);
}
