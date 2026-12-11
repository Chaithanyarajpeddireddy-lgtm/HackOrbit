ALTER TABLE users ADD COLUMN enabled BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE users ADD COLUMN bio TEXT;
ALTER TABLE users ADD COLUMN avatar_url VARCHAR(512);
ALTER TABLE users ADD COLUMN location VARCHAR(160);
ALTER TABLE users ADD COLUMN interests_json TEXT;
ALTER TABLE users ADD COLUMN personal_info_json TEXT;

CREATE TABLE skills (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    slug VARCHAR(100) NOT NULL,
    category VARCHAR(80) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_skills_slug UNIQUE (slug)
);

CREATE TABLE user_skills (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    skill_id UUID NOT NULL REFERENCES skills(id) ON DELETE CASCADE,
    proficiency_level VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_user_skills_user_skill UNIQUE (user_id, skill_id)
);

CREATE TABLE user_preferences (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    preferred_modes_json TEXT,
    preferred_categories_json TEXT,
    preferred_countries_json TEXT,
    preferred_opportunity_types_json TEXT,
    min_prize NUMERIC(14, 2),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_user_preferences_user UNIQUE (user_id)
);

CREATE TABLE sources (
    id UUID PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    base_url VARCHAR(512) NOT NULL,
    source_type VARCHAR(48) NOT NULL,
    access_method VARCHAR(64) NOT NULL,
    terms_url VARCHAR(512),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    rate_limit_policy VARCHAR(255),
    health_status VARCHAR(32) NOT NULL,
    last_checked_at TIMESTAMP WITH TIME ZONE,
    last_success_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE opportunities (
    id UUID PRIMARY KEY,
    opportunity_type VARCHAR(32) NOT NULL,
    title VARCHAR(255) NOT NULL,
    normalized_title VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(80) NOT NULL,
    official_url VARCHAR(512) NOT NULL,
    registration_url VARCHAR(512),
    event_status VARCHAR(32) NOT NULL,
    registration_status VARCHAR(32) NOT NULL,
    participation_mode VARCHAR(32) NOT NULL,
    country_code VARCHAR(8),
    country_name VARCHAR(120),
    city VARCHAR(120),
    venue VARCHAR(255),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    coordinates_verified BOOLEAN NOT NULL DEFAULT FALSE,
    registration_start TIMESTAMP WITH TIME ZONE,
    registration_deadline TIMESTAMP WITH TIME ZONE,
    event_start TIMESTAMP WITH TIME ZONE,
    event_end TIMESTAMP WITH TIME ZONE,
    prize_amount NUMERIC(14, 2),
    prize_currency VARCHAR(16),
    eligibility_json TEXT,
    team_size_min INTEGER,
    team_size_max INTEGER,
    judging_criteria_json TEXT,
    required_skills_json TEXT,
    verification_status VARCHAR(32) NOT NULL,
    last_verified_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE event_sources (
    id UUID PRIMARY KEY,
    opportunity_id UUID NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
    source_id UUID NOT NULL REFERENCES sources(id) ON DELETE CASCADE,
    source_url VARCHAR(512) NOT NULL,
    external_event_id VARCHAR(255) NOT NULL,
    first_seen_at TIMESTAMP WITH TIME ZONE NOT NULL,
    last_seen_at TIMESTAMP WITH TIME ZONE NOT NULL,
    extracted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    source_confidence DOUBLE PRECISION NOT NULL,
    is_official_source BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_event_sources_source_external UNIQUE (source_id, external_event_id)
);

CREATE TABLE saved_opportunities (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    opportunity_id UUID NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_saved_opportunities_user_opp UNIQUE (user_id, opportunity_id)
);

CREATE TABLE organizations (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    normalized_name VARCHAR(200) NOT NULL,
    website VARCHAR(512),
    description TEXT,
    industry VARCHAR(120),
    profile_status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE opportunity_organizations (
    id UUID PRIMARY KEY,
    opportunity_id UUID NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
    organization_id UUID NOT NULL REFERENCES organizations(id) ON DELETE CASCADE,
    relationship_type VARCHAR(32) NOT NULL,
    evidence_source_id UUID REFERENCES event_sources(id) ON DELETE SET NULL
);

CREATE TABLE people (
    id UUID PRIMARY KEY,
    name VARCHAR(160) NOT NULL,
    professional_title VARCHAR(200),
    biography TEXT,
    organization_name VARCHAR(200),
    public_profile_url VARCHAR(512),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE opportunity_people (
    id UUID PRIMARY KEY,
    opportunity_id UUID NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
    person_id UUID NOT NULL REFERENCES people(id) ON DELETE CASCADE,
    event_role VARCHAR(32) NOT NULL,
    evidence_source_id UUID REFERENCES event_sources(id) ON DELETE SET NULL
);

CREATE TABLE problem_statements (
    id UUID PRIMARY KEY,
    opportunity_id UUID NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    official_description TEXT NOT NULL,
    normalized_description TEXT,
    category VARCHAR(80),
    track_name VARCHAR(160),
    source_url VARCHAR(512),
    verification_status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE event_change_history (
    id UUID PRIMARY KEY,
    opportunity_id UUID NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
    field_name VARCHAR(100) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    source_url VARCHAR(512),
    changed_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_opportunities_type_status ON opportunities (opportunity_type, event_status, registration_status);
CREATE INDEX idx_opportunities_country_mode ON opportunities (country_code, participation_mode);
CREATE INDEX idx_opportunities_category ON opportunities (category);
CREATE INDEX idx_opportunities_deadline ON opportunities (registration_deadline);
CREATE INDEX idx_opportunities_updated ON opportunities (updated_at);
CREATE INDEX idx_event_sources_opp ON event_sources (opportunity_id);
CREATE INDEX idx_saved_opp_user ON saved_opportunities (user_id);
CREATE INDEX idx_change_history_opp ON event_change_history (opportunity_id, changed_at);
CREATE INDEX idx_problem_statements_opp ON problem_statements (opportunity_id);
