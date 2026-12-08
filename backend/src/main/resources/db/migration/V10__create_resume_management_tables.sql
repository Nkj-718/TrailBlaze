-- V10: Resume management and AI resume review

-- 1. User resumes and uploaded versions
CREATE TABLE user_resumes (
    resume_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES users(user_id) ON DELETE CASCADE,

    title VARCHAR(180) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,

    -- Storage location/key, not the actual document binary
    storage_key VARCHAR(1000) NOT NULL UNIQUE,

    file_type VARCHAR(20) NOT NULL,
    mime_type VARCHAR(100) NOT NULL,
    file_size_bytes BIGINT NOT NULL,
    checksum_sha256 VARCHAR(64),

    status VARCHAR(20) NOT NULL DEFAULT 'UPLOADED',
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,

    -- Extracted text and structured information
    extracted_text TEXT,
    parsed_data JSONB NOT NULL DEFAULT '{}'::JSONB,

    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    parsed_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_user_resume_file_type
        CHECK (file_type IN ('PDF', 'DOCX')),

    CONSTRAINT chk_user_resume_file_size
        CHECK (file_size_bytes > 0),

    CONSTRAINT chk_user_resume_status
        CHECK (status IN (
            'UPLOADED', 'PROCESSING', 'PARSED', 'FAILED', 'ARCHIVED'
        )),

    CONSTRAINT chk_user_resume_checksum
        CHECK (
            checksum_sha256 IS NULL
            OR checksum_sha256 ~ '^[0-9a-fA-F]{64}$'
        ),

    CONSTRAINT chk_user_resume_parsed_timestamp
        CHECK (
            status <> 'PARSED'
            OR parsed_at IS NOT NULL
        )
    ),
);


-- Only one primary resume per user
CREATE UNIQUE INDEX uq_user_primary_resume
    ON user_resumes(user_id)
    WHERE is_primary = TRUE;


-- 2. AI-generated resume reviews
CREATE TABLE resume_reviews (
    resume_review_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    resume_id UUID NOT NULL
        REFERENCES user_resumes(resume_id) ON DELETE CASCADE,

    -- Optional link to the Agentic AI workflow execution
    workflow_run_id UUID
        REFERENCES workflow_runs(workflow_run_id) ON DELETE SET NULL,

    -- Optional career role for role-specific resume evaluation
    target_career_role_id UUID
        REFERENCES career_roles(career_role_id) ON DELETE SET NULL,

    review_type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    overall_score NUMERIC(5,2),

    strengths JSONB NOT NULL DEFAULT '[]'::JSONB,
    weaknesses JSONB NOT NULL DEFAULT '[]'::JSONB,
    recommendations JSONB NOT NULL DEFAULT '[]'::JSONB,

    detailed_feedback JSONB NOT NULL DEFAULT '{}'::JSONB,

    model_provider VARCHAR(50),
    model_name VARCHAR(100),
    model_version VARCHAR(80),

    error_message TEXT,

    started_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ,

    CONSTRAINT chk_resume_review_type
        CHECK (review_type IN (
            'GENERAL',
            'ATS_COMPATIBILITY',
            'CONTENT_QUALITY',
            'ROLE_TAILORED'
        )),

    CONSTRAINT chk_resume_review_status
        CHECK (status IN (
            'PENDING', 'RUNNING', 'COMPLETED', 'FAILED'
        )),

    CONSTRAINT chk_resume_review_lifecycle
        CHECK (
            (
                status = 'PENDING'
                AND started_at IS NULL
                AND completed_at IS NULL
            )
            OR
            (
                status = 'RUNNING'
                AND started_at IS NOT NULL
                AND completed_at IS NULL
            )
            OR
            (
                status IN ('COMPLETED', 'FAILED')
                AND started_at IS NOT NULL
                AND completed_at IS NOT NULL
            )
        ),

    CONSTRAINT chk_resume_review_timestamps
        CHECK (
            completed_at IS NULL
            OR (
                started_at IS NOT NULL
                AND completed_at >= started_at
            )
        ),

    CONSTRAINT chk_resume_review_score
        CHECK (
            overall_score IS NULL
            OR (overall_score >= 0 AND overall_score <= 100)
        )
);


-- 3. Indexes
CREATE INDEX idx_user_resumes_user_created
    ON user_resumes(user_id, created_at DESC);

CREATE INDEX idx_user_resumes_status
    ON user_resumes(status);

CREATE INDEX idx_resume_reviews_resume_created
    ON resume_reviews(resume_id, created_at DESC);

CREATE INDEX idx_resume_reviews_workflow
    ON resume_reviews(workflow_run_id);

CREATE INDEX idx_resume_reviews_target_career
    ON resume_reviews(target_career_role_id);

CREATE INDEX idx_resume_reviews_status
    ON resume_reviews(status);
