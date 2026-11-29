package com.claircore.experimentation.domain.model.valueobjects;

import java.util.Arrays;
import java.util.Locale;

/** The six experiments of the experiment-driven lifecycle (Experiment Cards EXP-01 to EXP-06). */
public enum ExperimentKey {
    EXP_01("EXP-01"),
    EXP_02("EXP-02"),
    EXP_03("EXP-03"),
    EXP_04("EXP-04"),
    EXP_05("EXP-05"),
    EXP_06("EXP-06");

    private final String code;

    ExperimentKey(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    /** Accepts {@code EXP-01}, {@code exp-01} or {@code EXP_01}. */
    public static ExperimentKey fromCode(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Experiment id must not be blank");
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT).replace('_', '-');
        return Arrays.stream(values())
                .filter(key -> key.code.equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown experiment: " + value));
    }
}
