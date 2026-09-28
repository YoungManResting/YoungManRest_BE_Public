UPDATE community_comment
SET parent_comment_id = NULL
WHERE parent_comment_id IN (
    SELECT comment.community_comment_id
    FROM community_comment comment
    JOIN community_post post ON post.community_post_id = comment.community_post_id
    JOIN community_board board ON board.community_board_id = post.community_board_id
    WHERE board.slug = 'team'
);

DELETE FROM community_comment
WHERE community_post_id IN (
    SELECT post.community_post_id
    FROM community_post post
    JOIN community_board board ON board.community_board_id = post.community_board_id
    WHERE board.slug = 'team'
);

DELETE FROM community_attachment
WHERE community_post_id IN (
    SELECT post.community_post_id
    FROM community_post post
    JOIN community_board board ON board.community_board_id = post.community_board_id
    WHERE board.slug = 'team'
);

DELETE FROM community_post
WHERE community_board_id IN (
    SELECT community_board_id FROM community_board WHERE slug = 'team'
);

DELETE FROM community_board WHERE slug = 'team';
