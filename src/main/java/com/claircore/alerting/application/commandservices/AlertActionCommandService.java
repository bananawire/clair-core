package com.claircore.alerting.application.commandservices;

import com.claircore.alerting.domain.model.aggregates.AlertAction;
import com.claircore.alerting.domain.model.commands.RecordAlertActionCommand;

/** Inbound port: records that the account acted on an alert (TB-WS-TS-04). */
public interface AlertActionCommandService {

    /**
     * @throws com.claircore.shared.domain.exceptions.ResourceNotFoundException when the alert does
     *         not exist or belongs to another account
     * @throws IllegalStateException when the alert already has an action
     */
    AlertAction handle(RecordAlertActionCommand command);
}
