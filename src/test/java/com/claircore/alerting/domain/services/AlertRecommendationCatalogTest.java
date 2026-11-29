package com.claircore.alerting.domain.services;

import com.claircore.alerting.domain.model.valueobjects.AlertSeverity;
import com.claircore.alerting.domain.model.valueobjects.MetricType;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

class AlertRecommendationCatalogTest {

    @Test
    void hasADistinctRecommendationForEveryMetricAndSeverity() {
        var seen = new HashSet<String>();
        for (MetricType metric : MetricType.values()) {
            for (AlertSeverity severity : AlertSeverity.values()) {
                String text = AlertRecommendationCatalog.recommendationFor(metric, severity);
                assertThat(text).as("%s %s", metric, severity).isNotBlank().isNotEqualTo(AlertRecommendationCatalog.GENERAL);
                assertThat(seen.add(text)).as("duplicate recommendation for %s %s", metric, severity).isTrue();
            }
        }
    }

    @Test
    void fallsBackToTheGeneralRecommendation() {
        assertThat(AlertRecommendationCatalog.recommendationFor(null, AlertSeverity.CRITICAL))
                .isEqualTo(AlertRecommendationCatalog.GENERAL);
        assertThat(AlertRecommendationCatalog.recommendationFor(MetricType.CO2, null))
                .isEqualTo(AlertRecommendationCatalog.GENERAL);
    }

    @Test
    void recommendsVentilationForHighCo2() {
        assertThat(AlertRecommendationCatalog.recommendationFor(MetricType.CO2, AlertSeverity.WARNING))
                .contains("ventila");
    }
}
