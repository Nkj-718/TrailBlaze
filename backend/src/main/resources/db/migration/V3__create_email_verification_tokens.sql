-- Store email verification tokens securely.
-- Only token hashes are stored; raw tokens are sent by email.

CREATE TABLE email_verification_tokens (
    token_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    token_hash CHAR(64) NOT NULL UNIQUE,

    expires_at TIMESTAMPTZ NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    used_at TIMESTAMPTZ,

    revoked_at TIMESTAMPTZ,

    CONSTRAINT fk_email_verification_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    CONSTRAINT chk_email_verification_tokens_expiration
        CHECK (expires_at > created_at),

    CONSTRAINT chk_email_verification_tokens_usage
        CHECK (used_at IS NULL OR revoked_at IS NULL)
);

-- Efficient lookup of tokens belonging to a user.
CREATE INDEX idx_email_verification_tokens_user_id
    ON email_verification_tokens(user_id);

-- Efficient cleanup of expired tokens.
CREATE INDEX idx_email_verification_tokens_expires_at
    ON email_verification_tokens(expires_at);

-- A user can have only one unused, unrevoked verification token.
CREATE UNIQUE INDEX idx_email_verification_tokens_one_active
    ON email_verification_tokens(user_id)
    WHERE used_at IS NULL AND revoked_at IS NULL;