CREATE TABLE IF NOT EXISTS event.event_attachment (
    id UUID PRIMARY KEY,
    event_id UUID NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    normalized_file_name VARCHAR(255) NOT NULL,
    file_extension VARCHAR(16) NOT NULL,
    content_type VARCHAR(255) NOT NULL,
    size_bytes BIGINT NOT NULL,
    version_number INTEGER NOT NULL,
    object_key VARCHAR(500) NOT NULL,
    uploaded_by_user_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_event_attachment_event
        FOREIGN KEY (event_id) REFERENCES event.flaring_event (id),
    CONSTRAINT uk_event_attachment_object_key UNIQUE (object_key),
    CONSTRAINT uk_event_attachment_version UNIQUE (event_id, normalized_file_name, version_number)
);

CREATE INDEX IF NOT EXISTS idx_event_attachment_event_id ON event.event_attachment (event_id);
CREATE INDEX IF NOT EXISTS idx_event_attachment_created_at ON event.event_attachment (created_at);