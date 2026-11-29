package com.claircore.alerting.interfaces.rest.controllers;

import com.claircore.alerting.application.commandservices.AlertActionCommandService;
import com.claircore.alerting.application.internal.outboundservices.acl.ExternalAlertingDeviceService;
import com.claircore.alerting.application.internal.outboundservices.acl.ExternalAlertingExperimentationService;
import com.claircore.alerting.application.queryservices.AlertActionQueryService;
import com.claircore.alerting.application.queryservices.AlertQueryService;
import com.claircore.alerting.domain.model.aggregates.Alert;
import com.claircore.alerting.domain.model.aggregates.AlertAction;
import com.claircore.alerting.domain.model.commands.RecordAlertActionCommand;
import com.claircore.alerting.domain.model.valueobjects.AlertSeverity;
import com.claircore.alerting.domain.model.valueobjects.AlertStatus;
import com.claircore.alerting.domain.model.valueobjects.MetricType;
import com.claircore.alerting.domain.services.AlertRecommendationCatalog;
import com.claircore.shared.domain.exceptions.ResourceNotFoundException;
import com.claircore.shared.domain.model.PageResult;
import com.claircore.shared.interfaces.rest.GlobalExceptionHandler;
import com.claircore.shared.interfaces.rest.security.CurrentUserIdArgumentResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** EXP-01 behavior of the alert endpoints: recommendation per variant and the action endpoint. */
@WebMvcTest(
        controllers = AlertController.class,
        excludeAutoConfiguration = {SecurityAutoConfiguration.class, UserDetailsServiceAutoConfiguration.class}
)
@Import(GlobalExceptionHandler.class)
class AlertControllerExperimentTest {

    private static final UUID USER_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440077");
    private static final UUID DEVICE_ID = UUID.randomUUID();
    private static final Instant OCCURRED_AT = Instant.parse("2026-11-25T14:00:00Z");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlertQueryService alertQueryService;
    @MockitoBean
    private ExternalAlertingDeviceService externalDeviceService;
    @MockitoBean
    private ExternalAlertingExperimentationService externalExperimentationService;
    @MockitoBean
    private AlertActionQueryService alertActionQueryService;
    @MockitoBean
    private AlertActionCommandService alertActionCommandService;
    @MockitoBean
    private com.claircore.iam.application.queryservices.TokenQueryService tokenQueryService;
    @MockitoBean
    private com.claircore.iam.infrastructure.tokens.jwt.JwtAuthenticationFilter jwtAuthenticationFilter;
    @MockitoBean
    private com.claircore.iam.infrastructure.config.JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    private Alert alert;

    @BeforeEach
    void setUp() throws Exception {
        org.mockito.Mockito.doAnswer(invocation -> {
            jakarta.servlet.ServletRequest request = invocation.getArgument(0);
            jakarta.servlet.ServletResponse response = invocation.getArgument(1);
            jakarta.servlet.FilterChain chain = invocation.getArgument(2);
            chain.doFilter(request, response);
            return null;
        }).when(jwtAuthenticationFilter).doFilter(any(), any(), any());

        alert = Alert.reconstitute(UUID.randomUUID(), DEVICE_ID, null, null, "Sala", MetricType.CO2,
                new BigDecimal("1000.00"), new BigDecimal("1350.00"), "CO2 alto", AlertStatus.ACTIVE,
                AlertSeverity.WARNING, OCCURRED_AT, null, 1L, null, OCCURRED_AT, OCCURRED_AT);
        when(externalDeviceService.fetchDeviceIdsByOwnerId(USER_ID)).thenReturn(List.of(DEVICE_ID));
        when(alertQueryService.fetchByOwner(any(), anyList())).thenReturn(new PageResult<>(List.of(alert), 0, 20, 1));
        // HashMap like the real adapter: the controller looks names up with a null space id.
        when(externalDeviceService.fetchDeviceNamesByDeviceIds(anyList())).thenReturn(new HashMap<>(Map.of(DEVICE_ID, "Sala")));
        when(externalDeviceService.fetchSpaceNamesBySpaceIds(anyList())).thenReturn(new HashMap<>());
    }

    @Test
    void controlAccountsDoNotReceiveTheRecommendationField() throws Exception {
        when(externalExperimentationService.showsAlertRecommendations(USER_ID)).thenReturn(false);

        mockMvc.perform(get("/api/v1/alerts").requestAttr(CurrentUserIdArgumentResolver.USER_ID_ATTRIBUTE, USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(alert.getId().toString()))
                .andExpect(jsonPath("$.content[0].recommendation").doesNotExist())
                .andExpect(jsonPath("$.content[0].actionRecordedAt").doesNotExist());
        verify(alertActionQueryService, never()).findByAlertIds(any());
    }

    @Test
    void treatmentAccountsReceiveTheRecommendationAndTheRecordedAction() throws Exception {
        when(externalExperimentationService.showsAlertRecommendations(USER_ID)).thenReturn(true);
        var action = AlertAction.reconstitute(UUID.randomUUID(), alert.getId(), USER_ID, 420,
                OCCURRED_AT.plusSeconds(420), OCCURRED_AT.plusSeconds(420));
        when(alertActionQueryService.findByAlertIds(any())).thenReturn(Map.of(alert.getId(), action));

        mockMvc.perform(get("/api/v1/alerts").requestAttr(CurrentUserIdArgumentResolver.USER_ID_ATTRIBUTE, USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].recommendation").value(
                        AlertRecommendationCatalog.recommendationFor(MetricType.CO2, AlertSeverity.WARNING)))
                .andExpect(jsonPath("$.content[0].actionRecordedAt").value("2026-11-25T14:07:00Z"));
    }

    @Test
    void recordingAnActionAnswersCreated() throws Exception {
        var action = AlertAction.reconstitute(UUID.randomUUID(), alert.getId(), USER_ID, 420,
                OCCURRED_AT.plusSeconds(420), OCCURRED_AT.plusSeconds(420));
        when(alertActionCommandService.handle(new RecordAlertActionCommand(USER_ID, alert.getId()))).thenReturn(action);

        mockMvc.perform(post("/api/v1/alerts/{alertId}/actions", alert.getId())
                        .requestAttr(CurrentUserIdArgumentResolver.USER_ID_ATTRIBUTE, USER_ID))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.alertId").value(alert.getId().toString()))
                .andExpect(jsonPath("$.secondsSinceEmitted").value(420));
    }

    @Test
    void recordingAnActionOnAnUnknownAlertAnswersNotFound() throws Exception {
        UUID alertId = UUID.randomUUID();
        when(alertActionCommandService.handle(new RecordAlertActionCommand(USER_ID, alertId)))
                .thenThrow(new ResourceNotFoundException("Alert not found"));

        mockMvc.perform(post("/api/v1/alerts/{alertId}/actions", alertId)
                        .requestAttr(CurrentUserIdArgumentResolver.USER_ID_ATTRIBUTE, USER_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void recordingASecondActionAnswersConflict() throws Exception {
        when(alertActionCommandService.handle(new RecordAlertActionCommand(USER_ID, alert.getId())))
                .thenThrow(new IllegalStateException("An action was already recorded for this alert"));

        mockMvc.perform(post("/api/v1/alerts/{alertId}/actions", alert.getId())
                        .requestAttr(CurrentUserIdArgumentResolver.USER_ID_ATTRIBUTE, USER_ID))
                .andExpect(status().isConflict());
    }
}
