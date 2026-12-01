package com.laundrylink.bl.model;

import java.time.LocalDateTime;

/** Pure fabrication that records who changed which business record. */
public class AuditLog implements IdentifiedEntity {
    private int id; private String action; private String entityType; private int entityId;
    private LocalDateTime timestamp; private String details; private User performedBy;
    private Integer actorId; private String actorRole;
    public AuditLog(int id, String action, String entityType, int entityId, LocalDateTime timestamp, String details, User performedBy) {
        this.id=id; this.action=action; this.entityType=entityType; this.entityId=entityId;
        this.timestamp=timestamp; this.details=details; this.performedBy=performedBy;
        this.actorId=performedBy == null ? null : performedBy.getId(); this.actorRole=performedBy == null ? null : performedBy.getRole().name();
    }
    @Override public int getId() { return id; }
    @Override public void setId(int id) { this.id=id; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action=action; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType=entityType; }
    public int getEntityId() { return entityId; }
    public void setEntityId(int entityId) { this.entityId=entityId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp=timestamp; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details=details; }
    public User getPerformedBy() { return performedBy; }
    public void setPerformedBy(User performedBy) { this.performedBy=performedBy; }
    public Integer getActorId() { return performedBy == null ? actorId : performedBy.getId(); }
    public void setActorId(Integer actorId) { this.actorId=actorId; }
    public String getActorRole() { return performedBy == null ? actorRole : performedBy.getRole().name(); }
    public void setActorRole(String actorRole) { this.actorRole=actorRole; }
}
