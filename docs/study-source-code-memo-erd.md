# 소스코드 메모 ERD

```text
source_code (file_id PK)
        1
        |
        | 0..1
source_code_memo (source_code_id PK, FK -> source_code.file_id)
  - completed
  - time_complexity
  - space_complexity
  - approach
  - key_idea
```

메모는 작성자의 소스코드에 종속된다. `source_code_id`를 PK와 FK로 함께 사용하므로 각 소스코드에는 메모 행이 최대 하나만 존재한다.
