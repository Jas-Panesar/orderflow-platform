CREATE TABLE notification_record (
    id UUID PRIMARY KEY,
    source_event_id UUID NOT NULL UNIQUE,
    order_id UUID NOT NULL,
    outcome VARCHAR(20) NOT NULL,
    message VARCHAR(200) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_notification_created_at ON notification_record (created_at DESC);
