package com.claircore.alerting.interfaces.rest.controllers;

import com.claircore.alerting.application.commandservices.AlertActionCommandService;
import com.claircore.alerting.application.internal.outboundservices.acl.ExternalAlertingDeviceService;
import com.claircore.alerting.application.internal.outboundservices.acl.ExternalAlertingExperimentationService;
import com.claircore.alerting.application.queryservices.AlertActionQueryService;
import com.claircore.alerting.application.queryservices.AlertQueryService;
import com.claircore.alerting.domain.model.aggregates.Alert;
import com.claircore.alerting.domain.model.aggregates.AlertAction;
import com.claircore.alerting.domain.model.commands.RecordAlertActionCommand;
import com.claircore.alerting.domain.model.queries.GetAlertsByDeviceQuery;
import com.claircore.alerting.domain.model.queries.GetAlertsByOwnerQuery;
import com.claircore.alerting.domain.model.queries.GetAlertsBySpaceQuery;
import com.claircore.alerting.domain.model.valueobjects.AlertStatus;
import com.claircore.alerting.domain.services.AlertRecommendationCatalog;
import com.claircore.alerting.interfaces.rest.resources.AlertActionResource;
import com.claircore.alerting.interfaces.rest.resources.AlertResponse;
import com.claircore.alerting.interfaces.rest.resources.DailyAlertSummaryResource;
import com.claircore.shared.domain.model.PageResult;
import com.claircore.shared.interfaces.rest.security.CurrentUserId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Alerts", description = "Alert management endpoints")
public class AlertController {

    private final AlertQueryService alertQueryService;
    private final ExternalAlertingDeviceService externalDeviceService;
    private final ExternalAlertingExperimentationService externalExperimentationService;
    private final AlertActionQueryService alertActionQueryService;
    private final AlertActionCommandService alertActionCommandService;

    public AlertController(
            AlertQueryService alertQueryService,
            ExternalAlertingDeviceService externalDeviceService,
            ExternalAlertingExperimentationService externalExperimentationService,
            AlertActionQueryService alertActionQueryService,
            AlertActionCommandService alertActionCommandService) {
        this.alertQueryService = alertQueryService;
        this.externalDeviceService = externalDeviceService;
        this.externalExperimentationService = externalExperimentationService;
        this.alertActionQueryService = alertActionQueryService;
        this.alertActionCommandService = alertActionCommandService;
    }

    @PostMapping("/alerts/{alertId}/actions")
    @Operation(summary = "Record that the current account followed the recommendation of an alert (EXP-01)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Action recorded; an active alert becomes acknowledged"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "404", description = "Alert not found or owned by another account"),
            @ApiResponse(responseCode = "409", description = "An action was already recorded for this alert")
    })
    public ResponseEntity<AlertActionResource> recordAction(
            @CurrentUserId UUID userId,
            @Parameter(description = "Alert ID") @PathVariable UUID alertId) {
        var action = alertActionCommandService.handle(new RecordAlertActionCommand(userId, alertId));
        return ResponseEntity.status(HttpStatus.CREATED).body(new AlertActionResource(
                action.getId(), action.getAlertId(), action.getSecondsSinceEmitted(), action.getCreatedAt()));
    }

    @GetMapping("/alerts")
    @Operation(summary = "Get all alerts for the current user across all owned devices")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alerts returned successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<Page<AlertResponse>> getCurrentUserAlerts(
            @CurrentUserId UUID userId,
            @Parameter(description = "Page number (default: 0)") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size (default: 20)") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "Filter by status (e.g., ACTIVE, ACKNOWLEDGED, RESOLVED)") @RequestParam(required = false) List<AlertStatus> status) {

        List<UUID> ownerDeviceIds = externalDeviceService.fetchDeviceIdsByOwnerId(userId);

        var query = new GetAlertsByOwnerQuery(userId, page, size);
        PageResult<Alert> alerts = (status != null && !status.isEmpty())
                ? alertQueryService.fetchByOwnerAndStatus(query, ownerDeviceIds, status)
                : alertQueryService.fetchByOwner(query, ownerDeviceIds);

        return ResponseEntity.ok(toResponsePage(userId, alerts));
    }

    @GetMapping("/alerts/daily-summary")
    @Operation(summary = "Get daily alert count summary for the current user across all owned devices")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Summary returned successfully"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public ResponseEntity<List<DailyAlertSummaryResource>> getCurrentUserDailyAlertSummary(
            @CurrentUserId UUID userId,
            @Parameter(description = "Number of days (default: 30)") @RequestParam(defaultValue = "30") Integer days) {

        List<UUID> ownerDeviceIds = externalDeviceService.fetchDeviceIdsByOwnerId(userId);

        var summary = alertQueryService.fetchDailySummaryByOwner(userId, ownerDeviceIds, days);
        var resources = summary.stream()
                .map(d -> new DailyAlertSummaryResource(d.date(), d.count()))
                .toList();

        return ResponseEntity.ok(resources);
    }

    @GetMapping("/devices/{deviceId}/alerts")
    @Operation(summary = "Get all alerts for a specific device")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alerts returned successfully"),
            @ApiResponse(responseCode = "403", description = "Device does not belong to user"),
            @ApiResponse(responseCode = "404", description = "Device not found")
    })
    public ResponseEntity<Page<AlertResponse>> getAlertsByDevice(
            @CurrentUserId UUID userId,
            @Parameter(description = "Device ID") @PathVariable UUID deviceId,
            @Parameter(description = "Page number (default: 0)") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size (default: 20)") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "Filter by status (e.g., ACTIVE, ACKNOWLEDGED, RESOLVED)") @RequestParam(required = false) List<AlertStatus> status) {

        if (!externalDeviceService.verifyDeviceOwnership(deviceId, userId)) {
            throw new AccessDeniedException("Device does not belong to user");
        }

        var query = new GetAlertsByDeviceQuery(deviceId, page, size);
        PageResult<Alert> alerts = (status != null && !status.isEmpty())
                ? alertQueryService.fetchByDeviceAndStatus(query, status)
                : alertQueryService.fetchByDevice(query);

        return ResponseEntity.ok(toResponsePage(userId, alerts));
    }

    @GetMapping("/spaces/{spaceId}/alerts")
    @Operation(summary = "Get all alerts for a specific space")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alerts returned successfully"),
            @ApiResponse(responseCode = "403", description = "Space does not belong to user"),
            @ApiResponse(responseCode = "404", description = "Space not found")
    })
    public ResponseEntity<Page<AlertResponse>> getAlertsBySpace(
            @CurrentUserId UUID userId,
            @Parameter(description = "Space ID") @PathVariable UUID spaceId,
            @Parameter(description = "Page number (default: 0)") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size (default: 20)") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "Filter by status (e.g., ACTIVE, ACKNOWLEDGED, RESOLVED)") @RequestParam(required = false) List<AlertStatus> status) {

        if (!externalDeviceService.verifySpaceOwnership(spaceId, userId)) {
            throw new AccessDeniedException("Space does not belong to user");
        }

        var query = new GetAlertsBySpaceQuery(spaceId, page, size);
        PageResult<Alert> alerts = (status != null && !status.isEmpty())
                ? alertQueryService.fetchBySpaceAndStatus(query, status)
                : alertQueryService.fetchBySpace(query);

        return ResponseEntity.ok(toResponsePage(userId, alerts));
    }

    @GetMapping("/spaces/{spaceId}/alerts/daily-summary")
    @Operation(summary = "Get daily alert count summary for a space (last N days)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Summary returned successfully"),
            @ApiResponse(responseCode = "403", description = "Space does not belong to user")
    })
    public ResponseEntity<List<DailyAlertSummaryResource>> getDailyAlertSummary(
            @CurrentUserId UUID userId,
            @Parameter(description = "Space ID") @PathVariable UUID spaceId,
            @Parameter(description = "Number of days (default: 30)") @RequestParam(defaultValue = "30") Integer days) {

        if (!externalDeviceService.verifySpaceOwnership(spaceId, userId)) {
            throw new AccessDeniedException("Space does not belong to user");
        }

        var summary = alertQueryService.fetchDailySummaryBySpace(spaceId, days);
        var resources = summary.stream()
                .map(d -> new DailyAlertSummaryResource(d.date(), d.count()))
                .toList();

        return ResponseEntity.ok(resources);
    }

    /**
     * The port speaks {@link PageResult}; the response envelope stays a Spring Data page because
     * {@code content} / {@code totalElements} is a published contract, not an implementation detail.
     */
    private Page<AlertResponse> toResponsePage(UUID userId, PageResult<Alert> alerts) {
        Map<UUID, String> deviceNames = externalDeviceService.fetchDeviceNamesByDeviceIds(
                alerts.items().stream().map(Alert::getDeviceId).distinct().toList()
        );
        Map<UUID, String> spaceNames = externalDeviceService.fetchSpaceNamesBySpaceIds(
                alerts.items().stream().map(Alert::getSpaceId).filter(Objects::nonNull).distinct().toList()
        );

        var responses = alerts.items().stream()
                .map(a -> AlertResponse.from(a, spaceNames.get(a.getSpaceId()), deviceNames.get(a.getDeviceId())))
                .toList();

        // EXP-01: only the treatment (variant B) receives the recommendation and the recorded action.
        if (!responses.isEmpty() && externalExperimentationService.showsAlertRecommendations(userId)) {
            Map<UUID, AlertAction> actions = alertActionQueryService.findByAlertIds(
                    responses.stream().map(AlertResponse::id).toList());
            responses = responses.stream()
                    .map(r -> r.withRecommendation(
                            AlertRecommendationCatalog.recommendationFor(r.metric(), r.severity()),
                            actions.containsKey(r.id()) ? actions.get(r.id()).getCreatedAt() : null))
                    .toList();
        }

        return new PageImpl<>(responses, PageRequest.of(alerts.page(), alerts.size()), alerts.total());
    }
}
