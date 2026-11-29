package com.claircore.experimentation.infrastructure.persistence.jpa.assemblers;

import com.claircore.experimentation.domain.model.aggregates.Experiment;
import com.claircore.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.model.valueobjects.Variant;
import com.claircore.experimentation.infrastructure.persistence.jpa.entities.ExperimentAssignmentPersistenceEntity;
import com.claircore.experimentation.infrastructure.persistence.jpa.entities.ExperimentPersistenceEntity;

public final class ExperimentPersistenceAssembler {

    private ExperimentPersistenceAssembler() {
    }

    public static Experiment toDomainFromPersistence(ExperimentPersistenceEntity entity) {
        if (entity == null) return null;
        return new Experiment(ExperimentKey.fromCode(entity.getId()), entity.getName(), entity.isActive());
    }

    public static ExperimentAssignment toDomainFromPersistence(ExperimentAssignmentPersistenceEntity entity) {
        if (entity == null) return null;
        return ExperimentAssignment.reconstitute(
                entity.getId(),
                entity.getUserId(),
                ExperimentKey.fromCode(entity.getExperimentId()),
                Variant.valueOf(entity.getVariant()),
                entity.isExcluded(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    public static ExperimentAssignmentPersistenceEntity toPersistenceFromDomain(ExperimentAssignment assignment) {
        if (assignment == null) return null;
        var entity = new ExperimentAssignmentPersistenceEntity();
        entity.setId(assignment.getId());
        entity.setUserId(assignment.getUserId());
        entity.setExperimentId(assignment.getExperiment().code());
        entity.setVariant(assignment.getVariant().name());
        entity.setExcluded(assignment.isExcluded());
        // Null timestamps are what mark the entity as new (see AuditableAbstractPersistenceEntity).
        entity.setCreatedAt(assignment.getCreatedAt());
        entity.setUpdatedAt(assignment.getUpdatedAt());
        return entity;
    }
}
