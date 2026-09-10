CREATE TABLE ai_competency_actor (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    actor_key UUID NOT NULL UNIQUE,
    user_id BIGINT UNIQUE REFERENCES users(user_id),
    guest_token_hash VARCHAR(64) UNIQUE,
    guest_expires_at TIMESTAMPTZ,
    avatar_number INTEGER NOT NULL CHECK (avatar_number BETWEEN 1 AND 50),
    CHECK ((user_id IS NOT NULL AND guest_token_hash IS NULL AND guest_expires_at IS NULL)
        OR (user_id IS NULL AND guest_token_hash IS NOT NULL AND guest_expires_at IS NOT NULL))
);

CREATE TABLE ai_competency_chat_message (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    actor_id BIGINT NOT NULL REFERENCES ai_competency_actor(id),
    client_message_id UUID NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    avatar_number INTEGER NOT NULL CHECK (avatar_number BETWEEN 1 AND 50),
    content VARCHAR(300) NOT NULL CHECK (length(trim(content)) > 0),
    created_at TIMESTAMPTZ NOT NULL,
    UNIQUE (actor_id, client_message_id)
);

CREATE TABLE ai_competency_clear_event (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    actor_id BIGINT NOT NULL REFERENCES ai_competency_actor(id),
    client_completion_id UUID NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    avatar_number INTEGER NOT NULL CHECK (avatar_number BETWEEN 1 AND 50),
    game_slug VARCHAR(32) NOT NULL,
    game_title VARCHAR(50) NOT NULL,
    mode VARCHAR(8) NOT NULL CHECK (mode IN ('practice', 'real')),
    completed_at TIMESTAMPTZ NOT NULL,
    UNIQUE (actor_id, client_completion_id)
);

