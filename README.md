# 쉬었음닷컴 · 백엔드

Java 21과 Spring Boot 기반의 스터디 및 커뮤니티 API입니다.

로컬 실행 전 `JUDGE_INTERNAL_TOKEN`, `COLLABORATION_TOKEN_SECRET`, `COLLABORATION_INTERNAL_SECRET`에 각각 별도의 임의 값을 설정하세요. 연동하는 로컬 채점 서버와 협업 서버에도 대응하는 값을 설정합니다.

공개본은 새 로컬 데이터베이스에서 사용하세요. 운영 배포 설정과 바이브 코치의 문제·채점 데이터는 제외했습니다. 기존 운영 DB에 이 마이그레이션을 적용하지 마세요.

## Git Convention

### Commit Convention

커밋 메시지는 다음 형식을 사용합니다.

```text
<type>: <description>
```

| Type | 설명 |
| --- | --- |
| `feat` | 새로운 기능 추가 |
| `fix` | 버그 수정 |
| `refactor` | 기능 변경 없는 코드 구조 개선 |
| `test` | 테스트 코드 추가 또는 수정 |
| `docs` | 문서 추가 또는 수정 |
| `chore` | 설정, 패키지 구조 등 기타 작업 |
| `build` | 빌드 및 의존성 설정 변경 |
| `ci` | CI/CD 설정 변경 |

설명은 영문 대문자로 시작하고 변경 내용을 간결하게 작성합니다.

```text
feat: Implement study group creation
fix: Handle expired group invitation
docs: Add project setup guide
```

### Branch Convention

- `main`: 배포 가능한 안정 버전
- `dev`: 다음 배포를 위한 개발 버전

작업 브랜치는 `dev`에서 생성하고 다음 형식을 사용합니다.

```text
<type>/<issue-number>-<description>
```

브랜치 타입은 `feat`, `fix`, `refactor`, `chore`, `docs`를 사용하며 설명은 영문 소문자와 하이픈으로 작성합니다.

```text
feat/1-create-study-group
fix/2-redis-connection
docs/3-update-readme
```

Allow merge commits 로 통일

## 기술 스택

- Java 21
- Spring Boot 3.5.6
- Spring Data JPA, QueryDSL 5.1.0
- PostgreSQL, Flyway
- Redis
- Spring Security, OAuth2 Client
- Testcontainers

## 현재 구성

- PostgreSQL 기반 JPA 엔티티 및 연관관계
- `BaseEntity`의 생성·수정·삭제 시각과 JPA Auditing
- QueryDSL `JPAQueryFactory` 설정 및 Q 클래스 생성
- Flyway 버전 기반 스키마 마이그레이션
- PostgreSQL·Redis Testcontainers 공통 테스트 지원
- 공통 API 예외 응답 및 전역 예외 처리
- Redis 연결 정보 외부 설정

## 인증 API

- 로그인 시작: `GET /oauth2/authorization/{google|apple|github}`
- OAuth 콜백: `/api/auth/oauth2/callback/{google|apple|github}`
- CSRF 토큰 발급: `GET /api/auth/csrf`
- 현재 로그인 사용자 조회: `GET /api/users/me`
- 로그아웃: `POST /api/auth/logout`

인증은 Redis에 저장하는 서버 세션으로 관리하며, 브라우저에는 `HttpOnly`의 `SESSION` 쿠키만
전달합니다. 기본값은 `SameSite=Lax`이고, Apple의 cross-site POST 콜백을 받는 배포 환경은
`Secure`, `SameSite=None`을 사용합니다. 세션은 7일 동안 활동이 없으면 만료됩니다. CSRF 토큰은 Spring
Security 기본 구현(`HttpSessionCsrfTokenRepository`)으로 세션에 보관하므로 `XSRF-TOKEN`
쿠키를 내려주지 않습니다. 상태를 바꾸는 요청 전에 프론트엔드는 CSRF 토큰 API를 호출하고,
반환된 `token`을 `headerName` 값(`X-CSRF-TOKEN`)의 요청 헤더에 담아 전송해야 합니다.
로그아웃은 Spring Security의 표준 로그아웃 처리로 Redis 세션을 제거한 뒤 `204 No Content`를
반환합니다.

로그인 시작 경로는 Spring Security 표준 `/oauth2/authorization/{registrationId}`를 그대로
사용합니다. `/api/auth` 아래로 옮기면 `OAuth2AuthorizationRequestRedirectFilter`가
`/api/auth/csrf` 같은 형제 경로를 `registrationId`로 해석해 실패하므로, 이 접두어는
authorization 엔드포인트 전용으로 둡니다.

### 배포 URL 설정

- 운영 API: `https://api.쉬었음.com`
- 로컬 API: `http://127.0.0.1:8080`

브라우저 트래픽은 프론트 오리진(`https://쉬었음.com`)의 리버스 프록시가 `/api/*`와
`/oauth2/*`를 백엔드로 넘겨 처리합니다. 세션 쿠키가 프론트 오리진에 붙으므로 OAuth 왕복도
같은 오리진에서 끝나야 하며, 콜백을 `api.쉬었음.com`으로 받으면 세션 쿠키가 전달되지 않아
`authorization_request_not_found`로 실패합니다. `api.쉬었음.com`은 API 서버 자체 오리진이며,
이 오리진으로 직접 들어오는 브라우저 요청에 대해서만 `FRONTEND_URL`을 credentials CORS
origin으로 허용합니다.

```text
FRONTEND_URL=https://쉬었음.com
GOOGLE_REDIRECT_URI=https://쉬었음.com/api/auth/oauth2/callback/google
APPLE_REDIRECT_URI=https://쉬었음.com/api/auth/oauth2/callback/apple
GITHUB_REDIRECT_URI=https://쉬었음.com/api/auth/oauth2/callback/github
SESSION_COOKIE_SECURE=true
SESSION_COOKIE_SAME_SITE=None
```

## STS 실행 준비

### 1. 필수 프로그램

- JDK 21
- Spring Tool Suite 4
- Docker Desktop
- 로컬 실행용 PostgreSQL 17 이상
- 로컬 실행용 Redis 7 이상

테스트에서는 Testcontainers가 PostgreSQL과 Redis 컨테이너를 자동으로 실행하므로 Docker Desktop만 실행되어 있으면 됩니다.

Windows에서는 Gradle 및 테스트 워커의 경로 문제를 피하기 위해 프로젝트를 영문 경로에 두는 것을 권장합니다.

### 2. Lombok 설치

1. STS를 종료합니다.
2. Lombok JAR를 실행합니다.
3. 설치 대상 IDE로 `SpringToolSuite4.exe`를 선택합니다.
4. 설치 완료 후 STS를 다시 실행합니다.
5. `Window > Preferences > Java > Compiler > Annotation Processing`에서 annotation processing을 활성화합니다.

Lombok이 정상적으로 인식되지 않으면 STS를 재시작한 뒤 `Project > Clean`을 실행합니다.

### 3. 프로젝트 가져오기

STS에서 다음 순서로 프로젝트를 가져옵니다.

1. `File > Import`
2. `Gradle > Existing Gradle Project`
3. 프로젝트 루트 디렉터리 선택
4. Gradle JVM을 JDK 21로 지정
5. Import 완료 후 프로젝트 우클릭
6. `Gradle > Refresh Gradle Project`


## PostgreSQL 준비

로컬 PostgreSQL에 기본 데이터베이스를 생성합니다.

```sql
CREATE DATABASE youngmanrest;
```

Docker로 실행하는 경우에는 아래 명령으로 PostgreSQL과 Redis를 실행할 수 있습니다.

```bash
docker run -d --name rested-postgres --restart unless-stopped \
  -e POSTGRES_DB=youngmanrest \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  -v rested-postgres-data:/var/lib/postgresql/data \
  postgres:17-alpine

docker run -d --name rested-redis --restart unless-stopped \
  -p 6379:6379 \
  -v rested-redis-data:/data \
  redis:7-alpine redis-server --appendonly yes
```

### 팀 로컬 접속 설정

공통 설정은 `src/main/resources/application.yml`에 관리합니다. 각 개발자는
`application-local.yml.example`을 `application-local.yml`로 복사한 뒤 본인의
로컬 접속 정보를 입력합니다. `application-local.yml`은 Git에 포함되지 않습니다.

```bash
cp src/main/resources/application-local.yml.example \
  src/main/resources/application-local.yml
```

OpenAI 키는 프로젝트 루트의 로컬 전용 `.env`에서만 관리합니다. `.env`는 Git에
포함되지 않으며 애플리케이션이 시작될 때 자동으로 읽습니다.

```bash
cp .env.example .env
```

`.env`에는 `OPENAI_API_KEY` 하나만 설정합니다. `application-local.yml`에는
OpenAI 키를 추가하지 않습니다.

기본 프로필은 `local`이므로 별도 옵션 없이 `./gradlew bootRun`으로 실행할 수 있습니다.
다른 프로필을 실행할 때는 `SPRING_PROFILES_ACTIVE=<profile>` 환경 변수를 지정합니다.

애플리케이션 시작 시 Flyway가 `src/main/resources/db/migration`의 마이그레이션을 순서대로 적용합니다. 이미 적용된 마이그레이션 파일은 수정하지 않고, 스키마 변경 시 다음 버전 파일을 추가합니다.

```text
V1__init_schema.sql
V2__add_example_column.sql
```

애플리케이션을 재실행해도 적용 완료된 마이그레이션은 다시 실행되지 않습니다.

## QueryDSL Q 클래스 생성

프로젝트 루트에서 다음 명령을 실행합니다.

```powershell
.\gradlew.bat clean compileJava
```

생성된 Q 클래스는 다음 디렉터리에서 확인할 수 있습니다.

```text
build/generated/sources/annotationProcessor/java/main
```

명령 실행 후 STS에서 `Gradle > Refresh Gradle Project`를 실행합니다.

## 애플리케이션 실행

1. PostgreSQL과 Redis를 실행합니다.
2. STS에서 `YoungManRestBeApplication.java`를 선택합니다.
3. `Run As > Spring Boot App`을 실행합니다.

기본 포트는 `8080`입니다.

## GitHub App 설정

소스 코드 저장소 연결과 푸시는 GitHub OAuth 토큰을 사용하지 않고 GitHub App 설치 토큰만 사용합니다.
GitHub App에는 다음 값을 설정합니다.

- Setup URL: `${FRONTEND_URL}/api/github/installations/callback`
  - 운영: `https://xn--os4bm5dj7a.com/api/github/installations/callback`
  - 로컬: `http://127.0.0.1:3010/api/github/installations/callback`
- Request user authorization (OAuth) during installation: 비활성화
- Repository access: `Only select repositories`
- Repository permissions: `Contents` Read and write

백엔드 실행 환경에는 다음 환경 변수를 주입합니다. PEM은 파일 경로가 아니라 파일 전체 내용입니다.

```text
APP_GITHUB_APP_INSTALL_URL=https://github.com/apps/<app-slug>/installations/new
APP_GITHUB_APP_ID=<app-id>
APP_GITHUB_APP_PRIVATE_KEY=<private-key-pem>
```

설치 화면에서 접근을 허용할 저장소를 하나 이상 선택합니다. 설치 완료 후 백엔드는 설치 ID를
저장하며, 소스 코드를 push할 때 승인된 저장소 목록 중 하나를 선택해 제한된 설치 토큰으로
push합니다.

## 운영 배포

`main` 브랜치에 변경이 반영되면 GitHub Actions가 테스트를 실행하고 ARM64 이미지를
Amazon ECR에 게시한 뒤 ECS Fargate 서비스를 갱신합니다. AWS 인증에는 장기 액세스 키가
아닌 GitHub OIDC를 사용합니다.

운영 비밀값은 GitHub Actions Repository Secrets에 보관합니다. 협업 서비스의 두 비밀값은
백엔드 배포가 AWS Systems Manager Parameter Store에 동기화하며, 백엔드와 협업 서버 ECS
작업은 그 Parameter Store 값을 런타임에 주입받습니다. 이 동기화 후 협업 서버를 새로
배포해 두 서비스가 같은 값을 사용하게 합니다. Flyway 마이그레이션은 새 ECS 작업이
시작될 때 적용되며, 이미 운영에 적용된 마이그레이션 파일은 수정하지 않습니다.

## 테스트 실행

STS에서 프로젝트를 우클릭하고 `Run As > JUnit Test`를 선택합니다.

테스트 지원 클래스는 다음 역할을 담당합니다.
- `TestContainerSupport`: PostgreSQL·Redis 컨테이너 실행 및 동적 접속 정보 등록
- `DataJpaSupport`: JPA 슬라이스 테스트 공통 설정
- `ApiSupport`: API 통합 테스트 공통 설정
- `FlywayMigrationTest`: 모든 마이그레이션 적용 여부 검증

Testcontainers와 로컬 Docker API 버전이 충돌하는 환경에서는 `src/test/resources/docker-java.properties`의 호환 API 버전을 확인합니다.
