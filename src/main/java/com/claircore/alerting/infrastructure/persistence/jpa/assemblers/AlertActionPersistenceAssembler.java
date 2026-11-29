package com.claircore.alerting.infrastructure.persistence.jpa.assemblers;

import com.claircore.alerting.domain.model.aggregates.AlertAction;
import com.claircore.alerting.infrastructure.persistence.jpa.entities.AlertActionPersistenceEntity;

public final class AlertActionPersistenceAssembler {

    private AlertActionPersistenceAssembler() {
    }

    public static AlertAction toDomainFromPersistence(AlertActionPersistenceEntity entity) {
        if (entity == null) return null;
        return AlertAction.reconstitute(
                entity.getId(),
                entity.getAlertId(),
                entity.getUserId(),
                entity.getSecondsSinceEmitted(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    public static AlertActionPersistenceEntity toPersistenceFromDomain(AlertAction action) {
        if (action == null) return null;
        var entity = new AlertActionPersistenceEntity();
        entity.setId(action.getId());
        entity.setAlertId(action.getAlertId());
        entity.setUserId(action.getUserId());
        entity.setSecondsSinceEmitted(action.getSecondsSinceEmitted());
        // Null timestamps are what mark the entity as new (see AuditableAbstractPersistenceEntity).
        entity.setCreatedAt(action.getCreatedAt());
        entity.setUpdatedAt(action.getUpdatedAt());
        return entity;
    }
}
