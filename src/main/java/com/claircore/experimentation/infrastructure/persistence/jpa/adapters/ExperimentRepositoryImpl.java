package com.claircore.experimentation.infrastructure.persistence.jpa.adapters;

import com.claircore.experimentation.domain.model.aggregates.Experiment;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.repositories.ExperimentRepository;
import com.claircore.experimentation.infrastructure.persistence.jpa.assemblers.ExperimentPersistenceAssembler;
import com.claircore.experimentation.infrastructure.persistence.jpa.repositories.ExperimentPersistenceRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class ExperimentRepositoryImpl implements ExperimentRepository {

    private final ExperimentPersistenceRepository experimentPersistenceRepository;

    public ExperimentRepositoryImpl(ExperimentPersistenceRepository experimentPersistenceRepository) {
        this.experimentPersistenceRepository = experimentPersistenceRepository;
    }

    @Override
    public Optional<Experiment> findByKey(ExperimentKey key) {
        return experimentPersistenceRepository.findById(key.code())
                .map(ExperimentPersistenceAssembler::toDomainFromPersistence);
    }
}
