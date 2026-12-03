
-- Create refresh token storage

CREATE TABLE refresh_tokens (
    token_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    token_hash VARCHAR(64) NOT NULL UNIQUE,

    token_family UUID NOT NULL,

    expires_at TIMESTAMPTZ NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    revoked_at TIMESTAMPTZ,

    replaced_by_token_id UUID,

    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_refresh_tokens_replacement
        FOREIGN KEY (replaced_by_token_id)
        REFERENCES refresh_tokens(token_id)
        ON DELETE SET NULL,

    CONSTRAINT chk_refresh_tokens_expiration
        CHECK (expires_at > created_at),

    CONSTRAINT chk_refresh_tokens_not_self_replaced
        CHECK (
            replaced_by_token_id IS NULL
            OR replaced_by_token_id <> token_id
        )
);

-- Index for finding refresh tokens belonging to a user
CREATE INDEX idx_refresh_tokens_user_id
    ON refresh_tokens(user_id);

-- Index for revoking all tokens belonging to a session family
CREATE INDEX idx_refresh_tokens_family
    ON refresh_tokens(token_family);

-- Index for identifying expired tokens during cleanup
CREATE INDEX idx_refresh_tokens_expires_at
    ON refresh_tokens(expires_at);
