package com.claircore.experimentation.infrastructure.persistence.jpa.repositories;

import com.claircore.experimentation.infrastructure.persistence.jpa.entities.ExperimentAssignmentPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ExperimentAssignmentPersistenceRepository extends JpaRepository<ExperimentAssignmentPersistenceEntity, UUID> {
    Optional<ExperimentAssignmentPersistenceEntity> findByUserIdAndExperimentId(UUID userId, String experimentId);
}
