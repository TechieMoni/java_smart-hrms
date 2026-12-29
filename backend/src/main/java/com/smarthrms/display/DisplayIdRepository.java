package com.smarthrms.display;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DisplayIdRepository extends JpaRepository<DisplayId, String> {
    Optional<DisplayId> findByEntityId(String entityId);

    Optional<DisplayId> findByEntityTypeAndScopeIdAndDisplayNo(String entityType, String scopeId, int displayNo);

    @Query("select coalesce(max(d.displayNo), 0) from DisplayId d where d.entityType = :type and d.scopeId = :scope")
    int maxNo(@Param("type") String type, @Param("scope") String scope);
}
