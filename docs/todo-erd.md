# Todo ERD

```mermaid
erDiagram
    users ||--o{ todo_item : owns
    users ||--o{ todo_goal : owns

    users {
        bigint user_id PK
    }

    todo_item {
        bigint todo_id PK
        bigint user_id FK
        varchar title
        varchar description
        date plan_date NOT NULL
        date due_date
        boolean completed
        integer position
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at
    }

    todo_goal {
        bigint goal_id PK
        bigint user_id FK
        varchar title
        varchar description
        boolean completed
        timestamptz created_at
        timestamptz updated_at
        timestamptz deleted_at
    }
```

`plan_date`와 `due_date`는 한국 서비스의 달력 날짜이며 시간대 변환 대상이 아니다. `todo_goal`은 날짜가 없는 제목·본문 기반 목표다. 실제 시각인 생성·수정·삭제 시각은 `TIMESTAMPTZ`로 저장한다.
