CREATE TABLE webhook_events (
    id UUID PRIMARY KEY,
    event_id VARCHAR(128) NOT NULL UNIQUE,
    target_url TEXT NOT NULL,
    payload TEXT NOT NULL,
    signature VARCHAR(64) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'PROCESSING', 'DELIVERED', 'DEAD_LETTER')),
    attempt_count INT NOT NULL DEFAULT 0
        CHECK (attempt_count >= 0),
    max_attempts INT NOT NULL DEFAULT 5
        CHECK (max_attempts >= 1),
    next_retry_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    last_error TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_webhook_events_status_next_retry
    ON webhook_events (status, next_retry_at);

