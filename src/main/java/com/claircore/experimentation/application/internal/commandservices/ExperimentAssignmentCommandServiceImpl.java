package com.claircore.experimentation.application.internal.commandservices;

import com.claircore.experimentation.application.commandservices.ExperimentAssignmentCommandService;
import com.claircore.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.claircore.experimentation.domain.model.commands.AssignExperimentVariantCommand;
import com.claircore.experimentation.domain.repositories.ExperimentAssignmentRepository;
import com.claircore.experimentation.domain.repositories.ExperimentRepository;
import com.claircore.experimentation.domain.services.VariantAllocator;
import com.claircore.shared.domain.exceptions.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ExperimentAssignmentCommandServiceImpl implements ExperimentAssignmentCommandService {

    private final ExperimentRepository experimentRepository;
    private final ExperimentAssignmentRepository assignmentRepository;
    private final Set<UUID> excludedUserIds;

    public ExperimentAssignmentCommandServiceImpl(
            ExperimentRepository experimentRepository,
            ExperimentAssignmentRepository assignmentRepository,
            @Value("${clair.experiments.excluded-user-ids:}") String excludedUserIds) {
        this.experimentRepository = experimentRepository;
        this.assignmentRepository = assignmentRepository;
        this.excludedUserIds = Arrays.stream(excludedUserIds.split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .map(UUID::fromString)
                .collect(Collectors.toUnmodifiableSet());
    }

    /*
     * Not transactional on purpose: the insert runs in the repository's own transaction, so when a
     * concurrent request wins the unique constraint the adapter can still read the winning row.
     */
    @Override
    public ExperimentAssignment handle(AssignExperimentVariantCommand command) {
        var experiment = experimentRepository.findByKey(command.experiment())
                .orElseThrow(() -> new ResourceNotFoundException("Experiment not found: " + command.experiment().code()));

        var stored = assignmentRepository.findByUserIdAndExperiment(command.userId(), command.experiment());
        if (stored.isPresent()) {
            return stored.get();
        }
        if (!experiment.isActive()) {
            return ExperimentAssignment.inactive(command.userId(), command.experiment());
        }
        var assignment = excludedUserIds.contains(command.userId())
                ? ExperimentAssignment.exclude(command.userId(), command.experiment())
                : ExperimentAssignment.assign(command.userId(), command.experiment(),
                        VariantAllocator.allocate(command.experiment(), command.userId()));
        return assignmentRepository.saveIfAbsent(assignment);
    }
}
