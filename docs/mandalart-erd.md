# 만다라트 ERD

```mermaid
erDiagram
    users ||--o{ mandalart_cell : owns

    users {
        bigint user_id PK
    }

    mandalart_cell {
        bigint mandalart_cell_id PK
        bigint user_id FK
        smallint grid_index
        smallint cell_index
        varchar content
        timestamptz created_at
        timestamptz updated_at
    }
```

- 한 사용자는 9개의 3×3 격자, 총 81개 셀을 가집니다.
- `(user_id, grid_index, cell_index)`은 유일합니다.
- `grid_index`와 `cell_index`는 모두 0부터 8까지의 위치입니다.
