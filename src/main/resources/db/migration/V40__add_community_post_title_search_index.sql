CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_community_post_active_title_search
    ON community_post USING GIN (UPPER(title) gin_trgm_ops)
    WHERE deleted_at IS NULL;
