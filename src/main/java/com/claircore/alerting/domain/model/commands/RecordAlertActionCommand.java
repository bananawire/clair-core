package com.claircore.alerting.domain.model.commands;

import java.util.UUID;

public record RecordAlertActionCommand(UUID userId, UUID alertId) {
    public RecordAlertActionCommand {
        if (userId == null || alertId == null) {
            throw new IllegalArgumentException("User and alert are required");
        }
    }
}
