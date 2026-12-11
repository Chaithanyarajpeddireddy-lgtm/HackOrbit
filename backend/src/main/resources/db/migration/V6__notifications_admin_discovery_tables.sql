CREATE TABLE notifications (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    opportunity_id UUID REFERENCES opportunities(id) ON DELETE SET NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    notification_type VARCHAR(48) NOT NULL,
    read_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE notification_preferences (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    email_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    in_app_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    deadline_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    match_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    application_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_notification_prefs_user UNIQUE (user_id)
);

CREATE TABLE discovery_jobs (
    id UUID PRIMARY KEY,
    source_id UUID REFERENCES sources(id) ON DELETE SET NULL,
    job_type VARCHAR(48) NOT NULL,
    status VARCHAR(32) NOT NULL,
    idempotency_key VARCHAR(160) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    records_found INTEGER NOT NULL DEFAULT 0,
    records_created INTEGER NOT NULL DEFAULT 0,
    records_updated INTEGER NOT NULL DEFAULT 0,
    error_message TEXT,
    retry_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_discovery_jobs_idempotency UNIQUE (idempotency_key)
);

CREATE TABLE duplicate_review_queue (
    id UUID PRIMARY KEY,
    source_id UUID REFERENCES sources(id) ON DELETE SET NULL,
    candidate_title VARCHAR(255) NOT NULL,
    candidate_url VARCHAR(512) NOT NULL,
    candidate_payload_json TEXT,
    matched_opportunity_id UUID REFERENCES opportunities(id) ON DELETE SET NULL,
    similarity_score DOUBLE PRECISION NOT NULL,
    status VARCHAR(32) NOT NULL,
    reviewed_by UUID REFERENCES users(id) ON DELETE SET NULL,
    reviewed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE admin_audit_logs (
    id UUID PRIMARY KEY,
    admin_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    action VARCHAR(80) NOT NULL,
    target_type VARCHAR(64) NOT NULL,
    target_id VARCHAR(64),
    details TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_notifications_user_read ON notifications (user_id, read_at, created_at);
CREATE INDEX idx_discovery_jobs_status ON discovery_jobs (status, created_at);
CREATE INDEX idx_dup_review_status ON duplicate_review_queue (status, created_at);
CREATE INDEX idx_admin_audit_created ON admin_audit_logs (created_at);
