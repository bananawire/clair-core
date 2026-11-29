package com.claircore.alerting.infrastructure.persistence.jpa.adapters;

import com.claircore.alerting.domain.model.aggregates.AlertAction;
import com.claircore.alerting.domain.repositories.AlertActionRepository;
import com.claircore.alerting.infrastructure.persistence.jpa.assemblers.AlertActionPersistenceAssembler;
import com.claircore.alerting.infrastructure.persistence.jpa.repositories.AlertActionPersistenceRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public class AlertActionRepositoryImpl implements AlertActionRepository {

    private final AlertActionPersistenceRepository alertActionPersistenceRepository;

    public AlertActionRepositoryImpl(AlertActionPersistenceRepository alertActionPersistenceRepository) {
        this.alertActionPersistenceRepository = alertActionPersistenceRepository;
    }

    @Override
    public AlertAction save(AlertAction action) {
        var saved = alertActionPersistenceRepository.save(AlertActionPersistenceAssembler.toPersistenceFromDomain(action));
        return AlertActionPersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public boolean existsByAlertId(UUID alertId) {
        return alertActionPersistenceRepository.existsByAlertId(alertId);
    }

    @Override
    public List<AlertAction> findByAlertIdIn(Collection<UUID> alertIds) {
        return alertActionPersistenceRepository.findByAlertIdIn(alertIds).stream()
                .map(AlertActionPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }
}
