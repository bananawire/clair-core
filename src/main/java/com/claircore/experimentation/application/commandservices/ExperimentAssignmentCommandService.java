package com.claircore.experimentation.application.commandservices;

import com.claircore.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.claircore.experimentation.domain.model.commands.AssignExperimentVariantCommand;

/** Inbound port: returns the stable variant of an account, assigning it on first use. */
public interface ExperimentAssignmentCommandService {
    ExperimentAssignment handle(AssignExperimentVariantCommand command);
}
