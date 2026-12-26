package com.smarthrms.timesheet;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, String> {
    java.util.List<Project> findByCompanyIdOrderByNameAsc(String companyId);
}
