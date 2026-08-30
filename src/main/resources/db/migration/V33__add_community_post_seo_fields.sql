ALTER TABLE community_post
    ADD COLUMN seo_slug VARCHAR(200),
    ADD COLUMN primary_keywords JSONB,
    ADD COLUMN meta_description VARCHAR(320),
    ADD COLUMN faqs JSONB,
    ADD COLUMN ai_summary TEXT;
