-- V13: Persistent AI Mentor conversations and message history

-- 1. Mentor conversations
CREATE TABLE mentor_conversations (
    conversation_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL
        REFERENCES users(user_id) ON DELETE CASCADE,

    title VARCHAR(180) NOT NULL DEFAULT 'New conversation',

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    conversation_context JSONB NOT NULL DEFAULT '{}'::JSONB,

    last_message_at TIMESTAMPTZ,

    archived_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_mentor_conversation_status
        CHECK (status IN ('ACTIVE', 'ARCHIVED')),

    CONSTRAINT chk_mentor_conversation_archive
        CHECK (
            (status = 'ACTIVE' AND archived_at IS NULL)
            OR
            (status = 'ARCHIVED' AND archived_at IS NOT NULL)
        )
);


-- 2. Individual mentor messages
CREATE TABLE mentor_messages (
    message_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    conversation_id UUID NOT NULL
        REFERENCES mentor_conversations(conversation_id)
        ON DELETE CASCADE,

    workflow_run_id UUID
        REFERENCES workflow_runs(workflow_run_id)
        ON DELETE SET NULL,

    sequence_number INTEGER NOT NULL,

    sender_type VARCHAR(20) NOT NULL,

    message_type VARCHAR(30) NOT NULL DEFAULT 'TEXT',

    content TEXT NOT NULL,

    content_data JSONB,

    provider VARCHAR(50),
    model_name VARCHAR(100),
    model_version VARCHAR(80),

    input_tokens INTEGER,
    output_tokens INTEGER,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_mentor_message_sequence
        UNIQUE (conversation_id, sequence_number),

    CONSTRAINT chk_mentor_message_sequence
        CHECK (sequence_number > 0),

    CONSTRAINT chk_mentor_message_sender
        CHECK (sender_type IN (
            'USER',
            'ASSISTANT',
            'SYSTEM',
            'TOOL'
        )),

    CONSTRAINT chk_mentor_message_type
        CHECK (message_type IN (
            'TEXT',
            'TOOL_CALL',
            'TOOL_RESULT',
            'RESOURCE',
            'ERROR'
        )),

    CONSTRAINT chk_mentor_message_tokens
        CHECK (
            (input_tokens IS NULL OR input_tokens >= 0)
            AND
            (output_tokens IS NULL OR output_tokens >= 0)
        )
);


-- 3. Indexes
CREATE INDEX idx_mentor_conversations_user_updated
    ON mentor_conversations(user_id, updated_at DESC);

CREATE INDEX idx_mentor_conversations_status
    ON mentor_conversations(user_id, status);

CREATE INDEX idx_mentor_messages_conversation_sequence
    ON mentor_messages(conversation_id, sequence_number);

CREATE INDEX idx_mentor_messages_workflow
    ON mentor_messages(workflow_run_id);

CREATE INDEX idx_mentor_messages_created
    ON mentor_messages(created_at DESC);
