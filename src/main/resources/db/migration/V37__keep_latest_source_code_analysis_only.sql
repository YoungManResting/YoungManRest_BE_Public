DELETE FROM study_group_source_code_analysis analysis
USING (
    SELECT source_code_analysis_id
    FROM (
        SELECT source_code_analysis_id,
               ROW_NUMBER() OVER (
                   PARTITION BY source_code_id
                   ORDER BY created_at DESC, source_code_analysis_id DESC
               ) AS row_number
        FROM study_group_source_code_analysis
    ) ranked
    WHERE ranked.row_number > 1
) old
WHERE analysis.source_code_analysis_id = old.source_code_analysis_id;

UPDATE study_group_source_code_analysis
SET version_number = 1;

ALTER TABLE study_group_source_code_analysis
    DROP CONSTRAINT IF EXISTS uk_source_code_analysis_version;

ALTER TABLE study_group_source_code_analysis
    ADD CONSTRAINT uk_source_code_analysis_source_code UNIQUE (source_code_id);
