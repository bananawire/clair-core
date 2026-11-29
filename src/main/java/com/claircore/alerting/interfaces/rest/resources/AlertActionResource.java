package com.claircore.alerting.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Action the account recorded on an alert (EXP-01)")
public record AlertActionResource(
        @Schema(description = "Action ID") UUID id,
        @Schema(description = "Alert ID") UUID alertId,
        @Schema(description = "Seconds between the alert and the action", example = "420") long secondsSinceEmitted,
        @Schema(description = "When the action was recorded") Instant recordedAt
) {
}
