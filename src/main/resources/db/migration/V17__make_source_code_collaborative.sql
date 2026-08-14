ALTER TABLE source_code
    ADD COLUMN study_group_id BIGINT,
    ADD COLUMN owner_user_id BIGINT,
    ADD COLUMN problem_key VARCHAR(500),
    ADD COLUMN problem_title VARCHAR(200),
    ADD COLUMN yjs_state BYTEA;

UPDATE source_code
SET study_group_id = folder.study_group_id,
    owner_user_id = folder.user_id,
    problem_key = 'legacy-' || source_code.file_id,
    problem_title = file.name
FROM file
JOIN folder ON folder.folder_id = file.folder_id
WHERE file.file_id = source_code.file_id;

ALTER TABLE source_code
    ALTER COLUMN study_group_id SET NOT NULL,
    ALTER COLUMN owner_user_id SET NOT NULL,
    ALTER COLUMN problem_key SET NOT NULL,
    ALTER COLUMN problem_title SET NOT NULL,
    ADD CONSTRAINT fk_source_code_study_group
        FOREIGN KEY (study_group_id) REFERENCES study_group (study_group_id),
    ADD CONSTRAINT fk_source_code_owner
        FOREIGN KEY (owner_user_id) REFERENCES users (user_id),
    ADD CONSTRAINT uk_source_code_problem_owner
        UNIQUE (study_group_id, owner_user_id, problem_key);
