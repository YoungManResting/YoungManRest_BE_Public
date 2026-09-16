# Vibe Coach ERD

```mermaid
erDiagram
    users ||--o{ vibe_coach_conversation : starts
    vibe_coach_audience ||--o{ vibe_coach_problem : contains
    vibe_coach_problem ||--o{ vibe_coach_conversation : attempted
    vibe_coach_conversation ||--o{ vibe_coach_submission : records
```

- `vibe_coach_audience`: 서비스 대상 카테고리와 공통 평가 지침
- `vibe_coach_problem`: 문제 본문, 루브릭, 모범 프롬프트와 선택적 썸네일
- `vibe_coach_conversation`: 한 사용자가 한 문제를 풀이하는 대화 단위
- `vibe_coach_submission`: 대화 안에서 제출한 프롬프트와 AI 답변·평가·점수

문제의 숫자 PK는 데이터셋과 API에서 공통으로 사용한다. 상세 URL은 제목 기반 `slug`와 PK를 합친
`{problem-slug}-{problem-id}` 형식이며, 제목 변경과 무관한 조회 키는 마지막 숫자 ID이다.
