# Todo API contract

모바일과 웹은 아래의 동일한 JSON 계약을 사용한다. 날짜는 KST 서비스 달력의
`YYYY-MM-DD` 값이며, UTC 시각으로 변환하지 않는다.

```json
{
  "todoId": 1,
  "title": "할 일",
  "description": "상세 내용",
  "date": "2026-08-17",
  "dueDate": "2026-08-20",
  "completed": false,
  "position": 0
}
```

- `GET /api/todos?date=YYYY-MM-DD`: 날짜별 조회. `date` 생략 시 전체 조회
- `GET /api/todos/history?page=0&size=10`: 시작일 내림차순 목록 조회
- `POST /api/todos`: 생성. `title`, `description`, `date`, `dueDate` 전달
- `PATCH /api/todos/{todoId}`: 내용·날짜 수정
- `PATCH /api/todos/{todoId}/completion`: `{ "completed": true }`
- `DELETE /api/todos/{todoId}`: 삭제
- `PUT /api/todos/order`: 웹 정렬 저장. `{ "items": [{ "todoId", "date", "position" }] }`

목표는 날짜 기반 Todo와 분리되어 있으며, 시작일과 마감일이 없다.

```json
{
  "goalId": 1,
  "title": "목표",
  "description": "본문",
  "completed": false
}
```

- `GET /api/todo-goals`: 미완료 목표 우선 목록 조회
- `POST /api/todo-goals`: 생성. `title`, `description` 전달
- `PATCH /api/todo-goals/{goalId}/completion`: `{ "completed": true }`

`date`(시작일)는 모든 생성·수정·정렬 요청에서 필수다. `dueDate`는 `null`일 수
있지만 `date`보다 앞설 수 없다. 기존 날짜 없는 계획은 마이그레이션 시 생성 시각의
한국 날짜로 보정한다. 모바일은 정렬 UI를 제공하지 않으며, 날짜 이동만 수정 API로 저장한다.
