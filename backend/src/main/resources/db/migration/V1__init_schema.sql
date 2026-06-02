CREATE TABLE app_users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role VARCHAR(32) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE field_notes (
    id UUID PRIMARY KEY,
    client_id VARCHAR(64) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    raw_text TEXT NOT NULL,
    summary TEXT,
    category VARCHAR(32) NOT NULL,
    priority VARCHAR(16) NOT NULL,
    location_label VARCHAR(255),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    media_object_key VARCHAR(512),
    media_url VARCHAR(1024),
    media_type VARCHAR(64),
    sync_state VARCHAR(16) NOT NULL,
    processing_status VARCHAR(16) NOT NULL DEFAULT 'COMPLETED',
    processing_error TEXT,
    ai_structured BOOLEAN NOT NULL DEFAULT FALSE,
    created_by UUID REFERENCES app_users(id),
    captured_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE note_action_items (
    note_id UUID NOT NULL REFERENCES field_notes(id) ON DELETE CASCADE,
    action_item VARCHAR(500) NOT NULL
);

CREATE INDEX idx_field_notes_processing_status ON field_notes(processing_status);
CREATE INDEX idx_field_notes_created_by ON field_notes(created_by);
CREATE INDEX idx_field_notes_captured_at ON field_notes(captured_at DESC);

CREATE TABLE processing_dead_letters (
    id UUID PRIMARY KEY,
    note_id UUID,
    client_id VARCHAR(64),
    payload TEXT NOT NULL,
    error_message TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
