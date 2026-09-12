INSERT INTO what_is_article_translation (
    article_id,
    locale,
    requested_source_version,
    content_version,
    generation_status,
    attempt_id,
    created_at,
    updated_at
)
SELECT
    article.id,
    'en',
    article.content_version,
    0,
    'PENDING',
    gen_random_uuid(),
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
FROM what_is_article article
WHERE article.deleted_at IS NULL
  AND article.published_at IS NOT NULL
  AND article.content_version > 0
  AND NOT EXISTS (
      SELECT 1
      FROM what_is_article_translation translation
      WHERE translation.article_id = article.id
        AND translation.locale = 'en'
        AND translation.deleted_at IS NULL
  );

-- Requeue only attempts rejected by the removed source-equivalence check.
UPDATE what_is_article_translation
SET generation_status = 'PENDING',
    attempt_id = gen_random_uuid(),
    openai_response_id = NULL,
    generation_model = NULL,
    generation_started_at = NULL,
    error_message = NULL,
    updated_at = CURRENT_TIMESTAMP
WHERE locale = 'en'
  AND published_at IS NULL
  AND generation_status = 'FAILED'
  AND error_message = '번역 과정에서 코드 블록이 변경되었습니다.';
