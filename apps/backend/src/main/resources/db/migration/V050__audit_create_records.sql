CREATE TABLE audit.audit_record (
    id UUID PRIMARY KEY,
    source_module VARCHAR(32) NOT NULL,
    action_type VARCHAR(64) NOT NULL,
    aggregate_type VARCHAR(32) NOT NULL,
    aggregate_id UUID NOT NULL,
    actor_user_id UUID,
    actor_display_name VARCHAR(255),
    actor_email VARCHAR(320),
    correlation_id VARCHAR(120),
    payload_json TEXT NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    recorded_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX ix_audit_record_aggregate ON audit.audit_record (aggregate_type, aggregate_id, occurred_at);
CREATE INDEX ix_audit_record_actor ON audit.audit_record (actor_user_id, occurred_at);
CREATE INDEX ix_audit_record_occurred_at ON audit.audit_record (occurred_at);
CREATE INDEX ix_audit_record_action_type ON audit.audit_record (action_type);
