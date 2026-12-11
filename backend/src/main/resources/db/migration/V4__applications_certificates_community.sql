CREATE TABLE opportunity_registrations (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    opportunity_id UUID NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
    status VARCHAR(32) NOT NULL,
    team_name VARCHAR(160),
    notes TEXT,
    submitted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    reviewed_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_opp_registrations_user_opp UNIQUE (user_id, opportunity_id)
);

CREATE TABLE registration_documents (
    id UUID PRIMARY KEY,
    registration_id UUID NOT NULL REFERENCES opportunity_registrations(id) ON DELETE CASCADE,
    document_type VARCHAR(80) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_url VARCHAR(512),
    storage_key VARCHAR(255),
    mime_type VARCHAR(120),
    uploaded_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE certificates (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    opportunity_id UUID REFERENCES opportunities(id) ON DELETE SET NULL,
    title VARCHAR(255) NOT NULL,
    issuer VARCHAR(200) NOT NULL,
    certificate_code VARCHAR(80) NOT NULL,
    file_url VARCHAR(512),
    issued_at TIMESTAMP WITH TIME ZONE NOT NULL,
    verification_status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_certificates_code UNIQUE (certificate_code)
);

CREATE TABLE community_posts (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    opportunity_id UUID REFERENCES opportunities(id) ON DELETE SET NULL,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    tags_json TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE community_comments (
    id UUID PRIMARY KEY,
    post_id UUID NOT NULL REFERENCES community_posts(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE community_reactions (
    id UUID PRIMARY KEY,
    post_id UUID NOT NULL REFERENCES community_posts(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    reaction_type VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_community_reactions_post_user UNIQUE (post_id, user_id)
);

CREATE INDEX idx_opp_reg_user ON opportunity_registrations (user_id, status);
CREATE INDEX idx_opp_reg_opp ON opportunity_registrations (opportunity_id);
CREATE INDEX idx_reg_docs_reg ON registration_documents (registration_id);
CREATE INDEX idx_certificates_user ON certificates (user_id, issued_at);
CREATE INDEX idx_comm_posts_created ON community_posts (created_at);
CREATE INDEX idx_comm_comments_post ON community_comments (post_id, created_at);
CREATE INDEX idx_comm_reactions_post ON community_reactions (post_id);
