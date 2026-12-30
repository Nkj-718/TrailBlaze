
-- V16: Update resume file type and size constraints

-- Support PDF, legacy DOC, and modern DOCX documents.
ALTER TABLE user_resumes
    DROP CONSTRAINT chk_user_resume_file_type;

ALTER TABLE user_resumes
    ADD CONSTRAINT chk_user_resume_file_type
    CHECK (file_type IN ('PDF', 'DOC', 'DOCX'));

-- Enforce the 5 MB upload limit at database level.
ALTER TABLE user_resumes
    DROP CONSTRAINT chk_user_resume_file_size;

ALTER TABLE user_resumes
    ADD CONSTRAINT chk_user_resume_file_size
    CHECK (file_size_bytes > 0 AND file_size_bytes <= 5242880);
