CREATE UNIQUE INDEX ux_users_active_nickname_lower
    ON users (LOWER(nick_name))
    WHERE deleted_at IS NULL;
