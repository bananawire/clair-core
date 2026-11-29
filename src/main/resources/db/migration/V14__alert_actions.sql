-- =============================================================================
-- Alerting schema extension for EXP-01 (alerts with an actionable recommendation).
--
-- Adds alert_actions: the account confirmed it followed the recommendation of
-- an alert ("Ya lo hice"). alert_id is unique, so a second confirmation is a
-- conflict (409), and seconds_since_emitted feeds measures M-01 and M-11.
-- Does not edit V1–V13.
-- =============================================================================

CREATE TABLE alert_actions (
    id                     uuid                        NOT NULL,
    alert_id               uuid                        NOT NULL,
    user_id                uuid                        NOT NULL,
    seconds_since_emitted  bigint                      NOT NULL CHECK (seconds_since_emitted >= 0),
    created_at             timestamp(6) with time zone NOT NULL,
    updated_at             timestamp(6) with time zone NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_alert_actions_alert UNIQUE (alert_id)
);

CREATE INDEX idx_alert_actions_user ON alert_actions (user_id);
