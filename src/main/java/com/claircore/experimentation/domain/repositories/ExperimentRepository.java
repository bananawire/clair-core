package com.claircore.experimentation.domain.repositories;

import com.claircore.experimentation.domain.model.aggregates.Experiment;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;

import java.util.Optional;

public interface ExperimentRepository {
    Optional<Experiment> findByKey(ExperimentKey key);
}
