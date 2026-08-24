ALTER TABLE live_session
    ADD COLUMN chime_media_region VARCHAR(32),
    ADD COLUMN chime_audio_fallback_url VARCHAR(500),
    ADD COLUMN chime_audio_host_url VARCHAR(500),
    ADD COLUMN chime_event_ingestion_url VARCHAR(500),
    ADD COLUMN chime_screen_data_url VARCHAR(500),
    ADD COLUMN chime_screen_sharing_url VARCHAR(500),
    ADD COLUMN chime_screen_viewing_url VARCHAR(500),
    ADD COLUMN chime_signaling_url VARCHAR(500),
    ADD COLUMN chime_turn_control_url VARCHAR(500);
