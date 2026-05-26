CREATE TABLE reporting.event_report (
    event_id UUID PRIMARY KEY,
    unit_id UUID NOT NULL,
    unit_code VARCHAR(64) NOT NULL,
    unit_name VARCHAR(255) NOT NULL,
    equipment_id UUID NOT NULL,
    equipment_code VARCHAR(64) NOT NULL,
    equipment_name VARCHAR(255) NOT NULL,
    reason_id UUID NOT NULL,
    reason_code VARCHAR(64) NOT NULL,
    reason_name VARCHAR(255) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    burned_volume NUMERIC(18, 3) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    event_status VARCHAR(32) NOT NULL,
    workflow_id UUID,
    workflow_status VARCHAR(32),
    submission_count INTEGER NOT NULL,
    attachment_count INTEGER NOT NULL,
    submitted_at TIMESTAMP WITH TIME ZONE,
    last_workflow_action_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX ix_reporting_event_report_occurred_at
    ON reporting.event_report (occurred_at);

CREATE INDEX ix_reporting_event_report_unit_id
    ON reporting.event_report (unit_id);

CREATE INDEX ix_reporting_event_report_equipment_id
    ON reporting.event_report (equipment_id);

CREATE INDEX ix_reporting_event_report_event_status
    ON reporting.event_report (event_status);

CREATE INDEX ix_reporting_event_report_burned_volume
    ON reporting.event_report (burned_volume);

CREATE INDEX ix_reporting_event_report_workflow_status
    ON reporting.event_report (workflow_status);