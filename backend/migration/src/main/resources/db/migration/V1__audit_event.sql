CREATE TABLE audit_event (
    id uuid PRIMARY KEY,
    actor_id uuid NOT NULL,
    action varchar(80) NOT NULL CHECK (length(trim(action)) > 0),
    entity_type varchar(64) NOT NULL CHECK (length(trim(entity_type)) > 0),
    entity_id uuid NOT NULL,
    correlation_id uuid NOT NULL,
    occurred_at timestamptz NOT NULL DEFAULT CURRENT_TIMESTAMP,
    metadata jsonb NOT NULL DEFAULT '{}'::jsonb CHECK (jsonb_typeof(metadata) = 'object')
);

CREATE INDEX audit_event_entity_time ON audit_event (entity_type, entity_id, occurred_at);
CREATE INDEX audit_event_correlation ON audit_event (correlation_id);
