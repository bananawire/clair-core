package com.claircore.experimentation.infrastructure.persistence.jpa.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Storage shape of {@code Experiment}; the catalog is seeded by the experimentation migration. */
@Entity
@Table(name = "experiments")
public class ExperimentPersistenceEntity {

    @Id
    @Column(nullable = false, length = 10)
    private String id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private boolean active;

    public ExperimentPersistenceEntity() {
        // JPA
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
