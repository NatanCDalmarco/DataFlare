CREATE TABLE IF NOT EXISTS event.flaring_event (
    id UUID PRIMARY KEY,
    unit_id UUID NOT NULL,
    equipment_id UUID NOT NULL,
    reason_id UUID NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    burned_volume NUMERIC(18, 3) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_by_user_id UUID NOT NULL,
    updated_by_user_id UUID NOT NULL,
    submitted_by_user_id UUID,
    submitted_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_event_flaring_event_status ON event.flaring_event (status);
CREATE INDEX IF NOT EXISTS idx_event_flaring_event_occurred_at ON event.flaring_event (occurred_at);
CREATE INDEX IF NOT EXISTS idx_event_flaring_event_unit_id ON event.flaring_event (unit_id);
CREATE INDEX IF NOT EXISTS idx_event_flaring_event_equipment_id ON event.flaring_event (equipment_id);