-- V9: Agentic AI workflow execution and history

-- 1. Complete workflow execution records
CREATE TABLE workflow_runs (
    workflow_run_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES users(user_id) ON DELETE CASCADE,

    workflow_type VARCHAR(50) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    -- Identifies the workflow request across services
    correlation_id UUID NOT NULL DEFAULT gen_random_uuid(),

    -- Optional request deduplication key
    idempotency_key VARCHAR(150),

    input_context JSONB NOT NULL DEFAULT '{}'::JSONB,
    output_result JSONB,

    error_message TEXT,

    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_workflow_run_type
        CHECK (workflow_type IN (
            'CAREER_RECOMMENDATION',
            'ROADMAP_GENERATION',
            'NODE_EXPLANATION',
            'AI_MENTOR',
            'MARKET_INSIGHTS',
            'RESUME_REVIEW',
            'MOCK_INTERVIEW',
            'MOCK_TEST'
        )),

    CONSTRAINT chk_workflow_run_status
        CHECK (status IN (
            'PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED'
        )),

    CONSTRAINT chk_workflow_run_lifecycle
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
                status IN ('COMPLETED', 'FAILED', 'CANCELLED')
                AND started_at IS NOT NULL
                AND completed_at IS NOT NULL
            )
        ),

    CONSTRAINT chk_workflow_run_timestamps
        CHECK (
            completed_at IS NULL
            OR (
                started_at IS NOT NULL
                AND completed_at >= started_at
            )
        ),

    CONSTRAINT uq_workflow_run_correlation
        UNIQUE (correlation_id),

    CONSTRAINT uq_workflow_user_idempotency
        UNIQUE (user_id, idempotency_key)
);


-- 2. Individual operations within a workflow
CREATE TABLE workflow_steps (
    workflow_step_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    workflow_run_id UUID NOT NULL
        REFERENCES workflow_runs(workflow_run_id) ON DELETE CASCADE,

    step_order INTEGER NOT NULL,

    step_name VARCHAR(120) NOT NULL,
    operation_type VARCHAR(50) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    provider VARCHAR(50),
    model_name VARCHAR(100),

    input_data JSONB,
    output_data JSONB,

    error_message TEXT,

    retry_count SMALLINT NOT NULL DEFAULT 0,

    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_workflow_step_order
        UNIQUE (workflow_run_id, step_order),

    CONSTRAINT chk_workflow_step_order
        CHECK (step_order > 0),

    CONSTRAINT chk_workflow_step_operation
        CHECK (operation_type IN (
            'DATABASE_READ',
            'DATABASE_WRITE',
            'ML_INFERENCE',
            'LLM_GENERATION',
            'LLM_VALIDATION',
            'API_CALL',
            'DATA_PROCESSING',
            'OTHER'
        )),

    CONSTRAINT chk_workflow_step_status
        CHECK (status IN (
            'PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'SKIPPED'
        )),

    CONSTRAINT chk_workflow_step_lifecycle
        CHECK (
            (
                status IN ('PENDING', 'SKIPPED')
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

    CONSTRAINT chk_workflow_step_retry
        CHECK (retry_count >= 0),

    CONSTRAINT chk_workflow_step_timestamps
        CHECK (
            completed_at IS NULL
            OR (
                started_at IS NOT NULL
                AND completed_at >= started_at
            )
        )
);


-- 3. Indexes
CREATE INDEX idx_workflow_runs_user_created
    ON workflow_runs(user_id, created_at DESC);

CREATE INDEX idx_workflow_runs_status
    ON workflow_runs(status);

CREATE INDEX idx_workflow_runs_type
    ON workflow_runs(workflow_type);

CREATE INDEX idx_workflow_steps_run_order
    ON workflow_steps(workflow_run_id, step_order);

CREATE INDEX idx_workflow_steps_status
    ON workflow_steps(status);
