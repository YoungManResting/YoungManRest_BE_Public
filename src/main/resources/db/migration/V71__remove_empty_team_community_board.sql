DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM community_post post
        JOIN community_board board ON board.community_board_id = post.community_board_id
        WHERE board.slug = 'team'
    ) THEN
        RAISE EXCEPTION 'Cannot remove team community board while posts still reference it';
    END IF;

    DELETE FROM community_board WHERE slug = 'team';
END $$;
