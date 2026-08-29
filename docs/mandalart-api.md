# 만다라트 API

## `GET /api/mandalart`

로그인 사용자의 81개 셀을 반환합니다. 아직 저장된 내용이 없는 셀의 `content`는 빈 문자열입니다.

## `PUT /api/mandalart`

81개 셀 전체를 저장합니다. 브라우저는 입력을 0.5초간 디바운스한 뒤 호출합니다.

```json
{
  "cells": [
    { "gridIndex": 0, "cellIndex": 0, "content": "목표" }
  ]
}
```

위 예시는 한 항목만 표시한 것입니다. `cells`는 중복 없는 81개 좌표를 모두 포함해야 하며, 각 `content`는 최대 120자입니다.
