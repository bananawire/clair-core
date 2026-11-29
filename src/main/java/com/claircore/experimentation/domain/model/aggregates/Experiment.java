package com.claircore.experimentation.domain.model.aggregates;

import com.claircore.experimentation.domain.model.valueobjects.ExperimentKey;

/** An experiment of the catalog; only active experiments split accounts between A and B. */
public class Experiment {

    private final ExperimentKey key;
    private final String name;
    private final boolean active;

    public Experiment(ExperimentKey key, String name, boolean active) {
        if (key == null) {
            throw new IllegalArgumentException("Experiment key must not be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Experiment name must not be blank");
        }
        this.key = key;
        this.name = name;
        this.active = active;
    }

    public ExperimentKey getKey() { return key; }
    public String getName() { return name; }
    public boolean isActive() { return active; }
}
