CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE candidate_profiles (
    user_id VARCHAR(36) PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    full_name VARCHAR(160) NOT NULL,
    phone VARCHAR(40),
    location VARCHAR(120),
    headline VARCHAR(200),
    summary TEXT,
    portfolio_url VARCHAR(500)
);

CREATE TABLE companies (
    id VARCHAR(64) PRIMARY KEY,
    owner_user_id VARCHAR(36) REFERENCES users (id) ON DELETE SET NULL,
    name VARCHAR(180) NOT NULL,
    slug VARCHAR(180) NOT NULL UNIQUE,
    industry VARCHAR(140) NOT NULL,
    location VARCHAR(140) NOT NULL,
    company_size VARCHAR(80),
    description TEXT NOT NULL,
    website VARCHAR(500),
    verification_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    verification_checks_text TEXT,
    open_roles_count INT NOT NULL DEFAULT 0,
    is_sample BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE opportunities (
    id VARCHAR(64) PRIMARY KEY,
    company_id VARCHAR(64) NOT NULL REFERENCES companies (id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    summary TEXT NOT NULL,
    responsibilities_text TEXT NOT NULL,
    required_skills_text TEXT NOT NULL,
    readiness_checklist_text TEXT NOT NULL,
    opportunity_type VARCHAR(40) NOT NULL,
    experience_level VARCHAR(40) NOT NULL,
    location VARCHAR(120) NOT NULL,
    work_mode VARCHAR(40) NOT NULL,
    salary_range VARCHAR(120) NOT NULL,
    salary_min INT NOT NULL DEFAULT 0,
    salary_max INT NOT NULL DEFAULT 0,
    status VARCHAR(32) NOT NULL DEFAULT 'PUBLISHED',
    deadline VARCHAR(120) NOT NULL,
    posted_label VARCHAR(80) NOT NULL,
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    is_sample BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE documents (
    id VARCHAR(64) PRIMARY KEY,
    owner_user_id VARCHAR(36) NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    storage_key VARCHAR(255) NOT NULL UNIQUE,
    original_name VARCHAR(255) NOT NULL,
    mime_type VARCHAR(140) NOT NULL,
    size_bytes BIGINT NOT NULL,
    is_primary_cv BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE saved_opportunities (
    candidate_id VARCHAR(36) NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    opportunity_id VARCHAR(64) NOT NULL REFERENCES opportunities (id) ON DELETE CASCADE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    PRIMARY KEY (candidate_id, opportunity_id)
);

CREATE TABLE applications (
    id VARCHAR(64) PRIMARY KEY,
    opportunity_id VARCHAR(64) NOT NULL REFERENCES opportunities (id) ON DELETE CASCADE,
    candidate_id VARCHAR(36) NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    cv_document_id VARCHAR(64) NOT NULL REFERENCES documents (id),
    applicant_name VARCHAR(160) NOT NULL,
    applicant_email VARCHAR(255) NOT NULL,
    applicant_phone VARCHAR(40) NOT NULL,
    applicant_location VARCHAR(120) NOT NULL,
    portfolio_url VARCHAR(500),
    cover_letter TEXT,
    confirmed_checklist_text TEXT,
    status VARCHAR(32) NOT NULL DEFAULT 'SUBMITTED',
    applied_at TIMESTAMP WITH TIME ZONE NOT NULL,
    is_sample BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE application_events (
    id VARCHAR(64) PRIMARY KEY,
    application_id VARCHAR(64) NOT NULL REFERENCES applications (id) ON DELETE CASCADE,
    actor_user_id VARCHAR(36) REFERENCES users (id) ON DELETE SET NULL,
    old_status VARCHAR(32),
    new_status VARCHAR(32) NOT NULL,
    note TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE reports (
    id VARCHAR(64) PRIMARY KEY,
    reporter_user_id VARCHAR(36) NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    opportunity_id VARCHAR(64) NOT NULL REFERENCES opportunities (id) ON DELETE CASCADE,
    reason VARCHAR(120) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    resolution_note TEXT,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_opportunities_status ON opportunities (status);
CREATE INDEX idx_opportunities_location ON opportunities (location);
CREATE INDEX idx_opportunities_type ON opportunities (opportunity_type);
CREATE INDEX idx_opportunities_company ON opportunities (company_id);
CREATE INDEX idx_applications_candidate ON applications (candidate_id);
CREATE INDEX idx_applications_opportunity ON applications (opportunity_id);
CREATE INDEX idx_documents_owner ON documents (owner_user_id);
CREATE INDEX idx_reports_status ON reports (status);
