package com.claircore.alerting.application.internal.queryservices;

import com.claircore.alerting.application.queryservices.AlertActionQueryService;
import com.claircore.alerting.domain.model.aggregates.AlertAction;
import com.claircore.alerting.domain.repositories.AlertActionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AlertActionQueryServiceImpl implements AlertActionQueryService {

    private final AlertActionRepository alertActionRepository;

    public AlertActionQueryServiceImpl(AlertActionRepository alertActionRepository) {
        this.alertActionRepository = alertActionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, AlertAction> findByAlertIds(Collection<UUID> alertIds) {
        if (alertIds == null || alertIds.isEmpty()) {
            return Map.of();
        }
        return alertActionRepository.findByAlertIdIn(alertIds).stream()
                .collect(Collectors.toMap(AlertAction::getAlertId, Function.identity(), (first, second) -> first));
    }
}
