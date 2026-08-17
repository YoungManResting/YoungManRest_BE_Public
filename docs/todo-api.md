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
- `POST /api/todos`: 생성. `title`, `description`, `date`, `dueDate` 전달
- `PATCH /api/todos/{todoId}`: 내용·날짜 수정
- `PATCH /api/todos/{todoId}/completion`: `{ "completed": true }`
- `DELETE /api/todos/{todoId}`: 삭제
- `PUT /api/todos/order`: 웹 정렬 저장. `{ "items": [{ "todoId", "date", "position" }] }`

`dueDate`는 `null`일 수 있지만 `date`보다 앞설 수 없다. 모바일은 정렬 UI를
제공하지 않으며, 날짜 이동만 수정 API로 저장한다.
