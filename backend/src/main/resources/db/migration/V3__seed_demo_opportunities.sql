-- Seed canonical skills catalog
INSERT INTO skills (id, name, slug, category, created_at) VALUES
('11111111-1111-1111-1111-111111111001', 'Java', 'java', 'Backend', '2026-12-11T00:00:00Z'),
('11111111-1111-1111-1111-111111111002', 'Spring Boot', 'spring-boot', 'Backend', '2026-12-11T00:00:00Z'),
('11111111-1111-1111-1111-111111111003', 'React', 'react', 'Frontend', '2026-12-11T00:00:00Z'),
('11111111-1111-1111-1111-111111111004', 'TypeScript', 'typescript', 'Frontend', '2026-12-11T00:00:00Z'),
('11111111-1111-1111-1111-111111111005', 'Three.js', 'three-js', '3D & Graphics', '2026-12-11T00:00:00Z'),
('11111111-1111-1111-1111-111111111006', 'PostgreSQL', 'postgresql', 'Database', '2026-12-11T00:00:00Z'),
('11111111-1111-1111-1111-111111111007', 'Python', 'python', 'AI/ML', '2026-12-11T00:00:00Z'),
('11111111-1111-1111-1111-111111111008', 'AI / LLM Engineering', 'ai-llm', 'AI/ML', '2026-12-11T00:00:00Z');

-- Seed permitted fixture source
INSERT INTO sources (id, name, base_url, source_type, access_method, terms_url, enabled, rate_limit_policy, health_status, last_checked_at, last_success_at, created_at, updated_at) VALUES
('22222222-2222-2222-2222-222222222001', 'HackOrbit Curated Demo Fixtures', 'https://hackorbit.example/fixtures', 'MANUAL_IMPORT', 'CURATED_FIXTURE', 'https://hackorbit.example/terms', TRUE, '60 rpm', 'HEALTHY', '2026-12-11T10:00:00Z', '2026-12-11T10:00:00Z', '2026-12-11T00:00:00Z', '2026-12-11T00:00:00Z');

-- Seed opportunities (4 demo hackathons from demo.md + 1 conference + 1 competition)
INSERT INTO opportunities (
    id, opportunity_type, title, normalized_title, description, category, official_url, registration_url,
    event_status, registration_status, participation_mode, country_code, country_name, city, venue,
    latitude, longitude, coordinates_verified, registration_start, registration_deadline, event_start, event_end,
    prize_amount, prize_currency, eligibility_json, team_size_min, team_size_max, judging_criteria_json, required_skills_json,
    verification_status, last_verified_at, created_at, updated_at
) VALUES
(
    '33333333-3333-3333-3333-333333333001', 'HACKATHON',
    'Andhra Pradesh AI & Civic Tech Hack (DEMO-IN-001)', 'andhra pradesh ai civic tech hack demo-in-001',
    'Synthetic demo fixture: 36-hour in-person AI and civic infrastructure hackathon hosted in Vijayawada, India.',
    'AI', 'https://example.org/demo-in-001', 'https://example.org/demo-in-001/register',
    'UPCOMING', 'OPEN', 'IN_PERSON', 'IN', 'India', 'Vijayawada', 'KL Innovation Campus',
    16.5062, 80.6480, TRUE, '2026-12-01T00:00:00Z', '2026-12-28T18:29:00Z', '2027-01-10T03:30:00Z', '2027-01-11T15:30:00Z',
    250000.00, 'INR', '{"audiences":["Students","Developers"],"regions":["India"]}', 2, 4,
    '["Innovation","Technical Execution","Real-world Impact","Demo Quality"]', '["java","spring-boot","react","ai-llm"]',
    'VERIFIED_OFFICIAL', '2026-12-11T10:00:00Z', '2026-12-10T08:00:00Z', '2026-12-11T10:00:00Z'
),
(
    '33333333-3333-3333-3333-333333333002', 'HACKATHON',
    'Bay Area Autonomous Agents Summit Hack (DEMO-GL-002)', 'bay area autonomous agents summit hack demo-gl-002',
    'Synthetic demo fixture: International in-person agentic AI hackathon in San Francisco with verified venue coordinates.',
    'AI', 'https://example.org/demo-gl-002', 'https://example.org/demo-gl-002/register',
    'UPCOMING', 'OPEN', 'IN_PERSON', 'US', 'United States', 'San Francisco', 'Pier 27 Innovation Hall',
    37.7749, -122.4194, TRUE, '2026-12-05T00:00:00Z', '2027-01-15T07:59:00Z', '2027-01-24T17:00:00Z', '2027-01-26T02:00:00Z',
    25000.00, 'USD', '{"audiences":["All Builders"],"regions":["Global"]}', 1, 4,
    '["Agent Reliability","Evidence Grounding","UX"]', '["python","ai-llm","typescript","postgresql"]',
    'VERIFIED_OFFICIAL', '2026-12-11T10:00:00Z', '2026-12-10T08:00:00Z', '2026-12-11T09:30:00Z'
),
(
    '33333333-3333-3333-3333-333333333003', 'HACKATHON',
    'Global Open Web & 3D Cloud Challenge (DEMO-ON-003)', 'global open web 3d cloud challenge demo-on-003',
    'Synthetic demo fixture: Fully online global hackathon; intentionally has no physical coordinates.',
    'Web3D', 'https://example.org/demo-on-003', 'https://example.org/demo-on-003/register',
    'UPCOMING', 'OPEN', 'ONLINE', NULL, NULL, NULL, NULL,
    NULL, NULL, FALSE, '2026-12-01T00:00:00Z', '2027-01-05T23:59:00Z', '2027-01-08T00:00:00Z', '2027-01-20T23:59:00Z',
    10000.00, 'USD', '{"audiences":["Open Global"],"regions":["Global"]}', 1, 5,
    '["3D Performance","Accessibility","Code Quality"]', '["react","typescript","three-js"]',
    'VERIFIED_OFFICIAL', '2026-12-11T10:00:00Z', '2026-12-10T08:00:00Z', '2026-12-11T08:00:00Z'
),
(
    '33333333-3333-3333-3333-333333333004', 'HACKATHON',
    'Campus FinTech & Security Sprint (DEMO-COL-004)', 'campus fintech security sprint demo-col-004',
    'Synthetic demo fixture: Hybrid college hackathon whose exact venue coordinates are not yet verified.',
    'FinTech', 'https://example.org/demo-col-004', 'https://example.org/demo-col-004/register',
    'UPCOMING', 'NOT_OPEN', 'HYBRID', 'IN', 'India', 'Hyderabad', NULL,
    NULL, NULL, FALSE, '2026-12-20T00:00:00Z', '2027-02-01T18:29:00Z', '2027-02-14T04:00:00Z', '2027-02-15T14:00:00Z',
    100000.00, 'INR', '{"audiences":["College Students"],"regions":["India"]}', 2, 3,
    '["Security","Scalability","Presentation"]', '["java","spring-boot","postgresql"]',
    'VERIFIED_SECONDARY', '2026-12-11T10:00:00Z', '2026-12-10T08:00:00Z', '2026-12-10T12:00:00Z'
),
(
    '33333333-3333-3333-3333-333333333005', 'CONFERENCE',
    'DevSystems & Cloud Native Summit India (DEMO-CONF-001)', 'devsystems cloud native summit india demo-conf-001',
    'Synthetic demo fixture: Developer engineering conference featuring distributed systems, Java, and AI infra tracks.',
    'Cloud', 'https://example.org/demo-conf-001', 'https://example.org/demo-conf-001/tickets',
    'UPCOMING', 'OPEN', 'IN_PERSON', 'IN', 'India', 'Bengaluru', 'BIEC Convention Center',
    13.0623, 77.4748, TRUE, '2026-12-01T00:00:00Z', '2027-01-25T18:29:00Z', '2027-02-05T03:30:00Z', '2027-02-06T12:30:00Z',
    0.00, 'INR', '{"audiences":["Engineers","Students"]}', 1, 1,
    '[]', '["java","spring-boot","postgresql"]',
    'VERIFIED_OFFICIAL', '2026-12-11T10:00:00Z', '2026-12-10T08:00:00Z', '2026-12-11T07:00:00Z'
),
(
    '33333333-3333-3333-3333-333333333006', 'COMPETITION',
    'Open Climate Data Forecasting Challenge (DEMO-COMP-001)', 'open climate data forecasting challenge demo-comp-001',
    'Synthetic demo fixture: Online algorithmic and ML forecasting competition with reproducible benchmark scoring.',
    'Data Science', 'https://example.org/demo-comp-001', 'https://example.org/demo-comp-001/enter',
    'UPCOMING', 'OPEN', 'ONLINE', NULL, NULL, NULL, NULL,
    NULL, NULL, FALSE, '2026-12-01T00:00:00Z', '2027-02-28T23:59:00Z', '2026-12-01T00:00:00Z', '2027-02-28T23:59:00Z',
    15000.00, 'USD', '{"audiences":["Data Scientists","Students"]}', 1, 3,
    '["RMSE Score","Reproducibility","Feature Engineering"]', '["python","ai-llm"]',
    'VERIFIED_OFFICIAL', '2026-12-11T10:00:00Z', '2026-12-10T08:00:00Z', '2026-12-11T06:00:00Z'
);

-- Seed provenance links
INSERT INTO event_sources (id, opportunity_id, source_id, source_url, external_event_id, first_seen_at, last_seen_at, extracted_at, source_confidence, is_official_source) VALUES
('44444444-4444-4444-4444-444444444001', '33333333-3333-3333-3333-333333333001', '22222222-2222-2222-2222-222222222001', 'https://example.org/demo-in-001', 'DEMO-IN-001', '2026-12-10T08:00:00Z', '2026-12-11T10:00:00Z', '2026-12-11T10:00:00Z', 0.99, TRUE),
('44444444-4444-4444-4444-444444444002', '33333333-3333-3333-3333-333333333002', '22222222-2222-2222-2222-222222222001', 'https://example.org/demo-gl-002', 'DEMO-GL-002', '2026-12-10T08:00:00Z', '2026-12-11T10:00:00Z', '2026-12-11T10:00:00Z', 0.99, TRUE),
('44444444-4444-4444-4444-444444444003', '33333333-3333-3333-3333-333333333003', '22222222-2222-2222-2222-222222222001', 'https://example.org/demo-on-003', 'DEMO-ON-003', '2026-12-10T08:00:00Z', '2026-12-11T10:00:00Z', '2026-12-11T10:00:00Z', 0.99, TRUE),
('44444444-4444-4444-4444-444444444004', '33333333-3333-3333-3333-333333333004', '22222222-2222-2222-2222-222222222001', 'https://example.org/demo-col-004', 'DEMO-COL-004', '2026-12-10T08:00:00Z', '2026-12-11T10:00:00Z', '2026-12-11T10:00:00Z', 0.85, FALSE),
('44444444-4444-4444-4444-444444444005', '33333333-3333-3333-3333-333333333005', '22222222-2222-2222-2222-222222222001', 'https://example.org/demo-conf-001', 'DEMO-CONF-001', '2026-12-10T08:00:00Z', '2026-12-11T10:00:00Z', '2026-12-11T10:00:00Z', 0.98, TRUE),
('44444444-4444-4444-4444-444444444006', '33333333-3333-3333-3333-333333333006', '22222222-2222-2222-2222-222222222001', 'https://example.org/demo-comp-001', 'DEMO-COMP-001', '2026-12-10T08:00:00Z', '2026-12-11T10:00:00Z', '2026-12-11T10:00:00Z', 0.98, TRUE);

-- Seed organizations & links
INSERT INTO organizations (id, name, normalized_name, website, description, industry, profile_status, created_at, updated_at) VALUES
('55555555-5555-5555-5555-555555555001', 'CivicTech Foundation India', 'civictech foundation india', 'https://example.org/civictech', 'Synthetic demo organizer supporting open civic infrastructure hackathons.', 'Civic Technology', 'VERIFIED_OFFICIAL', '2026-12-11T00:00:00Z', '2026-12-11T00:00:00Z'),
('55555555-5555-5555-5555-555555555002', 'OpenAgents Consortium', 'openagents consortium', 'https://example.org/openagents', 'Synthetic demo sponsor advancing verifiable AI tooling.', 'Artificial Intelligence', 'VERIFIED_OFFICIAL', '2026-12-11T00:00:00Z', '2026-12-11T00:00:00Z');

INSERT INTO opportunity_organizations (id, opportunity_id, organization_id, relationship_type, evidence_source_id) VALUES
('66666666-6666-6666-6666-666666666001', '33333333-3333-3333-3333-333333333001', '55555555-5555-5555-5555-555555555001', 'ORGANIZER', '44444444-4444-4444-4444-444444444001'),
('66666666-6666-6666-6666-666666666002', '33333333-3333-3333-3333-333333333001', '55555555-5555-5555-5555-555555555002', 'SPONSOR', '44444444-4444-4444-4444-444444444001'),
('66666666-6666-6666-6666-666666666003', '33333333-3333-3333-3333-333333333002', '55555555-5555-5555-5555-555555555002', 'ORGANIZER', '44444444-4444-4444-4444-444444444002');

-- Seed people & links
INSERT INTO people (id, name, professional_title, biography, organization_name, public_profile_url, created_at, updated_at) VALUES
('77777777-7777-7777-7777-777777777001', 'Dr. Ananya Rao', 'Principal Civic AI Architect', 'Publicly profiled researcher focusing on multilingual public service workflows.', 'CivicTech Foundation India', 'https://example.org/people/ananya-rao', '2026-12-11T00:00:00Z', '2026-12-11T00:00:00Z'),
('77777777-7777-7777-7777-777777777002', 'Marcus Chen', 'Staff Distributed Systems Engineer', 'Speaker and hackathon mentor specializing in fault-tolerant pipelines.', 'OpenAgents Consortium', 'https://example.org/people/marcus-chen', '2026-12-11T00:00:00Z', '2026-12-11T00:00:00Z');

INSERT INTO opportunity_people (id, opportunity_id, person_id, event_role, evidence_source_id) VALUES
('88888888-8888-8888-8888-888888888001', '33333333-3333-3333-3333-333333333001', '77777777-7777-7777-7777-777777777001', 'JUDGE', '44444444-4444-4444-4444-444444444001'),
('88888888-8888-8888-8888-888888888002', '33333333-3333-3333-3333-333333333001', '77777777-7777-7777-7777-777777777002', 'MENTOR', '44444444-4444-4444-4444-444444444001');

-- Seed official problem statements
INSERT INTO problem_statements (id, opportunity_id, title, official_description, normalized_description, category, track_name, source_url, verification_status, created_at, updated_at) VALUES
('99999999-9999-9999-9999-999999999001', '33333333-3333-3333-3333-333333333001',
 'Verifiable Citizen Grievance Triage & Routing',
 'Build a multilingual civic grievance triage system that preserves original citizen submissions, cites official municipal policy clauses, and routes verified issues without fabricating timelines.',
 'Multilingual civic grievance triage system with policy citation and routing.',
 'AI', 'Civic Intelligence', 'https://example.org/demo-in-001/problems/civic-triage', 'VERIFIED_OFFICIAL', '2026-12-11T00:00:00Z', '2026-12-11T00:00:00Z'),
('99999999-9999-9999-9999-999999999002', '33333333-3333-3333-3333-333333333002',
 'Source-Grounded Multi-Agent Code Review Assistant',
 'Design an autonomous engineering review workflow that flags security regressions and cites exact specification lines without hallucinating repository symbols.',
 'Autonomous engineering review workflow with exact specification citations.',
 'AI', 'Developer Productivity', 'https://example.org/demo-gl-002/problems/agent-review', 'VERIFIED_OFFICIAL', '2026-12-11T00:00:00Z', '2026-12-11T00:00:00Z');

-- Seed sample change history entry
INSERT INTO event_change_history (id, opportunity_id, field_name, old_value, new_value, source_url, changed_at) VALUES
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaa001', '33333333-3333-3333-3333-333333333001',
 'registration_deadline', '2026-12-24T18:29:00Z', '2026-12-28T18:29:00Z', 'https://example.org/demo-in-001', '2026-12-11T10:00:00Z');
