CREATE TABLE source_code_memo (
    source_code_id BIGINT PRIMARY KEY,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    time_complexity TEXT NOT NULL DEFAULT '',
    space_complexity TEXT NOT NULL DEFAULT '',
    approach TEXT NOT NULL DEFAULT '',
    key_idea TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMPTZ,
    CONSTRAINT fk_source_code_memo_source_code
        FOREIGN KEY (source_code_id) REFERENCES source_code (file_id)
);
