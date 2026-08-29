ALTER TABLE community_comment
    ADD COLUMN parent_comment_id BIGINT REFERENCES community_comment (community_comment_id);

CREATE INDEX idx_community_comment_parent_id
    ON community_comment (parent_comment_id)
    WHERE deleted_at IS NULL;
