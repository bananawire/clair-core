package com.claircore.experimentation.domain.model.commands;

import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;

import java.util.UUID;

public record AssignExperimentVariantCommand(UUID userId, ExperimentKey experiment) {
    public AssignExperimentVariantCommand {
        if (userId == null || experiment == null) {
            throw new IllegalArgumentException("User and experiment are required");
        }
    }
}
