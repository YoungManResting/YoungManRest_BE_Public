ALTER TABLE community_post
    ADD COLUMN view_count BIGINT NOT NULL DEFAULT 0;

CREATE INDEX idx_community_post_view_count
    ON community_post (view_count DESC, created_at DESC)
    WHERE deleted_at IS NULL;
