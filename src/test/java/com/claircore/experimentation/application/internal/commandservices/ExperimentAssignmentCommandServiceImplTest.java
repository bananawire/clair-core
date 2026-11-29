package com.claircore.experimentation.application.internal.commandservices;

import com.claircore.experimentation.domain.model.aggregates.Experiment;
import com.claircore.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.claircore.experimentation.domain.model.commands.AssignExperimentVariantCommand;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.model.valueobjects.Variant;
import com.claircore.experimentation.domain.repositories.ExperimentAssignmentRepository;
import com.claircore.experimentation.domain.repositories.ExperimentRepository;
import com.claircore.experimentation.domain.services.VariantAllocator;
import com.claircore.shared.domain.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExperimentAssignmentCommandServiceImplTest {

    private static final UUID USER_ID = UUID.fromString("11111111-2222-3333-4444-555555555555");
    private static final UUID TEAM_ID = UUID.fromString("99999999-8888-7777-6666-555555555555");

    private ExperimentRepository experimentRepository;
    private ExperimentAssignmentRepository assignmentRepository;
    private ExperimentAssignmentCommandServiceImpl service;

    @BeforeEach
    void setUp() {
        experimentRepository = mock(ExperimentRepository.class);
        assignmentRepository = mock(ExperimentAssignmentRepository.class);
        service = new ExperimentAssignmentCommandServiceImpl(experimentRepository, assignmentRepository, " " + TEAM_ID + " ,");
        when(assignmentRepository.saveIfAbsent(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void storesTheHashedVariantTheFirstTimeAnAccountAsks() {
        activeExperiment(ExperimentKey.EXP_01);
        when(assignmentRepository.findByUserIdAndExperiment(USER_ID, ExperimentKey.EXP_01)).thenReturn(Optional.empty());

        var assignment = service.handle(new AssignExperimentVariantCommand(USER_ID, ExperimentKey.EXP_01));

        assertThat(assignment.getVariant()).isEqualTo(VariantAllocator.allocate(ExperimentKey.EXP_01, USER_ID));
        assertThat(assignment.isExcluded()).isFalse();
        verify(assignmentRepository).saveIfAbsent(assignment);
    }

    @Test
    void returnsTheStoredVariantInsteadOfAllocatingAgain() {
        activeExperiment(ExperimentKey.EXP_01);
        var stored = ExperimentAssignment.reconstitute(UUID.randomUUID(), USER_ID, ExperimentKey.EXP_01, Variant.B,
                false, Instant.parse("2026-11-20T10:00:00Z"), Instant.parse("2026-11-20T10:00:00Z"));
        when(assignmentRepository.findByUserIdAndExperiment(USER_ID, ExperimentKey.EXP_01)).thenReturn(Optional.of(stored));

        var assignment = service.handle(new AssignExperimentVariantCommand(USER_ID, ExperimentKey.EXP_01));

        assertThat(assignment).isSameAs(stored);
        verify(assignmentRepository, never()).saveIfAbsent(any());
    }

    @Test
    void keepsTeamAccountsInTheControlAndMarksThemExcluded() {
        activeExperiment(ExperimentKey.EXP_01);
        when(assignmentRepository.findByUserIdAndExperiment(TEAM_ID, ExperimentKey.EXP_01)).thenReturn(Optional.empty());

        var assignment = service.handle(new AssignExperimentVariantCommand(TEAM_ID, ExperimentKey.EXP_01));

        assertThat(assignment.getVariant()).isEqualTo(Variant.A);
        assertThat(assignment.isExcluded()).isTrue();
    }

    @Test
    void answersTheControlForInactiveExperimentsWithoutStoringTheAccount() {
        when(experimentRepository.findByKey(ExperimentKey.EXP_04))
                .thenReturn(Optional.of(new Experiment(ExperimentKey.EXP_04, "Plantillas", false)));
        when(assignmentRepository.findByUserIdAndExperiment(USER_ID, ExperimentKey.EXP_04)).thenReturn(Optional.empty());

        var assignment = service.handle(new AssignExperimentVariantCommand(USER_ID, ExperimentKey.EXP_04));

        assertThat(assignment.getVariant()).isEqualTo(Variant.A);
        assertThat(assignment.getCreatedAt()).isNull();
        verify(assignmentRepository, never()).saveIfAbsent(any());
    }

    @Test
    void rejectsExperimentsMissingFromTheCatalog() {
        when(experimentRepository.findByKey(ExperimentKey.EXP_02)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.handle(new AssignExperimentVariantCommand(USER_ID, ExperimentKey.EXP_02)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private void activeExperiment(ExperimentKey key) {
        when(experimentRepository.findByKey(key)).thenReturn(Optional.of(new Experiment(key, "Experimento", true)));
    }
}
