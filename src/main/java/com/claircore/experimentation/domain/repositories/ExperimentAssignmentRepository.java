package com.claircore.experimentation.domain.repositories;

import com.claircore.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;

import java.util.Optional;
import java.util.UUID;

public interface ExperimentAssignmentRepository {

    Optional<ExperimentAssignment> findByUserIdAndExperiment(UUID userId, ExperimentKey experiment);

    /**
     * Stores a new assignment. When a concurrent request already stored one for the same account
     * and experiment, returns the stored one instead.
     */
    ExperimentAssignment saveIfAbsent(ExperimentAssignment assignment);
}
