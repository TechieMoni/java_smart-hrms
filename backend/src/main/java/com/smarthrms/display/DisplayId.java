package com.smarthrms.display;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "display_ids", uniqueConstraints = {
        @UniqueConstraint(name = "uk_display_ids_entity", columnNames = {"entity_id"}),
        @UniqueConstraint(name = "uk_display_ids_scope_no", columnNames = {"entity_type", "scope_id", "display_no"})
})
public class DisplayId {
    @Id
    @Column(length = 36)
    private String id;
    @Column(name = "entity_type", nullable = false, length = 40)
    private String entityType;
    @Column(name = "scope_id", nullable = false, length = 36)
    private String scopeId;
    @Column(name = "entity_id", nullable = false, length = 36)
    private String entityId;
    @Column(name = "display_no", nullable = false)
    private int displayNo;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getScopeId() { return scopeId; }
    public void setScopeId(String scopeId) { this.scopeId = scopeId; }
    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }
    public int getDisplayNo() { return displayNo; }
    public void setDisplayNo(int displayNo) { this.displayNo = displayNo; }
}
