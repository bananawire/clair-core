package com.claircore.alerting.infrastructure.persistence.jpa.entities;

import com.claircore.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.UUID;

/** Storage shape of {@code AlertAction}; alert_id is unique, so each alert has at most one action. */
@Entity
@Table(name = "alert_actions")
public class AlertActionPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "alert_id", nullable = false, unique = true)
    private UUID alertId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "seconds_since_emitted", nullable = false)
    private long secondsSinceEmitted;

    public AlertActionPersistenceEntity() {
        // JPA, and the persistence assembler
    }

    public UUID getAlertId() { return alertId; }
    public void setAlertId(UUID alertId) { this.alertId = alertId; }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public long getSecondsSinceEmitted() { return secondsSinceEmitted; }
    public void setSecondsSinceEmitted(long secondsSinceEmitted) { this.secondsSinceEmitted = secondsSinceEmitted; }
}
