package com.smarthrms.declaration;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TaxDeclarationRepository extends JpaRepository<TaxDeclaration, String> {
    java.util.Optional<TaxDeclaration> findByUserIdAndFy(String userId, String fy); java.util.List<TaxDeclaration> findByCompanyIdAndStatus(String companyId, String status); java.util.List<TaxDeclaration> findByCompanyId(String companyId);
}
