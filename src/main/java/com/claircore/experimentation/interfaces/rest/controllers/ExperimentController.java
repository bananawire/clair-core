package com.claircore.experimentation.interfaces.rest.controllers;

import com.claircore.experimentation.application.commandservices.ExperimentAssignmentCommandService;
import com.claircore.experimentation.domain.model.commands.AssignExperimentVariantCommand;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.interfaces.rest.resources.ExperimentAssignmentResource;
import com.claircore.shared.domain.exceptions.ResourceNotFoundException;
import com.claircore.shared.interfaces.rest.security.CurrentUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/experiments")
@Tag(name = "Experiments", description = "Variant assignment for the experiment-driven lifecycle")
public class ExperimentController {

    private final ExperimentAssignmentCommandService assignmentCommandService;

    public ExperimentController(ExperimentAssignmentCommandService assignmentCommandService) {
        this.assignmentCommandService = assignmentCommandService;
    }

    @GetMapping("/{experimentId}/assignment")
    @Operation(summary = "Get (and assign on first use) the variant of the current account in an experiment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Variant returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "404", description = "Unknown experiment")
    })
    public ResponseEntity<ExperimentAssignmentResource> getAssignment(
            @CurrentUserId UUID userId,
            @Parameter(description = "Experiment id", example = "EXP-01") @PathVariable String experimentId) {
        ExperimentKey key;
        try {
            key = ExperimentKey.fromCode(experimentId);
        } catch (IllegalArgumentException e) {
            throw new ResourceNotFoundException("Experiment not found: " + experimentId);
        }
        var assignment = assignmentCommandService.handle(new AssignExperimentVariantCommand(userId, key));
        return ResponseEntity.ok(new ExperimentAssignmentResource(
                assignment.getExperiment().code(),
                assignment.getVariant().name(),
                assignment.isExcluded(),
                assignment.getCreatedAt()));
    }
}
