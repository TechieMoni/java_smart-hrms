package com.smarthrms.audit;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, String> {
    java.util.List<AuditLog> findByCompanyIdOrderByAtDesc(String companyId);
}
