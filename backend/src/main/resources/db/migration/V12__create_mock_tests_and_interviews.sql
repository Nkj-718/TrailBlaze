-- V12: Mock tests and interview preparation

-- 1. Central assessment question bank
CREATE TABLE assessment_questions (
    question_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    skill_id UUID
        REFERENCES skills(skill_id) ON DELETE SET NULL,

    career_role_id UUID
        REFERENCES career_roles(career_role_id) ON DELETE SET NULL,

    question_text TEXT NOT NULL,

    question_type VARCHAR(30) NOT NULL,
    difficulty_level VARCHAR(20) NOT NULL,

    options JSONB,
    correct_answer JSONB,
    explanation TEXT,

    expected_answer TEXT,
    evaluation_criteria JSONB NOT NULL DEFAULT '{}'::JSONB,

    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_assessment_question_type
        CHECK (question_type IN (
            'MCQ',
            'MULTIPLE_SELECT',
            'SHORT_ANSWER',
            'CODING',
            'BEHAVIORAL'
        )),

    CONSTRAINT chk_assessment_question_difficulty
        CHECK (difficulty_level IN (
            'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
        ))
);


-- 2. Mock test definitions
CREATE TABLE mock_tests (
    mock_test_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    created_by_user_id UUID
        REFERENCES users(user_id) ON DELETE SET NULL,

    career_role_id UUID
        REFERENCES career_roles(career_role_id) ON DELETE SET NULL,

    title VARCHAR(180) NOT NULL,
    description TEXT,

    test_type VARCHAR(30) NOT NULL,
    difficulty_level VARCHAR(20) NOT NULL,

    duration_minutes INTEGER,
    total_marks NUMERIC(7,2),

    is_public BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_mock_test_type
        CHECK (test_type IN (
            'TECHNICAL',
            'APTITUDE',
            'CODING',
            'DOMAIN_SPECIFIC',
            'MIXED'
        )),

    CONSTRAINT chk_mock_test_difficulty
        CHECK (difficulty_level IN (
            'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
        )),

    CONSTRAINT chk_mock_test_duration
        CHECK (duration_minutes IS NULL OR duration_minutes > 0),

    CONSTRAINT chk_mock_test_total_marks
        CHECK (total_marks IS NULL OR total_marks > 0)
);


-- 3. Questions assigned to individual mock tests
CREATE TABLE mock_test_questions (
    mock_test_question_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    mock_test_id UUID NOT NULL
        REFERENCES mock_tests(mock_test_id) ON DELETE CASCADE,

    question_id UUID NOT NULL
        REFERENCES assessment_questions(question_id) ON DELETE RESTRICT,

    question_order INTEGER NOT NULL,
    marks NUMERIC(6,2) NOT NULL DEFAULT 1.00,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_mock_test_question
        UNIQUE (mock_test_id, question_id),

    CONSTRAINT uq_mock_test_question_id_test
        UNIQUE (mock_test_question_id, mock_test_id),

    CONSTRAINT uq_mock_test_question_order
        UNIQUE (mock_test_id, question_order),

    CONSTRAINT chk_mock_test_question_order
        CHECK (question_order > 0),

    CONSTRAINT chk_mock_test_question_marks
        CHECK (marks > 0)
);


-- 4. User mock test attempts
CREATE TABLE mock_test_attempts (
    mock_test_attempt_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    mock_test_id UUID NOT NULL
        REFERENCES mock_tests(mock_test_id) ON DELETE RESTRICT,

    user_id UUID NOT NULL
        REFERENCES users(user_id) ON DELETE CASCADE,

    attempt_number INTEGER NOT NULL DEFAULT 1,

    status VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',

    score NUMERIC(8,2),
    maximum_score NUMERIC(8,2),

    percentage NUMERIC(5,2),

    evaluation_summary JSONB NOT NULL DEFAULT '{}'::JSONB,

    started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at TIMESTAMPTZ,
    evaluated_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_user_mock_test_attempt
        UNIQUE (user_id, mock_test_id, attempt_number),

    CONSTRAINT uq_mock_test_attempt_id_test
        UNIQUE (mock_test_attempt_id, mock_test_id),

    CONSTRAINT chk_mock_test_attempt_number
        CHECK (attempt_number > 0),

    CONSTRAINT chk_mock_test_attempt_status
        CHECK (status IN (
            'IN_PROGRESS', 'SUBMITTED', 'EVALUATED', 'CANCELLED'
        )),

    CONSTRAINT chk_mock_test_attempt_score
        CHECK (
            (score IS NULL OR score >= 0)
            AND (maximum_score IS NULL OR maximum_score >= 0)
            AND (
                score IS NULL OR maximum_score IS NULL
                OR score <= maximum_score
            )
        ),

    CONSTRAINT chk_mock_test_attempt_percentage
        CHECK (
            percentage IS NULL
            OR (percentage >= 0 AND percentage <= 100)
        ),

    CONSTRAINT chk_mock_test_attempt_timestamps
        CHECK (
            (submitted_at IS NULL OR submitted_at >= started_at)
            AND (evaluated_at IS NULL OR submitted_at IS NOT NULL)
        ),

    CONSTRAINT chk_mock_test_attempt_lifecycle
        CHECK (
            (
                status = 'IN_PROGRESS'
                AND submitted_at IS NULL
                AND evaluated_at IS NULL
            )
            OR
            (
                status = 'SUBMITTED'
                AND submitted_at IS NOT NULL
                AND evaluated_at IS NULL
            )
            OR
            (
                status = 'EVALUATED'
                AND submitted_at IS NOT NULL
                AND evaluated_at IS NOT NULL
            )
            OR
            (
                status = 'CANCELLED'
                AND evaluated_at IS NULL
            )
        ),
);


-- 5. Individual answers submitted in mock tests
CREATE TABLE mock_test_answers (
    mock_test_answer_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    mock_test_attempt_id UUID NOT NULL,
    mock_test_question_id UUID NOT NULL,
    mock_test_id UUID NOT NULL,

    answer_text TEXT,
    answer_data JSONB,

    awarded_marks NUMERIC(6,2),

    evaluation_feedback TEXT,
    evaluation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    answered_at TIMESTAMPTZ,
    evaluated_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_attempt_question_answer
        UNIQUE (mock_test_attempt_id, mock_test_question_id),

    CONSTRAINT fk_answer_attempt_same_test
        FOREIGN KEY (mock_test_attempt_id, mock_test_id)
        REFERENCES mock_test_attempts(
            mock_test_attempt_id,
            mock_test_id
        )
        ON DELETE CASCADE,

    CONSTRAINT fk_answer_question_same_test
        FOREIGN KEY (mock_test_question_id, mock_test_id)
        REFERENCES mock_test_questions(
            mock_test_question_id,
            mock_test_id
        )
        ON DELETE RESTRICT,

    CONSTRAINT chk_mock_test_answer_marks
        CHECK (awarded_marks IS NULL OR awarded_marks >= 0),

    CONSTRAINT chk_mock_test_answer_evaluation
    CHECK (
        (
            evaluation_status = 'PENDING'
            AND evaluated_at IS NULL
        )
        OR
        (
            evaluation_status IN ('EVALUATED', 'FAILED')
            AND evaluated_at IS NOT NULL
        )
    ),

    CONSTRAINT chk_mock_test_answer_evaluated_at
        CHECK (
            evaluated_at IS NULL
            OR (
                answered_at IS NOT NULL
                AND evaluated_at >= answered_at
            )
        )
);


-- 6. AI interview practice sessions
CREATE TABLE interview_sessions (
    interview_session_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES users(user_id) ON DELETE CASCADE,

    career_role_id UUID
        REFERENCES career_roles(career_role_id) ON DELETE SET NULL,

    workflow_run_id UUID
        REFERENCES workflow_runs(workflow_run_id) ON DELETE SET NULL,

    interview_type VARCHAR(30) NOT NULL,
    difficulty_level VARCHAR(20) NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    overall_score NUMERIC(5,2),
    feedback_summary JSONB NOT NULL DEFAULT '{}'::JSONB,

    model_provider VARCHAR(50),
    model_name VARCHAR(100),
    model_version VARCHAR(80),

    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_interview_type
        CHECK (interview_type IN (
            'TECHNICAL',
            'HR',
            'BEHAVIORAL',
            'ROLE_SPECIFIC',
            'MIXED'
        )),

    CONSTRAINT chk_interview_difficulty
        CHECK (difficulty_level IN (
            'BEGINNER', 'INTERMEDIATE', 'ADVANCED'
        )),

    CONSTRAINT chk_interview_status
        CHECK (status IN (
            'PENDING', 'IN_PROGRESS', 'COMPLETED',
            'FAILED', 'CANCELLED'
        )),

    CONSTRAINT chk_interview_overall_score
        CHECK (
            overall_score IS NULL
            OR (overall_score >= 0 AND overall_score <= 100)
        ),

    CONSTRAINT chk_interview_timestamps
        CHECK (
            completed_at IS NULL
            OR (
                started_at IS NOT NULL
                AND completed_at >= started_at
            )
        ),

        CONSTRAINT chk_interview_session_lifecycle
            CHECK (
                (
                    status = 'PENDING'
                    AND started_at IS NULL
                    AND completed_at IS NULL
                )
                OR
                (
                    status = 'IN_PROGRESS'
                    AND started_at IS NOT NULL
                    AND completed_at IS NULL
                )
                OR
                (
                    status IN ('COMPLETED', 'FAILED')
                    AND started_at IS NOT NULL
                    AND completed_at IS NOT NULL
                )
                OR
                (
                    status = 'CANCELLED'
                    AND completed_at IS NULL
                )
            ),
);


-- 7. Questions asked during interview sessions
CREATE TABLE interview_questions (
    interview_question_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    interview_session_id UUID NOT NULL
        REFERENCES interview_sessions(interview_session_id)
        ON DELETE CASCADE,

    skill_id UUID
        REFERENCES skills(skill_id) ON DELETE SET NULL,

    question_order INTEGER NOT NULL,

    question_text TEXT NOT NULL,
    question_category VARCHAR(30) NOT NULL,

    expected_competencies JSONB NOT NULL DEFAULT '[]'::JSONB,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_interview_question_order
        UNIQUE (interview_session_id, question_order),

    CONSTRAINT chk_interview_question_order
        CHECK (question_order > 0),

    CONSTRAINT chk_interview_question_category
        CHECK (question_category IN (
            'TECHNICAL', 'HR', 'BEHAVIORAL', 'SITUATIONAL', 'OTHER'
        ))
);


-- 8. User responses and AI evaluations
CREATE TABLE interview_responses (
    interview_response_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    interview_question_id UUID NOT NULL UNIQUE
        REFERENCES interview_questions(interview_question_id)
        ON DELETE CASCADE,

    response_text TEXT,

    score NUMERIC(5,2),

    feedback TEXT,
    strengths JSONB NOT NULL DEFAULT '[]'::JSONB,
    improvement_areas JSONB NOT NULL DEFAULT '[]'::JSONB,

    evaluation_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

    response_duration_seconds INTEGER,

    submitted_at TIMESTAMPTZ,
    evaluated_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_interview_response_score
        CHECK (
            score IS NULL OR (score >= 0 AND score <= 100)
        ),

    CONSTRAINT chk_interview_response_evaluation
        CHECK (evaluation_status IN (
            'PENDING', 'EVALUATED', 'FAILED'
        )),

    CONSTRAINT chk_interview_response_duration
        CHECK (
            response_duration_seconds IS NULL
            OR response_duration_seconds >= 0
        ),

    CONSTRAINT chk_interview_response_evaluation_lifecycle
        CHECK (
            (
                evaluation_status = 'PENDING'
                AND evaluated_at IS NULL
            )
            OR
            (
                evaluation_status IN ('EVALUATED', 'FAILED')
                AND evaluated_at IS NOT NULL
            )
        ),

    CONSTRAINT chk_interview_response_evaluated_at
        CHECK (
            evaluated_at IS NULL
            OR (
                submitted_at IS NOT NULL
                AND evaluated_at >= submitted_at
            )
        )
);


-- 9. Indexes
CREATE INDEX idx_assessment_questions_skill
    ON assessment_questions(skill_id);

CREATE INDEX idx_assessment_questions_career
    ON assessment_questions(career_role_id);

CREATE INDEX idx_assessment_questions_type_difficulty
    ON assessment_questions(question_type, difficulty_level);

CREATE INDEX idx_mock_tests_career_role
    ON mock_tests(career_role_id);

CREATE INDEX idx_mock_tests_active_public
    ON mock_tests(is_active, is_public);

CREATE INDEX idx_mock_test_questions_order
    ON mock_test_questions(mock_test_id, question_order);

CREATE INDEX idx_mock_test_attempts_user_created
    ON mock_test_attempts(user_id, created_at DESC);

CREATE INDEX idx_mock_test_attempts_test
    ON mock_test_attempts(mock_test_id);

CREATE INDEX idx_mock_test_answers_attempt
    ON mock_test_answers(mock_test_attempt_id);

CREATE INDEX idx_interview_sessions_user_created
    ON interview_sessions(user_id, created_at DESC);

CREATE INDEX idx_interview_sessions_career
    ON interview_sessions(career_role_id);

CREATE INDEX idx_interview_sessions_workflow
    ON interview_sessions(workflow_run_id);

CREATE INDEX idx_interview_questions_session_order
    ON interview_questions(interview_session_id, question_order);
