ALTER TABLE community_post
    ADD COLUMN source_url VARCHAR(2048);

CREATE UNIQUE INDEX uix_community_post_source_url
    ON community_post (source_url)
    WHERE source_url IS NOT NULL;
