package com.claircore.alerting.domain.services;

import com.claircore.alerting.domain.model.valueobjects.AlertSeverity;
import com.claircore.alerting.domain.model.valueobjects.MetricType;

import java.util.EnumMap;
import java.util.Map;

/**
 * One concrete action per metric and severity (work item TB-T09). The text lives in the backend so
 * the web app, the mobile app and push notifications show the same recommendation (TB-WS-TS-03).
 */
public final class AlertRecommendationCatalog {

    public static final String GENERAL =
            "Revisa el espacio y, si el valor sigue alto en 15 minutos, ventila o aléjate de la fuente.";

    private static final Map<MetricType, Map<AlertSeverity, String>> CATALOG = new EnumMap<>(MetricType.class);

    static {
        put(MetricType.CO2,
                "CO₂ muy alto: abre puertas y ventanas ahora y sal del ambiente si sientes dolor de cabeza o somnolencia.",
                "CO₂ elevado: abre ventanas o enciende la ventilación por 10 minutos.",
                "CO₂ en aumento: entreabre una ventana para renovar el aire.");
        put(MetricType.PM25,
                "PM2.5 muy alto: cierra ventanas, enciende el purificador si tienes uno y evita actividad física en el espacio.",
                "PM2.5 elevado: cierra ventanas hacia la calle y evita cocinar o fumar en el ambiente.",
                "PM2.5 en aumento: identifica la fuente de polvo o humo y aléjala del espacio.");
        put(MetricType.TEMPERATURE,
                "Calor extremo: hidrátate, refresca el ambiente y protege a niños y adultos mayores del golpe de calor.",
                "Temperatura alta: ventila en las horas frescas y bebe agua con frecuencia.",
                "Temperatura en aumento: cierra cortinas en las horas de sol directo.");
        put(MetricType.HUMIDITY,
                "Humedad muy alta: ventila y seca superficies para evitar moho; revisa recipientes con agua estancada.",
                "Humedad elevada: abre ventanas o usa un deshumedecedor por 30 minutos.",
                "Humedad en aumento: evita secar ropa dentro del espacio.");
        put(MetricType.RAINFALL,
                "Lluvia intensa: aleja objetos de valor del suelo y prepara la evacuación si vives cerca de una quebrada.",
                "Lluvia fuerte: revisa canaletas y desagües para evitar acumulación de agua.",
                "Lluvia registrada: vacía recipientes al aire libre para evitar criaderos de zancudos.");
        put(MetricType.WATER_LEVEL,
                "Nivel de agua crítico: corta la electricidad de la zona afectada y ponte a salvo.",
                "Nivel de agua alto: retira el agua acumulada y revisa el drenaje.",
                "Agua acumulada: elimina el agua estancada para evitar criaderos de dengue.");
    }

    private AlertRecommendationCatalog() {
    }

    private static void put(MetricType metric, String critical, String warning, String low) {
        var bySeverity = new EnumMap<AlertSeverity, String>(AlertSeverity.class);
        bySeverity.put(AlertSeverity.CRITICAL, critical);
        bySeverity.put(AlertSeverity.WARNING, warning);
        bySeverity.put(AlertSeverity.LOW, low);
        CATALOG.put(metric, bySeverity);
    }

    /** @return the recommendation for the pair, or {@link #GENERAL} when the catalog has none */
    public static String recommendationFor(MetricType metric, AlertSeverity severity) {
        if (metric == null || severity == null) {
            return GENERAL;
        }
        return CATALOG.getOrDefault(metric, Map.of()).getOrDefault(severity, GENERAL);
    }
}
