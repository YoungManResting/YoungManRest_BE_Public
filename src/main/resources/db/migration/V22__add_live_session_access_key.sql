ALTER TABLE live_session
    ADD COLUMN access_key VARCHAR(36);

UPDATE live_session
SET access_key = gen_random_uuid()::text
WHERE access_key IS NULL;

ALTER TABLE live_session
    ALTER COLUMN access_key SET NOT NULL;
