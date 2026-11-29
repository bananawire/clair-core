-- =============================================================================
-- Experimentation bounded context — THE migration file for this BC.
--
-- One migration SQL file per bounded context. Edit THIS file when the
-- Experimentation schema changes. Versioned migration (V__): runs once per
-- fresh deployment, recorded in flyway_schema_history, checksum-locked
-- afterwards.
--
-- Tables owned by experimentation:
--   * experiments             — catalog of the Experiment Cards EXP-01..EXP-06;
--                               only active experiments split accounts
--   * experiment_assignments  — the stable variant (A control / B treatment)
--                               of one account in one experiment; team
--                               accounts are stored as excluded
--
-- user_id is an ACL boundary into IAM, so no foreign key is declared to users.
-- =============================================================================

CREATE TABLE experiments (
    id      varchar(10)  NOT NULL,
    name    varchar(120) NOT NULL,
    active  boolean      NOT NULL DEFAULT false,
    PRIMARY KEY (id)
);

INSERT INTO experiments (id, name, active) VALUES
    ('EXP-01', 'Alertas con recomendación accionable', true),
    ('EXP-02', 'Hero con encuadre de riesgo en la landing', false),
    ('EXP-03', 'Semáforo con etiqueta de texto', false),
    ('EXP-04', 'Plantillas de reglas en la app móvil', false),
    ('EXP-05', 'Sección metodológica del índice de riesgo', false),
    ('EXP-06', 'Alertas push frente a panel web', false);

CREATE TABLE experiment_assignments (
    id             uuid                        NOT NULL,
    user_id        uuid                        NOT NULL,
    experiment_id  varchar(10)                 NOT NULL REFERENCES experiments (id),
    variant        varchar(1)                  NOT NULL CHECK (variant IN ('A', 'B')),
    excluded       boolean                     NOT NULL DEFAULT false,
    created_at     timestamp(6) with time zone NOT NULL,
    updated_at     timestamp(6) with time zone NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_experiment_assignment_user_experiment UNIQUE (user_id, experiment_id)
);

CREATE INDEX idx_experiment_assignment_experiment_variant ON experiment_assignments (experiment_id, variant);
