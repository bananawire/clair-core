package com.claircore.experimentation.domain.model.aggregates;

import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.model.valueobjects.Variant;

import java.time.Instant;
import java.util.UUID;

/**
 * The variant one account sees in one experiment. It is stored the first time it is asked for, so
 * the account keeps the same variant for the whole window even if the allocation rule changes.
 * Team accounts are stored as excluded: they always see the control and are left out of analysis.
 */
public class ExperimentAssignment {

    private final UUID id;
    private final UUID userId;
    private final ExperimentKey experiment;
    private final Variant variant;
    private final boolean excluded;
    private final Instant createdAt;
    private final Instant updatedAt;

    private ExperimentAssignment(UUID id, UUID userId, ExperimentKey experiment, Variant variant,
                                 boolean excluded, Instant createdAt, Instant updatedAt) {
        if (id == null || userId == null || experiment == null || variant == null) {
            throw new IllegalArgumentException("Id, user, experiment and variant are required");
        }
        if (excluded && variant != Variant.A) {
            throw new IllegalArgumentException("Excluded accounts always see the control variant");
        }
        this.id = id;
        this.userId = userId;
        this.experiment = experiment;
        this.variant = variant;
        this.excluded = excluded;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static ExperimentAssignment assign(UUID userId, ExperimentKey experiment, Variant variant) {
        return new ExperimentAssignment(UUID.randomUUID(), userId, experiment, variant, false, null, null);
    }

    public static ExperimentAssignment exclude(UUID userId, ExperimentKey experiment) {
        return new ExperimentAssignment(UUID.randomUUID(), userId, experiment, Variant.A, true, null, null);
    }

    /** Control answer for an inactive experiment: never stored, so the account is not in the sample. */
    public static ExperimentAssignment inactive(UUID userId, ExperimentKey experiment) {
        return new ExperimentAssignment(UUID.randomUUID(), userId, experiment, Variant.A, false, null, null);
    }

    public static ExperimentAssignment reconstitute(UUID id, UUID userId, ExperimentKey experiment, Variant variant,
                                                    boolean excluded, Instant createdAt, Instant updatedAt) {
        return new ExperimentAssignment(id, userId, experiment, variant, excluded, createdAt, updatedAt);
    }

    public boolean isTreatment() {
        return variant == Variant.B;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public ExperimentKey getExperiment() { return experiment; }
    public Variant getVariant() { return variant; }
    public boolean isExcluded() { return excluded; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
