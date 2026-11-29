package com.claircore.alerting.application.internal.commandservices;

import com.claircore.alerting.application.internal.outboundservices.acl.ExternalAlertingDeviceService;
import com.claircore.alerting.domain.model.aggregates.Alert;
import com.claircore.alerting.domain.model.commands.RecordAlertActionCommand;
import com.claircore.alerting.domain.model.valueobjects.AlertSeverity;
import com.claircore.alerting.domain.model.valueobjects.AlertStatus;
import com.claircore.alerting.domain.model.valueobjects.MetricType;
import com.claircore.alerting.domain.repositories.AlertActionRepository;
import com.claircore.alerting.domain.repositories.AlertRepository;
import com.claircore.shared.domain.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlertActionCommandServiceImplTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID DEVICE_ID = UUID.randomUUID();
    private static final Instant OCCURRED_AT = Instant.parse("2026-11-25T14:00:00Z");
    private static final Instant NOW = OCCURRED_AT.plusSeconds(420);

    private AlertRepository alertRepository;
    private AlertActionRepository alertActionRepository;
    private ExternalAlertingDeviceService deviceService;
    private AlertActionCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        alertRepository = mock(AlertRepository.class);
        alertActionRepository = mock(AlertActionRepository.class);
        deviceService = mock(ExternalAlertingDeviceService.class);
        service = new AlertActionCommandServiceImpl(alertRepository, alertActionRepository, deviceService,
                Clock.fixed(NOW, ZoneOffset.UTC));
        when(alertActionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(alertRepository.nextTransitionSequence()).thenReturn(57L);
    }

    @Test
    void recordsTheActionWithTheTimeToActAndAcknowledgesAnActiveAlert() {
        var alert = alert(AlertStatus.ACTIVE);
        when(alertRepository.findByIdForAcknowledgement(alert.getId())).thenReturn(Optional.of(alert));
        when(deviceService.verifyDeviceOwnership(DEVICE_ID, USER_ID)).thenReturn(true);

        var action = service.handle(new RecordAlertActionCommand(USER_ID, alert.getId()));

        assertThat(action.getAlertId()).isEqualTo(alert.getId());
        assertThat(action.getUserId()).isEqualTo(USER_ID);
        assertThat(action.getSecondsSinceEmitted()).isEqualTo(420);
        assertThat(alert.getStatus()).isEqualTo(AlertStatus.ACKNOWLEDGED);
        assertThat(alert.getTransitionSequence()).isEqualTo(57L);
        verify(alertRepository).save(alert);
    }

    @Test
    void leavesAResolvedAlertResolved() {
        var alert = alert(AlertStatus.RESOLVED);
        when(alertRepository.findByIdForAcknowledgement(alert.getId())).thenReturn(Optional.of(alert));
        when(deviceService.verifyDeviceOwnership(DEVICE_ID, USER_ID)).thenReturn(true);

        service.handle(new RecordAlertActionCommand(USER_ID, alert.getId()));

        assertThat(alert.getStatus()).isEqualTo(AlertStatus.RESOLVED);
        verify(alertRepository, never()).save(any());
    }

    @Test
    void answersNotFoundForAnUnknownAlert() {
        UUID alertId = UUID.randomUUID();
        when(alertRepository.findByIdForAcknowledgement(alertId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.handle(new RecordAlertActionCommand(USER_ID, alertId)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void answersNotFoundForAnotherAccountsAlert() {
        var alert = alert(AlertStatus.ACTIVE);
        when(alertRepository.findByIdForAcknowledgement(alert.getId())).thenReturn(Optional.of(alert));
        when(deviceService.verifyDeviceOwnership(DEVICE_ID, USER_ID)).thenReturn(false);

        assertThatThrownBy(() -> service.handle(new RecordAlertActionCommand(USER_ID, alert.getId())))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(alertActionRepository, never()).save(any());
    }

    @Test
    void rejectsASecondActionOnTheSameAlert() {
        var alert = alert(AlertStatus.ACKNOWLEDGED);
        when(alertRepository.findByIdForAcknowledgement(alert.getId())).thenReturn(Optional.of(alert));
        when(deviceService.verifyDeviceOwnership(DEVICE_ID, USER_ID)).thenReturn(true);
        when(alertActionRepository.existsByAlertId(alert.getId())).thenReturn(true);

        assertThatThrownBy(() -> service.handle(new RecordAlertActionCommand(USER_ID, alert.getId())))
                .isInstanceOf(IllegalStateException.class);
        verify(alertActionRepository, never()).save(any());
    }

    private static Alert alert(AlertStatus status) {
        return Alert.reconstitute(UUID.randomUUID(), DEVICE_ID, null, null, "Sala", MetricType.CO2,
                new BigDecimal("1000.00"), new BigDecimal("1350.00"), "CO2 alto", status, AlertSeverity.WARNING,
                OCCURRED_AT, status == AlertStatus.RESOLVED ? NOW : null, 10L, null, OCCURRED_AT, OCCURRED_AT);
    }
}
