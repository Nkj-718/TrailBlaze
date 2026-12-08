-- V11: Market insights and career trends

-- 1. External market data sources
CREATE TABLE market_data_sources (
    market_data_source_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    source_name VARCHAR(150) NOT NULL UNIQUE,
    source_type VARCHAR(20) NOT NULL,

    source_url VARCHAR(1000),
    description TEXT,
    attribution_text TEXT,
    license_information TEXT,

    refresh_frequency VARCHAR(30),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_market_source_type
        CHECK (source_type IN ('API', 'DATASET', 'MANUAL', 'OTHER'))
);


-- 2. Historical market statistics for career roles
CREATE TABLE career_market_snapshots (
    career_market_snapshot_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    career_role_id UUID NOT NULL
        REFERENCES career_roles(career_role_id) ON DELETE RESTRICT,

    market_data_source_id UUID NOT NULL
        REFERENCES market_data_sources(market_data_source_id)
        ON DELETE RESTRICT,

    -- Examples: GLOBAL, IN, IN-MP, IN-MP-JABALPUR
    location_key VARCHAR(150) NOT NULL DEFAULT 'GLOBAL',

    country_code CHAR(2),
    currency_code CHAR(3),

    period_start DATE NOT NULL,
    period_end DATE NOT NULL,

    salary_min NUMERIC(14,2),
    salary_max NUMERIC(14,2),
    salary_median NUMERIC(14,2),

    job_postings_count BIGINT,
    demand_score NUMERIC(5,2),
    annual_growth_rate NUMERIC(7,2),

    employment_outlook VARCHAR(30),

    source_reference VARCHAR(1500),
    source_data JSONB NOT NULL DEFAULT '{}'::JSONB,

    collected_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_career_market_snapshot
        UNIQUE (
            career_role_id,
            market_data_source_id,
            location_key,
            period_start,
            period_end
        ),

    CONSTRAINT chk_career_market_period
        CHECK (period_end >= period_start),

    CONSTRAINT chk_career_market_salary
        CHECK (
            (salary_min IS NULL OR salary_min >= 0)
            AND (salary_max IS NULL OR salary_max >= 0)
            AND (salary_median IS NULL OR salary_median >= 0)
            AND (salary_min IS NULL OR salary_max IS NULL
                 OR salary_min <= salary_max)
            AND (salary_median IS NULL OR salary_min IS NULL
                 OR salary_median >= salary_min)
            AND (salary_median IS NULL OR salary_max IS NULL
                 OR salary_median <= salary_max)
        ),

    CONSTRAINT chk_career_market_job_count
        CHECK (job_postings_count IS NULL OR job_postings_count >= 0),

    CONSTRAINT chk_career_market_demand_score
        CHECK (
            demand_score IS NULL
            OR (demand_score >= 0 AND demand_score <= 100)
        ),

    CONSTRAINT chk_career_market_growth
        CHECK (
            annual_growth_rate IS NULL
            OR annual_growth_rate >= -100
        ),

    CONSTRAINT chk_career_market_outlook
        CHECK (
            employment_outlook IS NULL
            OR employment_outlook IN (
                'DECLINING', 'STABLE', 'GROWING', 'HIGH_GROWTH'
            )
        )
);


-- 3. Historical demand and trend statistics for individual skills
CREATE TABLE skill_market_snapshots (
    skill_market_snapshot_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    skill_id UUID NOT NULL
        REFERENCES skills(skill_id) ON DELETE RESTRICT,

    market_data_source_id UUID NOT NULL
        REFERENCES market_data_sources(market_data_source_id)
        ON DELETE RESTRICT,

    location_key VARCHAR(150) NOT NULL DEFAULT 'GLOBAL',

    period_start DATE NOT NULL,
    period_end DATE NOT NULL,

    job_postings_count BIGINT,
    demand_score NUMERIC(5,2),
    growth_rate NUMERIC(7,2),

    source_reference VARCHAR(1500),
    source_data JSONB NOT NULL DEFAULT '{}'::JSONB,

    collected_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_skill_market_snapshot
        UNIQUE (
            skill_id,
            market_data_source_id,
            location_key,
            period_start,
            period_end
        ),

    CONSTRAINT chk_skill_market_period
        CHECK (period_end >= period_start),

    CONSTRAINT chk_skill_market_job_count
        CHECK (job_postings_count IS NULL OR job_postings_count >= 0),

    CONSTRAINT chk_skill_market_demand_score
        CHECK (
            demand_score IS NULL
            OR (demand_score >= 0 AND demand_score <= 100)
        ),

    CONSTRAINT chk_skill_market_growth
        CHECK (growth_rate IS NULL OR growth_rate >= -100)
);


-- 4. AI-generated market insight reports
CREATE TABLE market_insight_reports (
    market_insight_report_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES users(user_id) ON DELETE CASCADE,

    career_role_id UUID
        REFERENCES career_roles(career_role_id) ON DELETE SET NULL,

    workflow_run_id UUID
        REFERENCES workflow_runs(workflow_run_id) ON DELETE SET NULL,

    location_key VARCHAR(150) NOT NULL DEFAULT 'GLOBAL',

    report_type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    report_content JSONB NOT NULL DEFAULT '{}'::JSONB,

    model_provider VARCHAR(50),
    model_name VARCHAR(100),
    model_version VARCHAR(80),

    error_message TEXT,

    started_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ,

    CONSTRAINT chk_market_report_type
        CHECK (report_type IN (
            'CAREER_OVERVIEW',
            'SALARY_ANALYSIS',
            'SKILL_TRENDS',
            'JOB_DEMAND',
            'GENERAL'
        )),

    CONSTRAINT chk_market_report_status
        CHECK (status IN (
            'PENDING', 'RUNNING', 'COMPLETED', 'FAILED'
        )),

    CONSTRAINT chk_market_report_lifecycle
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

    CONSTRAINT chk_market_report_timestamps
        CHECK (
            completed_at IS NULL
            OR (
                started_at IS NOT NULL
                AND completed_at >= started_at
            )
        )
);


-- 5. Indexes
CREATE INDEX idx_career_market_role_period
    ON career_market_snapshots(
        career_role_id, location_key, period_end DESC
    );

CREATE INDEX idx_career_market_source
    ON career_market_snapshots(market_data_source_id);

CREATE INDEX idx_skill_market_skill_period
    ON skill_market_snapshots(
        skill_id, location_key, period_end DESC
    );

CREATE INDEX idx_skill_market_source
    ON skill_market_snapshots(market_data_source_id);

CREATE INDEX idx_market_reports_user_created
    ON market_insight_reports(user_id, created_at DESC);

CREATE INDEX idx_market_reports_career_role
    ON market_insight_reports(career_role_id);

CREATE INDEX idx_market_reports_workflow
    ON market_insight_reports(workflow_run_id);

CREATE INDEX idx_market_reports_status
    ON market_insight_reports(status);
