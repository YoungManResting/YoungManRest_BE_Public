# YoungManRest BE

YoungManRest 백엔드 서버입니다.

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

## 테스트 실행

STS에서 프로젝트를 우클릭하고 `Run As > JUnit Test`를 선택합니다.

테스트 지원 클래스는 다음 역할을 담당합니다.
- `TestContainerSupport`: PostgreSQL·Redis 컨테이너 실행 및 동적 접속 정보 등록
- `DataJpaSupport`: JPA 슬라이스 테스트 공통 설정
- `ApiSupport`: API 통합 테스트 공통 설정
- `FlywayMigrationTest`: 모든 마이그레이션 적용 여부 검증

Testcontainers와 로컬 Docker API 버전이 충돌하는 환경에서는 `src/test/resources/docker-java.properties`의 호환 API 버전을 확인합니다.

