ALTER TABLE document
    ADD COLUMN yjs_state BYTEA,
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

INSERT INTO folder (user_id, study_group_id, name, created_at, updated_at)
SELECT owner_member.user_id,
       study_group.study_group_id,
       study_group.name,
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
FROM study_group
JOIN LATERAL (
    SELECT study_group_member.user_id
    FROM study_group_member
    WHERE study_group_member.study_group_id = study_group.study_group_id
      AND study_group_member.status = 'ACTIVE'
      AND study_group_member.deleted_at IS NULL
    ORDER BY CASE WHEN study_group_member.role = 'OWNER' THEN 0 ELSE 1 END,
             study_group_member.joined_at,
             study_group_member.study_group_member_id
    LIMIT 1
) owner_member ON TRUE
WHERE study_group.deleted_at IS NULL
  AND NOT EXISTS (
      SELECT 1
      FROM folder
      WHERE folder.study_group_id = study_group.study_group_id
        AND folder.parent_id IS NULL
        AND folder.deleted_at IS NULL
  );

INSERT INTO file (folder_id, name, file_kind, created_at, updated_at)
SELECT root.folder_id,
       document_name.name,
       'DOCUMENT',
       CURRENT_TIMESTAMP,
       CURRENT_TIMESTAMP
FROM (
    SELECT DISTINCT ON (folder.study_group_id)
           folder.folder_id,
           folder.study_group_id
    FROM folder
    WHERE folder.parent_id IS NULL
      AND folder.deleted_at IS NULL
    ORDER BY folder.study_group_id, folder.folder_id
) root
CROSS JOIN (VALUES ('README.md'), ('일정.md')) AS document_name(name)
WHERE NOT EXISTS (
    SELECT 1
    FROM file existing_file
    JOIN folder existing_folder ON existing_folder.folder_id = existing_file.folder_id
    WHERE existing_folder.study_group_id = root.study_group_id
      AND existing_file.name = document_name.name
      AND existing_file.deleted_at IS NULL
);

INSERT INTO document (file_id, content)
SELECT file.file_id,
       CASE file.name
           WHEN 'README.md' THEN '# ' || study_group.name || E'\n'
           ELSE E'# 일정\n'
       END
FROM file
JOIN folder ON folder.folder_id = file.folder_id
JOIN study_group ON study_group.study_group_id = folder.study_group_id
WHERE file.name IN ('README.md', '일정.md')
  AND file.deleted_at IS NULL
  AND folder.deleted_at IS NULL
  AND NOT EXISTS (
      SELECT 1
      FROM document
      WHERE document.file_id = file.file_id
  );
