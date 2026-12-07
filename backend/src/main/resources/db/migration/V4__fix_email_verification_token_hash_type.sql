-- Align token_hash with the VARCHAR type expected by Hibernate.

ALTER TABLE email_verification_tokens
    ALTER COLUMN token_hash TYPE VARCHAR(64);