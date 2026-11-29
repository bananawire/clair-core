package com.claircore.experimentation.infrastructure.persistence.jpa.repositories;

import com.claircore.experimentation.infrastructure.persistence.jpa.entities.ExperimentPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExperimentPersistenceRepository extends JpaRepository<ExperimentPersistenceEntity, String> {
}
