CREATE TABLE stock_item (
    sku VARCHAR(40) PRIMARY KEY,
    available INTEGER NOT NULL CHECK (available >= 0)
);
CREATE TABLE processed_order_event (
    event_id UUID PRIMARY KEY,
    processed_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE inventory_outbox_event (
    id UUID PRIMARY KEY,
    source_event_id UUID NOT NULL UNIQUE,
    order_id UUID NOT NULL,
    sku VARCHAR(40) NOT NULL,
    quantity INTEGER NOT NULL,
    reserved BOOLEAN NOT NULL,
    reason VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    published_at TIMESTAMPTZ
);
CREATE INDEX idx_inventory_outbox_unpublished ON inventory_outbox_event (created_at) WHERE published_at IS NULL;
INSERT INTO stock_item (sku, available) VALUES
    ('COFFEE-MUG', 25),
    ('KEYBOARD-01', 8),
    ('MONITOR-27', 3);
