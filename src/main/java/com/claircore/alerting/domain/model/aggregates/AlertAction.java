package com.claircore.alerting.domain.model.aggregates;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

/**
 * The account confirmed it followed the recommendation of an alert ("Ya lo hice"). One action per
 * alert: it is the numerator of measure M-01 and the source of M-11 (time to act).
 */
public class AlertAction {

    private final UUID id;
    private final UUID alertId;
    private final UUID userId;
    private final long secondsSinceEmitted;
    private final Instant createdAt;
    private final Instant updatedAt;

    private AlertAction(UUID id, UUID alertId, UUID userId, long secondsSinceEmitted,
                        Instant createdAt, Instant updatedAt) {
        if (id == null || alertId == null || userId == null) {
            throw new IllegalArgumentException("Id, alert and user are required");
        }
        if (secondsSinceEmitted < 0) {
            throw new IllegalArgumentException("Seconds since emitted must not be negative");
        }
        this.id = id;
        this.alertId = alertId;
        this.userId = userId;
        this.secondsSinceEmitted = secondsSinceEmitted;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static AlertAction record(UUID alertId, UUID userId, Instant alertOccurredAt, Instant now) {
        long seconds = Math.max(0, Duration.between(alertOccurredAt, now).getSeconds());
        return new AlertAction(UUID.randomUUID(), alertId, userId, seconds, null, null);
    }

    public static AlertAction reconstitute(UUID id, UUID alertId, UUID userId, long secondsSinceEmitted,
                                           Instant createdAt, Instant updatedAt) {
        return new AlertAction(id, alertId, userId, secondsSinceEmitted, createdAt, updatedAt);
    }

    public UUID getId() { return id; }
    public UUID getAlertId() { return alertId; }
    public UUID getUserId() { return userId; }
    public long getSecondsSinceEmitted() { return secondsSinceEmitted; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
