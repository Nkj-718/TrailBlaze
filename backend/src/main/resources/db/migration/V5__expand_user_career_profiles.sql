
-- V5: Expand user profiles into professional career profiles

-- 1. Extend the existing profile
ALTER TABLE user_profiles
ADD COLUMN headline VARCHAR(180);


-- 2. Education history
CREATE TABLE user_education (
    education_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,

    institution VARCHAR(200) NOT NULL,
    qualification VARCHAR(150) NOT NULL,
    field_of_study VARCHAR(150),

    start_date DATE,
    end_date DATE,
    currently_studying BOOLEAN NOT NULL DEFAULT FALSE,

    grade VARCHAR(50),
    description TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_education_dates
        CHECK (end_date IS NULL OR start_date IS NULL OR end_date >= start_date),

    CONSTRAINT chk_education_current_dates
        CHECK (NOT currently_studying OR end_date IS NULL)
);


-- 3. Professional experience
CREATE TABLE user_experiences (
    experience_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,

    organization VARCHAR(200) NOT NULL,
    role VARCHAR(150) NOT NULL,
    employment_type VARCHAR(50),
    location VARCHAR(150),

    start_date DATE,
    end_date DATE,
    currently_working BOOLEAN NOT NULL DEFAULT FALSE,

    description TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_experience_dates
        CHECK (end_date IS NULL OR start_date IS NULL OR end_date >= start_date),

    CONSTRAINT chk_experience_current_dates
        CHECK (NOT currently_working OR end_date IS NULL)
);


-- 4. Portfolio projects
CREATE TABLE user_projects (
    project_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,

    title VARCHAR(180) NOT NULL,
    description TEXT,
    role VARCHAR(150),

    start_date DATE,
    end_date DATE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_project_dates
        CHECK (end_date IS NULL OR start_date IS NULL OR end_date >= start_date)
);


-- 5. Multiple links per project
CREATE TABLE project_links (
    project_link_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID NOT NULL REFERENCES user_projects(project_id) ON DELETE CASCADE,

    link_type VARCHAR(40) NOT NULL,
    label VARCHAR(100),
    url VARCHAR(1000) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_project_link_type
        CHECK (link_type IN ('GITHUB', 'LIVE_DEMO', 'DOCUMENTATION', 'OTHER'))
);


-- 6. Professional and coding platform links
CREATE TABLE user_social_links (
    social_link_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,

    platform VARCHAR(40) NOT NULL,
    profile_url VARCHAR(500) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_social_platform
        CHECK (platform IN (
            'GITHUB',
            'LINKEDIN',
            'LEETCODE',
            'HACKERRANK',
            'CODEFORCES',
            'PORTFOLIO',
            'OTHER'
        )),

    CONSTRAINT uq_user_social_platform
        UNIQUE (user_id, platform)
);


-- 7. Indexes for profile queries
CREATE INDEX idx_user_education_user_id
    ON user_education(user_id);

CREATE INDEX idx_user_experiences_user_id
    ON user_experiences(user_id);

CREATE INDEX idx_user_projects_user_id
    ON user_projects(user_id);

CREATE INDEX idx_project_links_project_id
    ON project_links(project_id);

CREATE INDEX idx_user_social_links_user_id
    ON user_social_links(user_id);
