-- V6: Career and skills foundation

-- 1. Central skills catalogue
CREATE TABLE skills (
    skill_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL UNIQUE,
    slug VARCHAR(140) NOT NULL UNIQUE,
    category VARCHAR(30) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_skills_category
        CHECK (category IN (
            'TECHNICAL', 'SOFT', 'DOMAIN', 'TOOL', 'LANGUAGE'
        ))
);

-- 2. Career roles catalogue
CREATE TABLE career_roles (
    career_role_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL UNIQUE,
    slug VARCHAR(170) NOT NULL UNIQUE,
    category VARCHAR(100),
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Skills required or recommended for each career
CREATE TABLE career_skills (
    career_skill_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    career_role_id UUID NOT NULL
        REFERENCES career_roles(career_role_id) ON DELETE CASCADE,
    skill_id UUID NOT NULL
        REFERENCES skills(skill_id) ON DELETE RESTRICT,
    importance VARCHAR(20) NOT NULL,
    weight NUMERIC(4,3) NOT NULL DEFAULT 1.000,
    rationale TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_career_skills_role_skill
        UNIQUE (career_role_id, skill_id),

    CONSTRAINT chk_career_skills_importance
        CHECK (importance IN ('REQUIRED', 'IMPORTANT', 'OPTIONAL')),

    CONSTRAINT chk_career_skills_weight
        CHECK (weight > 0 AND weight <= 1)
);

-- 4. Skills possessed by users
CREATE TABLE user_skills (
    user_skill_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL
        REFERENCES users(user_id) ON DELETE CASCADE,
    skill_id UUID NOT NULL
        REFERENCES skills(skill_id) ON DELETE RESTRICT,

    proficiency_level SMALLINT NOT NULL,
    evidence_source VARCHAR(20) NOT NULL DEFAULT 'SELF_REPORTED',
    years_experience NUMERIC(4,1),
    last_used_on DATE,
    evidence_description TEXT,
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_user_skills_user_skill
        UNIQUE (user_id, skill_id),

    CONSTRAINT chk_user_skills_proficiency
        CHECK (proficiency_level BETWEEN 0 AND 5),

    CONSTRAINT chk_user_skills_evidence_source
        CHECK (evidence_source IN (
            'SELF_REPORTED', 'ASSESSMENT', 'INFERRED'
        )),

    CONSTRAINT chk_user_skills_years_experience
        CHECK (years_experience IS NULL OR years_experience >= 0)
);

-- 5. Indexes
CREATE INDEX idx_skills_category_active
    ON skills(category, is_active);

CREATE INDEX idx_career_roles_category_active
    ON career_roles(category, is_active);

CREATE INDEX idx_career_skills_skill_id
    ON career_skills(skill_id);

CREATE INDEX idx_user_skills_user_id
    ON user_skills(user_id);

CREATE INDEX idx_user_skills_skill_id
    ON user_skills(skill_id);
