# What Is ERD

```mermaid
erDiagram
    users |o--o{ what_is_article : registers
    what_is_article {
        bigint id PK
        bigint created_by_user_id FK "기존 파일 이관 글만 NULL 허용"
        varchar topic
        varchar status "PENDING GENERATING PUBLISHED FAILED"
        varchar title
        varchar slug UK
        text article_markdown
        varchar meta_title
        varchar meta_description
        jsonb primary_keywords
        jsonb faqs
        jsonb sources
        varchar openai_response_id
        varchar generation_model
        text error_message
        timestamptz generation_started_at
        timestamptz published_at
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at
    }
```

토픽 등록부터 발행까지 하나의 행을 사용합니다. 생성 시각은 polling으로 updated_at이 바뀌어도 제한 시간을 계산할 수 있도록 분리합니다.
OpenAI 호출은 트랜잭션 밖에서 수행하며 결과를 저장할 때 상태와 response ID를 확인합니다.
발행 상태의 필수 데이터는 DB CHECK 제약으로 보호합니다.
