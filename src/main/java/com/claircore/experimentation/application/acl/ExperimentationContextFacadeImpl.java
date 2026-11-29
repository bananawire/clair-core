package com.claircore.experimentation.application.acl;

import com.claircore.experimentation.application.commandservices.ExperimentAssignmentCommandService;
import com.claircore.experimentation.domain.model.commands.AssignExperimentVariantCommand;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.model.valueobjects.Variant;
import com.claircore.experimentation.interfaces.acl.ExperimentationContextFacade;
import com.claircore.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ExperimentationContextFacadeImpl implements ExperimentationContextFacade {

    private final ExperimentAssignmentCommandService assignmentCommandService;

    public ExperimentationContextFacadeImpl(ExperimentAssignmentCommandService assignmentCommandService) {
        this.assignmentCommandService = assignmentCommandService;
    }

    @Override
    public String variantFor(UUID userId, String experimentCode) {
        try {
            var key = ExperimentKey.fromCode(experimentCode);
            return assignmentCommandService.handle(new AssignExperimentVariantCommand(userId, key)).getVariant().name();
        } catch (IllegalArgumentException | ResourceNotFoundException e) {
            return Variant.A.name();
        }
    }
}
