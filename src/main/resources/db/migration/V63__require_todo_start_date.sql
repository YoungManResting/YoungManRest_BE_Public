UPDATE todo_item
SET plan_date = (created_at AT TIME ZONE 'Asia/Seoul')::date
WHERE plan_date IS NULL;

ALTER TABLE todo_item
    ALTER COLUMN plan_date SET NOT NULL;

ALTER TABLE todo_item
    DROP CONSTRAINT IF EXISTS ck_todo_item_due_date;

ALTER TABLE todo_item
    ADD CONSTRAINT ck_todo_item_due_date
    CHECK (due_date IS NULL OR due_date >= plan_date);
