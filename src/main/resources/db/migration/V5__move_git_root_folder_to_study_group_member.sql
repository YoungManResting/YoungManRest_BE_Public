ALTER TABLE study_group_member
    ADD COLUMN git_root_folder VARCHAR(200);

UPDATE study_group_member member
SET git_root_folder = study_group.github_directory_name
FROM study_group
WHERE member.study_group_id = study_group.study_group_id
  AND study_group.github_directory_name IS NOT NULL;

ALTER TABLE study_group
    DROP COLUMN github_directory_name;
