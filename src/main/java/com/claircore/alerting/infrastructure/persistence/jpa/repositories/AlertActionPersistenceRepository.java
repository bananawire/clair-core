package com.claircore.alerting.infrastructure.persistence.jpa.repositories;

import com.claircore.alerting.infrastructure.persistence.jpa.entities.AlertActionPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AlertActionPersistenceRepository extends JpaRepository<AlertActionPersistenceEntity, UUID> {

    boolean existsByAlertId(UUID alertId);

    List<AlertActionPersistenceEntity> findByAlertIdIn(Collection<UUID> alertIds);
}
