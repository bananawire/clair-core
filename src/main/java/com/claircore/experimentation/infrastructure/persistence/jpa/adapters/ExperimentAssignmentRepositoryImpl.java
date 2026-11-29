package com.claircore.experimentation.infrastructure.persistence.jpa.adapters;

import com.claircore.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.repositories.ExperimentAssignmentRepository;
import com.claircore.experimentation.infrastructure.persistence.jpa.assemblers.ExperimentPersistenceAssembler;
import com.claircore.experimentation.infrastructure.persistence.jpa.repositories.ExperimentAssignmentPersistenceRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class ExperimentAssignmentRepositoryImpl implements ExperimentAssignmentRepository {

    private final ExperimentAssignmentPersistenceRepository assignmentPersistenceRepository;

    public ExperimentAssignmentRepositoryImpl(ExperimentAssignmentPersistenceRepository assignmentPersistenceRepository) {
        this.assignmentPersistenceRepository = assignmentPersistenceRepository;
    }

    @Override
    public Optional<ExperimentAssignment> findByUserIdAndExperiment(UUID userId, ExperimentKey experiment) {
        return assignmentPersistenceRepository.findByUserIdAndExperimentId(userId, experiment.code())
                .map(ExperimentPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public ExperimentAssignment saveIfAbsent(ExperimentAssignment assignment) {
        try {
            var saved = assignmentPersistenceRepository.saveAndFlush(
                    ExperimentPersistenceAssembler.toPersistenceFromDomain(assignment));
            return ExperimentPersistenceAssembler.toDomainFromPersistence(saved);
        } catch (DataIntegrityViolationException e) {
            // A concurrent request stored the account first; the allocation is deterministic, so keep that row.
            return findByUserIdAndExperiment(assignment.getUserId(), assignment.getExperiment()).orElseThrow(() -> e);
        }
    }
}
