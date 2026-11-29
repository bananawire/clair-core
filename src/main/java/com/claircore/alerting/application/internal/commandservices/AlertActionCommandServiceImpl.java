package com.claircore.alerting.application.internal.commandservices;

import com.claircore.alerting.application.commandservices.AlertActionCommandService;
import com.claircore.alerting.application.internal.outboundservices.acl.ExternalAlertingDeviceService;
import com.claircore.alerting.domain.model.aggregates.AlertAction;
import com.claircore.alerting.domain.model.commands.RecordAlertActionCommand;
import com.claircore.alerting.domain.model.valueobjects.AlertStatus;
import com.claircore.alerting.domain.repositories.AlertActionRepository;
import com.claircore.alerting.domain.repositories.AlertRepository;
import com.claircore.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class AlertActionCommandServiceImpl implements AlertActionCommandService {

    private final AlertRepository alertRepository;
    private final AlertActionRepository alertActionRepository;
    private final ExternalAlertingDeviceService externalDeviceService;
    private final Clock clock;

    @Autowired
    public AlertActionCommandServiceImpl(AlertRepository alertRepository,
                                         AlertActionRepository alertActionRepository,
                                         ExternalAlertingDeviceService externalDeviceService) {
        this(alertRepository, alertActionRepository, externalDeviceService, Clock.systemUTC());
    }

    AlertActionCommandServiceImpl(AlertRepository alertRepository,
                                  AlertActionRepository alertActionRepository,
                                  ExternalAlertingDeviceService externalDeviceService,
                                  Clock clock) {
        this.alertRepository = alertRepository;
        this.alertActionRepository = alertActionRepository;
        this.externalDeviceService = externalDeviceService;
        this.clock = clock;
    }

    @Override
    @Transactional
    public AlertAction handle(RecordAlertActionCommand command) {
        // Locks the alert so two clicks on "Ya lo hice" cannot both pass the duplicate check.
        var alert = alertRepository.findByIdForAcknowledgement(command.alertId())
                .filter(found -> externalDeviceService.verifyDeviceOwnership(found.getDeviceId(), command.userId()))
                // Another account's alert answers 404, not 403, so ids of other accounts cannot be probed.
                .orElseThrow(() -> new ResourceNotFoundException("Alert not found: " + command.alertId()));

        if (alertActionRepository.existsByAlertId(alert.getId())) {
            throw new IllegalStateException("An action was already recorded for this alert");
        }

        Instant now = Instant.now(clock);
        var action = alertActionRepository.save(AlertAction.record(alert.getId(), command.userId(), alert.getOccurredAt(), now));

        if (alert.getStatus() == AlertStatus.ACTIVE) {
            alert.acknowledge();
            alert.markTransition(alertRepository.nextTransitionSequence());
            alertRepository.save(alert);
        }
        return action;
    }
}
