package com.claircore.experimentation.infrastructure.persistence.jpa.adapters;

import com.claircore.alerting.domain.model.aggregates.AlertAction;
import com.claircore.alerting.infrastructure.persistence.jpa.adapters.AlertActionRepositoryImpl;
import com.claircore.experimentation.domain.model.aggregates.ExperimentAssignment;
import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;
import com.claircore.experimentation.domain.model.valueobjects.Variant;
import com.claircore.experimentation.infrastructure.persistence.jpa.entities.ExperimentPersistenceEntity;
import com.claircore.experimentation.infrastructure.persistence.jpa.repositories.ExperimentPersistenceRepository;
import com.claircore.shared.infrastructure.config.JpaAuditingConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Round-trips both new storage shapes through their adapters. */
@DataJpaTest
@Import({JpaAuditingConfiguration.class, ExperimentRepositoryImpl.class, ExperimentAssignmentRepositoryImpl.class,
        AlertActionRepositoryImpl.class})
class ExperimentAssignmentRepositoryImplTest {

    @Autowired
    private ExperimentPersistenceRepository experimentPersistenceRepository;
    @Autowired
    private ExperimentRepositoryImpl experimentRepository;
    @Autowired
    private ExperimentAssignmentRepositoryImpl assignmentRepository;
    @Autowired
    private AlertActionRepositoryImpl alertActionRepository;

    @Test
    void readsTheCatalogAndStoresOneAssignmentPerAccountAndExperiment() {
        var entity = new ExperimentPersistenceEntity();
        entity.setId("EXP-01");
        entity.setName("Alertas con recomendación accionable");
        entity.setActive(true);
        experimentPersistenceRepository.saveAndFlush(entity);

        assertThat(experimentRepository.findByKey(ExperimentKey.EXP_01)).hasValueSatisfying(experiment -> {
            assertThat(experiment.isActive()).isTrue();
            assertThat(experiment.getName()).startsWith("Alertas");
        });

        UUID userId = UUID.randomUUID();
        var saved = assignmentRepository.saveIfAbsent(ExperimentAssignment.assign(userId, ExperimentKey.EXP_01, Variant.B));

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(assignmentRepository.findByUserIdAndExperiment(userId, ExperimentKey.EXP_01))
                .hasValueSatisfying(found -> {
                    assertThat(found.getVariant()).isEqualTo(Variant.B);
                    assertThat(found.isExcluded()).isFalse();
                });
        assertThat(assignmentRepository.findByUserIdAndExperiment(userId, ExperimentKey.EXP_03)).isEmpty();
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void keepsTheFirstAssignmentWhenASecondOneRacesForTheSameAccount() {
        var entity = new ExperimentPersistenceEntity();
        entity.setId("EXP-03");
        entity.setName("Semáforo con etiqueta de texto");
        entity.setActive(true);
        experimentPersistenceRepository.saveAndFlush(entity);
        UUID userId = UUID.randomUUID();

        var first = assignmentRepository.saveIfAbsent(ExperimentAssignment.assign(userId, ExperimentKey.EXP_03, Variant.A));
        var second = assignmentRepository.saveIfAbsent(ExperimentAssignment.assign(userId, ExperimentKey.EXP_03, Variant.B));

        assertThat(second.getId()).isEqualTo(first.getId());
        assertThat(second.getVariant()).isEqualTo(Variant.A);
    }

    @Test
    void storesAlertActionsAndFindsThemByAlert() {
        UUID alertId = UUID.randomUUID();
        alertActionRepository.save(AlertAction.record(alertId, UUID.randomUUID(),
                Instant.parse("2026-11-25T14:00:00Z"), Instant.parse("2026-11-25T14:05:00Z")));

        assertThat(alertActionRepository.existsByAlertId(alertId)).isTrue();
        assertThat(alertActionRepository.existsByAlertId(UUID.randomUUID())).isFalse();
        assertThat(alertActionRepository.findByAlertIdIn(List.of(alertId)))
                .singleElement()
                .satisfies(action -> assertThat(action.getSecondsSinceEmitted()).isEqualTo(300));
    }
}
