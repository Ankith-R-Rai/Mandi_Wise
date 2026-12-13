package com.mandiwise.admin.dto;

import java.time.Instant;
import java.util.UUID;

public class AuditLogDto {

    private UUID id;
    private String actorEmail;
    private String actionType;
    private String targetEntity;
    private String targetId;
    private String summary;
    private Instant createdAt;

    public AuditLogDto() {}

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getActorEmail() { return actorEmail; }
    public void setActorEmail(String actorEmail) { this.actorEmail = actorEmail; }

    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }

    public String getTargetEntity() { return targetEntity; }
    public void setTargetEntity(String targetEntity) { this.targetEntity = targetEntity; }

    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
