package com.smarthrms.document;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentStarRepository extends JpaRepository<DocumentStar, String> {
    java.util.Optional<DocumentStar> findByDocumentIdAndUserId(String documentId, String userId); java.util.List<DocumentStar> findByUserId(String userId);
}
