ALTER TABLE folder RENAME TO study_group_workspace_folder;
ALTER TABLE file RENAME TO study_group_workspace_file;
ALTER TABLE document RENAME TO study_group_workspace_document;
ALTER TABLE source_code RENAME TO study_group_source_code;
ALTER TABLE source_code_memo RENAME TO study_group_source_code_memo;
ALTER TABLE comment RENAME TO study_group_source_code_comment;

ALTER INDEX ix_folder_parent RENAME TO ix_study_group_workspace_folder_parent;
ALTER INDEX ix_folder_user RENAME TO ix_study_group_workspace_folder_user;
ALTER INDEX ix_folder_study_group RENAME TO ix_study_group_workspace_folder_study_group;
ALTER INDEX ix_file_folder RENAME TO ix_study_group_workspace_file_folder;
ALTER INDEX ix_comment_file RENAME TO ix_study_group_source_code_comment_source_code;
ALTER INDEX ix_comment_user RENAME TO ix_study_group_source_code_comment_author;

CREATE INDEX ix_study_group_source_code_comment_source_code_created
    ON study_group_source_code_comment (file_id, created_at, comment_id)
    WHERE deleted_at IS NULL;
