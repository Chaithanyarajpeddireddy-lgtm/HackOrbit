CREATE TABLE research_reports (
    id UUID PRIMARY KEY,
    opportunity_id UUID NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
    problem_statement_id UUID REFERENCES problem_statements(id) ON DELETE SET NULL,
    research_type VARCHAR(48) NOT NULL,
    status VARCHAR(32) NOT NULL,
    report_json TEXT,
    model_provider VARCHAR(64),
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    error_summary TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE research_sources (
    id UUID PRIMARY KEY,
    report_id UUID NOT NULL REFERENCES research_reports(id) ON DELETE CASCADE,
    url VARCHAR(512) NOT NULL,
    canonical_url VARCHAR(512),
    title VARCHAR(255) NOT NULL,
    publisher VARCHAR(200),
    source_type VARCHAR(48) NOT NULL,
    published_at TIMESTAMP WITH TIME ZONE,
    accessed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    authority_level VARCHAR(32) NOT NULL
);

CREATE TABLE research_claims (
    id UUID PRIMARY KEY,
    report_id UUID NOT NULL REFERENCES research_reports(id) ON DELETE CASCADE,
    claim_text TEXT NOT NULL,
    claim_type VARCHAR(64) NOT NULL,
    information_class VARCHAR(32) NOT NULL,
    confidence DOUBLE PRECISION NOT NULL,
    verification_status VARCHAR(32) NOT NULL
);

CREATE TABLE claim_sources (
    id UUID PRIMARY KEY,
    claim_id UUID NOT NULL REFERENCES research_claims(id) ON DELETE CASCADE,
    research_source_id UUID NOT NULL REFERENCES research_sources(id) ON DELETE CASCADE,
    support_type VARCHAR(48) NOT NULL
);

CREATE TABLE research_papers (
    id UUID PRIMARY KEY,
    problem_statement_id UUID REFERENCES problem_statements(id) ON DELETE CASCADE,
    title VARCHAR(300) NOT NULL,
    authors_json TEXT,
    abstract TEXT,
    publication_date VARCHAR(40),
    doi VARCHAR(120),
    paper_url VARCHAR(512) NOT NULL,
    publisher VARCHAR(160),
    relevance_explanation TEXT,
    peer_reviewed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE research_jobs (
    id UUID PRIMARY KEY,
    opportunity_id UUID NOT NULL REFERENCES opportunities(id) ON DELETE CASCADE,
    report_id UUID REFERENCES research_reports(id) ON DELETE SET NULL,
    requested_by_user_id UUID REFERENCES users(id) ON DELETE SET NULL,
    job_type VARCHAR(48) NOT NULL,
    status VARCHAR(32) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE,
    completed_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE problem_analyses (
    id UUID PRIMARY KEY,
    problem_statement_id UUID NOT NULL REFERENCES problem_statements(id) ON DELETE CASCADE,
    analysis_json TEXT NOT NULL,
    model_provider VARCHAR(64),
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_problem_analyses_problem UNIQUE (problem_statement_id)
);

CREATE TABLE roadmaps (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    problem_statement_id UUID NOT NULL REFERENCES problem_statements(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    inputs_json TEXT NOT NULL,
    roadmap_json TEXT,
    generated_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE roadmap_stages (
    id UUID PRIMARY KEY,
    roadmap_id UUID NOT NULL REFERENCES roadmaps(id) ON DELETE CASCADE,
    stage_code VARCHAR(4) NOT NULL,
    stage_title VARCHAR(200) NOT NULL,
    stage_order INTEGER NOT NULL,
    applicable BOOLEAN NOT NULL DEFAULT TRUE,
    not_applicable_reason TEXT,
    objective TEXT NOT NULL,
    prerequisites_json TEXT,
    instructions_json TEXT,
    deliverables_json TEXT,
    acceptance_criteria_json TEXT,
    estimated_minutes INTEGER NOT NULL,
    dependency_codes_json TEXT,
    endpoint_refs_json TEXT,
    risks_json TEXT,
    sources_json TEXT,
    CONSTRAINT uk_roadmap_stages_order UNIQUE (roadmap_id, stage_order),
    CONSTRAINT uk_roadmap_stages_code UNIQUE (roadmap_id, stage_code)
);

CREATE TABLE roadmap_tasks (
    id UUID PRIMARY KEY,
    stage_id UUID NOT NULL REFERENCES roadmap_stages(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    task_order INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL,
    estimated_minutes INTEGER NOT NULL,
    dependency_ids_json TEXT,
    technical_notes TEXT,
    endpoint_refs_json TEXT
);

CREATE TABLE project_lab_sessions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    roadmap_id UUID NOT NULL REFERENCES roadmaps(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    target_deadline TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE project_lab_task_updates (
    id UUID PRIMARY KEY,
    session_id UUID NOT NULL REFERENCES project_lab_sessions(id) ON DELETE CASCADE,
    roadmap_task_id UUID NOT NULL REFERENCES roadmap_tasks(id) ON DELETE CASCADE,
    status VARCHAR(32) NOT NULL,
    notes TEXT,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_lab_task_update UNIQUE (session_id, roadmap_task_id)
);

CREATE TABLE project_lab_messages (
    id UUID PRIMARY KEY,
    session_id UUID NOT NULL REFERENCES project_lab_sessions(id) ON DELETE CASCADE,
    role VARCHAR(24) NOT NULL,
    current_stage_code VARCHAR(4),
    task_id UUID,
    message TEXT NOT NULL,
    response_json TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_research_reports_opp ON research_reports (opportunity_id, created_at);
CREATE INDEX idx_research_sources_report ON research_sources (report_id);
CREATE INDEX idx_research_claims_report ON research_claims (report_id);
CREATE INDEX idx_research_papers_problem ON research_papers (problem_statement_id);
CREATE INDEX idx_research_jobs_opp ON research_jobs (opportunity_id, created_at);
CREATE INDEX idx_roadmaps_user ON roadmaps (user_id, updated_at);
CREATE INDEX idx_roadmap_stages_roadmap ON roadmap_stages (roadmap_id, stage_order);
CREATE INDEX idx_roadmap_tasks_stage ON roadmap_tasks (stage_id, task_order);
CREATE INDEX idx_lab_sessions_user ON project_lab_sessions (user_id, updated_at);
CREATE INDEX idx_lab_messages_session ON project_lab_messages (session_id, created_at);
