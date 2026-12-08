-- V8: Interactive career roadmaps and learning resources

-- 1. Career roadmaps
CREATE TABLE roadmaps (
    roadmap_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES users(user_id) ON DELETE CASCADE,

    career_role_id UUID NOT NULL
        REFERENCES career_roles(career_role_id) ON DELETE RESTRICT,

    source_recommendation_id UUID,

    title VARCHAR(180) NOT NULL,
    description TEXT,

    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    generation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    generation_provider VARCHAR(40),
    generation_model VARCHAR(100),
    generation_version VARCHAR(80),
    generation_error TEXT,

    generated_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_roadmap_source_recommendation
        FOREIGN KEY (source_recommendation_id, career_role_id)
        REFERENCES career_recommendations(recommendation_id, career_role_id)
        ON DELETE RESTRICT

    CONSTRAINT uq_roadmap_identity
        UNIQUE (roadmap_id, user_id),

    CONSTRAINT chk_roadmap_status
        CHECK (status IN ('DRAFT', 'ACTIVE', 'COMPLETED', 'ARCHIVED')),

    CONSTRAINT chk_roadmap_generation_status
        CHECK (generation_status IN ('PENDING', 'COMPLETED', 'FAILED')),

    CONSTRAINT chk_roadmap_generation_timestamp
        CHECK (
            (generation_status = 'COMPLETED' AND generated_at IS NOT NULL)
            OR
            (generation_status IN ('PENDING', 'FAILED') AND generated_at IS NULL)
        )
);


-- 2. Roadmap nodes
CREATE TABLE roadmap_nodes (
    roadmap_node_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    roadmap_id UUID NOT NULL
        REFERENCES roadmaps(roadmap_id) ON DELETE CASCADE,

    skill_id UUID
        REFERENCES skills(skill_id) ON DELETE SET NULL,

    title VARCHAR(180) NOT NULL,
    description TEXT,

    node_type VARCHAR(30) NOT NULL,
    sequence_order INTEGER NOT NULL,

    difficulty_level VARCHAR(20),
    estimated_hours NUMERIC(7,2),

    -- Additional AI-generated node information
    metadata JSONB NOT NULL DEFAULT '{}'::JSONB,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_roadmap_node_order
        UNIQUE (roadmap_id, sequence_order),

    CONSTRAINT uq_roadmap_node_roadmap_id
        UNIQUE (roadmap_id, roadmap_node_id),

    CONSTRAINT chk_roadmap_node_type
        CHECK (node_type IN (
            'SKILL', 'PROJECT', 'COURSE',
            'MILESTONE', 'PRACTICE', 'OTHER'
        )),

    CONSTRAINT chk_roadmap_node_difficulty
        CHECK (
            difficulty_level IS NULL
            OR difficulty_level IN (
                'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
            )
        ),

    CONSTRAINT chk_roadmap_node_estimated_hours
        CHECK (estimated_hours IS NULL OR estimated_hours >= 0),

    CONSTRAINT chk_roadmap_node_sequence
        CHECK (sequence_order >= 0)
);


-- 3. Dependencies and connections between roadmap nodes
CREATE TABLE roadmap_edges (
    roadmap_edge_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    roadmap_id UUID NOT NULL,
    source_node_id UUID NOT NULL,
    target_node_id UUID NOT NULL,

    relationship_type VARCHAR(30) NOT NULL DEFAULT 'PREREQUISITE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_roadmap_edge_source
        FOREIGN KEY (roadmap_id, source_node_id)
        REFERENCES roadmap_nodes(roadmap_id, roadmap_node_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_roadmap_edge_target
        FOREIGN KEY (roadmap_id, target_node_id)
        REFERENCES roadmap_nodes(roadmap_id, roadmap_node_id)
        ON DELETE CASCADE,

    CONSTRAINT uq_roadmap_edge
        UNIQUE (roadmap_id, source_node_id, target_node_id),

    CONSTRAINT chk_roadmap_edge_distinct_nodes
        CHECK (source_node_id <> target_node_id),

    CONSTRAINT chk_roadmap_edge_type
        CHECK (relationship_type IN (
            'PREREQUISITE', 'RECOMMENDED_NEXT', 'RELATED'
        ))
);


-- 4. External learning resource catalogue
CREATE TABLE learning_resources (
    learning_resource_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    title VARCHAR(250) NOT NULL,
    provider VARCHAR(150),

    resource_type VARCHAR(30) NOT NULL,
    url VARCHAR(1500) NOT NULL UNIQUE,

    description TEXT,
    language VARCHAR(60),

    is_free BOOLEAN,
    duration_minutes INTEGER,

    difficulty_level VARCHAR(20),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_learning_resource_type
        CHECK (resource_type IN (
            'ARTICLE', 'VIDEO', 'COURSE', 'BOOK',
            'DOCUMENTATION', 'TUTORIAL', 'OTHER'
        )),

    CONSTRAINT chk_learning_resource_duration
        CHECK (duration_minutes IS NULL OR duration_minutes >= 0),

    CONSTRAINT chk_learning_resource_difficulty
        CHECK (
            difficulty_level IS NULL
            OR difficulty_level IN (
                'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
            )
        )
);


-- 5. Connect learning resources to roadmap nodes
CREATE TABLE roadmap_node_resources (
    roadmap_node_resource_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    roadmap_node_id UUID NOT NULL
        REFERENCES roadmap_nodes(roadmap_node_id) ON DELETE CASCADE,

    learning_resource_id UUID NOT NULL
        REFERENCES learning_resources(learning_resource_id)
        ON DELETE RESTRICT,

    display_order INTEGER NOT NULL DEFAULT 0,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_roadmap_node_resource
        UNIQUE (roadmap_node_id, learning_resource_id),

    CONSTRAINT chk_roadmap_node_resource_order
        CHECK (display_order >= 0)
);


-- 6. Individual roadmap node progress
CREATE TABLE roadmap_node_progress (
    roadmap_node_progress_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    roadmap_id UUID NOT NULL,
    roadmap_node_id UUID NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    progress_percentage NUMERIC(5,2) NOT NULL DEFAULT 0,

    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,

    notes TEXT,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_roadmap_node_progress
        UNIQUE (roadmap_node_id),

    CONSTRAINT fk_roadmap_progress_node
        FOREIGN KEY (roadmap_id, roadmap_node_id)
        REFERENCES roadmap_nodes(roadmap_id, roadmap_node_id)
        ON DELETE CASCADE,

    CONSTRAINT chk_roadmap_node_progress_status
        CHECK (status IN (
            'NOT_STARTED', 'IN_PROGRESS', 'COMPLETED', 'BLOCKED'
        )),

    CONSTRAINT chk_roadmap_node_progress_percentage
        CHECK (progress_percentage >= 0 AND progress_percentage <= 100),

    CONSTRAINT chk_roadmap_node_progress_completed
        CHECK (
            status <> 'COMPLETED'
            OR (
                progress_percentage = 100
                AND completed_at IS NOT NULL
            )
        )
);


-- 7. Indexes
CREATE INDEX idx_roadmaps_user_created
    ON roadmaps(user_id, created_at DESC);

CREATE INDEX idx_roadmaps_career_role
    ON roadmaps(career_role_id);

CREATE INDEX idx_roadmap_nodes_roadmap_order
    ON roadmap_nodes(roadmap_id, sequence_order);

CREATE INDEX idx_roadmap_nodes_skill
    ON roadmap_nodes(skill_id);

CREATE INDEX idx_roadmap_edges_source
    ON roadmap_edges(roadmap_id, source_node_id);

CREATE INDEX idx_roadmap_edges_target
    ON roadmap_edges(roadmap_id, target_node_id);

CREATE INDEX idx_learning_resources_type_active
    ON learning_resources(resource_type, is_active);

CREATE INDEX idx_roadmap_node_resources_resource
    ON roadmap_node_resources(learning_resource_id);

CREATE INDEX idx_roadmap_progress_roadmap_status
    ON roadmap_node_progress(roadmap_id, status);
