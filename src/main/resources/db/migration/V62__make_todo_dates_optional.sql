ALTER TABLE todo_item
    ALTER COLUMN plan_date DROP NOT NULL;

ALTER TABLE todo_item
    DROP CONSTRAINT IF EXISTS ck_todo_item_due_date;

ALTER TABLE todo_item
    ADD CONSTRAINT ck_todo_item_due_date
        CHECK (due_date IS NULL OR (plan_date IS NOT NULL AND due_date >= plan_date));
