package com.claircore.alerting.domain.repositories;

import com.claircore.alerting.domain.model.aggregates.AlertAction;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface AlertActionRepository {

    AlertAction save(AlertAction action);

    boolean existsByAlertId(UUID alertId);

    List<AlertAction> findByAlertIdIn(Collection<UUID> alertIds);
}
