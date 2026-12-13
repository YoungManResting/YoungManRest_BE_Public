-- Test-only rows. Each test runs within a rollback transaction.
UPDATE vibe_coach_audience
SET evaluation_guidelines = '{"normalizedScoring":{"maximumScorePerQuestion":100}}'::jsonb;

INSERT INTO vibe_coach_problem (
    problem_id, audience_id, slug, title, learning_objective, scenario,
    constraints, expected_output, rubric, exemplar_prompt, exemplar_response, display_order
)
SELECT offset_id + i, audience, 'example-' || i, 'Exercise ' || i, 'Practice',
       'Example scenario ' || i, '[1,2,3,4,5,6,7,8]'::jsonb, '{}'::jsonb,
       '[1,2,3,4]'::jsonb, 'Sample prompt ' || i, 'Sample answer ' || i, i
FROM (VALUES (2, 0, 50), (1, 50, 50), (3, 100, 25), (4, 125, 25))
    AS groups(audience, offset_id, amount)
CROSS JOIN LATERAL generate_series(1, amount) AS series(i);
