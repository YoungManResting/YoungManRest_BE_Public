ALTER TABLE what_is_article
    ADD COLUMN research_response_id VARCHAR(100),
    ADD COLUMN research_sources JSONB NOT NULL DEFAULT '[]',
    ADD COLUMN generation_phase VARCHAR(20) NOT NULL DEFAULT 'RESEARCH';

UPDATE what_is_article
SET status = 'FAILED',
    error_message = '출처 검증 구조가 변경되어 이전 생성 작업을 다시 시작해야 합니다.'
WHERE status = 'GENERATING';
