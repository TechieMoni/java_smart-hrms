package com.smarthrms.document;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentFileRepository extends JpaRepository<DocumentFile, String> {
    java.util.List<DocumentFile> findByCompanyIdOrderByAtDesc(String companyId);
}
