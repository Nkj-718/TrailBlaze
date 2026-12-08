-- V14: Link AI-generated market reports to their supporting market snapshots

-- 1. Market report source associations
CREATE TABLE market_report_sources (
    market_report_source_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    market_insight_report_id UUID NOT NULL
        REFERENCES market_insight_reports(market_insight_report_id)
        ON DELETE CASCADE,

    career_market_snapshot_id UUID
        REFERENCES career_market_snapshots(career_market_snapshot_id)
        ON DELETE RESTRICT,

    skill_market_snapshot_id UUID
        REFERENCES skill_market_snapshots(skill_market_snapshot_id)
        ON DELETE RESTRICT,

    source_purpose VARCHAR(30) NOT NULL DEFAULT 'SUPPORTING_EVIDENCE',

    display_order INTEGER NOT NULL DEFAULT 1,

    relevance_note TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Exactly one snapshot type must be referenced.
    CONSTRAINT chk_market_report_source_reference
        CHECK (
            (
                career_market_snapshot_id IS NOT NULL
                AND skill_market_snapshot_id IS NULL
            )
            OR
            (
                career_market_snapshot_id IS NULL
                AND skill_market_snapshot_id IS NOT NULL
            )
        ),

    CONSTRAINT chk_market_report_source_purpose
        CHECK (source_purpose IN (
            'PRIMARY_EVIDENCE',
            'SUPPORTING_EVIDENCE',
            'COMPARISON',
            'TREND_CONTEXT'
        )),

    CONSTRAINT chk_market_report_source_order
        CHECK (display_order > 0),

    -- Prevent duplicate career snapshot associations.
    CONSTRAINT uq_report_career_market_source
        UNIQUE (
            market_insight_report_id,
            career_market_snapshot_id
        ),

    -- Prevent duplicate skill snapshot associations.
    CONSTRAINT uq_report_skill_market_source
        UNIQUE (
            market_insight_report_id,
            skill_market_snapshot_id
        ),

    -- Keep the source ordering unique within each report.
    CONSTRAINT uq_market_report_source_order
        UNIQUE (market_insight_report_id, display_order)
);


-- 2. Indexes
CREATE INDEX idx_market_report_sources_report
    ON market_report_sources(market_insight_report_id);

CREATE INDEX idx_market_report_sources_career_snapshot
    ON market_report_sources(career_market_snapshot_id)
    WHERE career_market_snapshot_id IS NOT NULL;

CREATE INDEX idx_market_report_sources_skill_snapshot
    ON market_report_sources(skill_market_snapshot_id)
    WHERE skill_market_snapshot_id IS NOT NULL;
