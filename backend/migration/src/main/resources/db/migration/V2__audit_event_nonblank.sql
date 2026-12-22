-- Keep V1 intact. Validate existing rows as well as new writes.
ALTER TABLE audit_event
    ADD CONSTRAINT audit_action_nonblank CHECK (action ~ '[^[:space:]]'),
    ADD CONSTRAINT audit_entity_type_nonblank CHECK (entity_type ~ '[^[:space:]]');
