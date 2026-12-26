package com.smarthrms.asset;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends JpaRepository<Asset, String> {
    java.util.List<Asset> findByCompanyIdOrderByNameAsc(String companyId); java.util.List<Asset> findByCompanyIdAndAssignedTo(String companyId, String assignedTo); long countByCompanyIdAndAssignedToAndStatus(String companyId, String assignedTo, String status);
}
