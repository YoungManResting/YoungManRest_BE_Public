CREATE INDEX idx_community_post_active_created_at
    ON community_post (created_at DESC)
    WHERE deleted_at IS NULL;

CREATE INDEX idx_community_post_active_view_created_at
    ON community_post (view_count DESC, created_at DESC)
    WHERE deleted_at IS NULL;
