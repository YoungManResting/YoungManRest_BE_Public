UPDATE what_is_article
SET faqs = (
    SELECT jsonb_agg(
        jsonb_build_object(
            'question', faq.value -> 'question',
            'answer', to_jsonb(regexp_replace(
                faq.value ->> 'answer',
                '\[([^]]+)\]\(https://[^[:space:])]+\)',
                '\1',
                'g'
            )),
            'citations', COALESCE(citations.value, '[]'::jsonb)
        )
    )
    FROM jsonb_array_elements(faqs) AS faq(value)
    LEFT JOIN LATERAL (
        SELECT jsonb_agg(jsonb_build_object('title', match[1], 'url', match[2])) AS value
        FROM regexp_matches(
            faq.value ->> 'answer',
            '\[([^]]+)\]\((https://[^[:space:])]+)\)',
            'g'
        ) AS match
    ) AS citations ON true
);
