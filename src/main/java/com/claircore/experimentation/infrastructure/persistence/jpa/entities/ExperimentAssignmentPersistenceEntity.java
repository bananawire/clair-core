package com.claircore.experimentation.infrastructure.persistence.jpa.entities;

import com.claircore.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

/** Storage shape of {@code ExperimentAssignment}: one row per account and experiment. */
@Entity
@Table(
        name = "experiment_assignments",
        uniqueConstraints = @UniqueConstraint(name = "uk_experiment_assignment_user_experiment",
                columnNames = {"user_id", "experiment_id"})
)
public class ExperimentAssignmentPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "experiment_id", nullable = false, length = 10)
    private String experimentId;

    @Column(nullable = false, length = 1)
    private String variant;

    @Column(nullable = false)
    private boolean excluded;

    public ExperimentAssignmentPersistenceEntity() {
        // JPA, and the persistence assembler
    }

    public UUID getUserId() { return userId; }
    public void setUserId(UUID userId) { this.userId = userId; }

    public String getExperimentId() { return experimentId; }
    public void setExperimentId(String experimentId) { this.experimentId = experimentId; }

    public String getVariant() { return variant; }
    public void setVariant(String variant) { this.variant = variant; }

    public boolean isExcluded() { return excluded; }
    public void setExcluded(boolean excluded) { this.excluded = excluded; }
}
