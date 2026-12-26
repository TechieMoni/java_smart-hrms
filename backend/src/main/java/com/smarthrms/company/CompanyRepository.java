package com.smarthrms.company;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, String> {
    java.util.Optional<Company> findByCodeIgnoreCase(String code); java.util.List<Company> findAllByOrderByNameAsc();
}
