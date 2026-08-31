CREATE TABLE source_code_analysis_usage (
    source_code_analysis_usage_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id),
    source_code_id BIGINT NOT NULL REFERENCES study_group_source_code(file_id),
    usage_date DATE NOT NULL,
    model VARCHAR(100) NOT NULL,
    prompt_tokens INTEGER NOT NULL DEFAULT 0,
    completion_tokens INTEGER NOT NULL DEFAULT 0,
    total_tokens INTEGER NOT NULL DEFAULT 0,
    succeeded BOOLEAN NOT NULL DEFAULT FALSE,
    requested_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ
);

CREATE INDEX idx_source_code_analysis_usage_user_date
    ON source_code_analysis_usage (user_id, usage_date, requested_at DESC);
