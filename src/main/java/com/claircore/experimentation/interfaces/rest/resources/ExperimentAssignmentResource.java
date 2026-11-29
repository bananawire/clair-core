package com.claircore.experimentation.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Variant assigned to the current account in one experiment")
public record ExperimentAssignmentResource(
        @Schema(description = "Experiment id", example = "EXP-01") String experimentId,
        @Schema(description = "A is the control, B the treatment", example = "B") String variant,
        @Schema(description = "True for team accounts, which always see the control and are left out of the analysis")
        boolean excluded,
        @Schema(description = "When the account entered the experiment; null while the experiment is inactive", nullable = true)
        Instant assignedAt
) {
}
