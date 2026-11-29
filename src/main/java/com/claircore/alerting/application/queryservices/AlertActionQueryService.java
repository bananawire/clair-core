package com.claircore.alerting.application.queryservices;

import com.claircore.alerting.domain.model.aggregates.AlertAction;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/** Inbound port for reading the actions recorded on alerts. */
public interface AlertActionQueryService {

    /** @return the action of each alert that has one, keyed by alert id */
    Map<UUID, AlertAction> findByAlertIds(Collection<UUID> alertIds);
}
