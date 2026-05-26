CREATE TABLE workflow.workflow_instance (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    status VARCHAR(32) NOT NULL,
    submission_count INTEGER NOT NULL,
    last_action_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_workflow_instance_event UNIQUE (event_id)
);

CREATE TABLE workflow.workflow_decision_history (
    id UUID PRIMARY KEY,
    workflow_instance_id UUID NOT NULL,
    event_id UUID NOT NULL,
    action_type VARCHAR(32) NOT NULL,
    from_status VARCHAR(32),
    to_status VARCHAR(32) NOT NULL,
    actor_user_id UUID NOT NULL,
    actor_display_name VARCHAR(255) NOT NULL,
    actor_email VARCHAR(320) NOT NULL,
    justification VARCHAR(2000) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_workflow_decision_instance
        FOREIGN KEY (workflow_instance_id)
        REFERENCES workflow.workflow_instance (id)
);

CREATE INDEX ix_workflow_decision_history_event_id
    ON workflow.workflow_decision_history (event_id);

CREATE INDEX ix_workflow_decision_history_instance_created_at
    ON workflow.workflow_decision_history (workflow_instance_id, created_at);