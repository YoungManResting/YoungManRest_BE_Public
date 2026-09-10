UPDATE study_group_member
SET rejected_at = updated_at
WHERE status = 'REJECTED';
