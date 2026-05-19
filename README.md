# practiceSpring — 게시판 API (학습용 토이)

공공SI에서 Spring 위주로 일하던 개발자가 **모던 Spring 스택**을 익히기 위해 만드는 토이 프로젝트.
JPA, Spring Security + JWT, REST 컨벤션, 예외 처리 등 SI에서 잘 안 다뤄지는 부분을 직접 경험하는 게 목적.

## 기술 스택

- **Language**: Java 18
- **Framework**: Spring Boot 4.0.6
- **Persistence**: Spring Data JPA + Hibernate, H2 (인메모리, MySQL 호환 모드)
- **Security**: Spring Security 7 + JJWT 0.12
- **Build**: Gradle 9 (Wrapper 포함)

## 실행 방법

### 사전 준비

- JDK 18 설치 (또는 Java 17+ 대응 시 `build.gradle`의 `JavaLanguageVersion`을 맞추기)
- `gradle.properties` 파일을 프로젝트 루트에 만들고 JDK 경로 지정:

```properties
org.gradle.java.home=C:/Program Files/Java/jdk-18.0.2.1
```

### 실행

```bash
./gradlew bootRun       # macOS/Linux
.\gradlew.bat bootRun   # Windows
```

- 포트: `9090` (8080 충돌 회피, `application.yml`에서 변경 가능)
- H2 콘솔: `http://localhost:9090/h2-console`
  - JDBC URL: `jdbc:h2:mem:boarddb`
  - User: `sa` / Password: (빈값)

## API 개요

### 인증 불필요

| Method | Path | 설명 |
|---|---|---|
| `POST` | `/api/users/signup` | 회원가입 |
| `POST` | `/api/users/login` | 로그인 → JWT 발급 |
| `GET` | `/api/posts` | 게시글 목록 (페이징) |
| `GET` | `/api/posts/{id}` | 게시글 단건 조회 |

### 인증 필요 (`Authorization: Bearer <token>` 헤더)

| Method | Path | 설명 |
|---|---|---|
| `POST` | `/api/posts` | 게시글 작성 |
| `PUT` | `/api/posts/{id}` | 게시글 수정 (작성자 본인만) |
| `DELETE` | `/api/posts/{id}` | 게시글 삭제 (작성자 본인만) |

## 학습 포인트 정리

- **JPA 연관관계**: `@ManyToOne(fetch = LAZY)` + `@JoinColumn`, 단방향 우선
- **N+1 문제 체감 → 해결**: `@EntityGraph(attributePaths = {"author"})`로 fetch join
- **트랜잭션 전략**: 클래스 레벨 `@Transactional(readOnly = true)` + 쓰기 메서드만 별도 지정
- **DTO 분리**: 요청/응답, 상세/목록 — 엔티티 직접 노출 X
- **Spring Security 7 함수형 설정**: SecurityFilterChain 빈 + 람다 체이닝
- **JWT 무상태 인증**: `OncePerRequestFilter` + `SecurityContextHolder` + `@AuthenticationPrincipal`
- **REST 컨벤션**: 명사 URL + HTTP 메서드, 상태 코드(201/204/401/403/404/409) 의미 있게 사용
- **`@RestControllerAdvice`**로 예외 일괄 처리

## 알려진 미해결 과제 (다음 학습 후보)

1. 인증 실패 시 401(현재 403) — `AuthenticationEntryPoint` 추가
2. `updatedAt` 응답 시점 불일치 — 트랜잭션/Auditing flush 타이밍
3. `PageImpl` JSON 직렬화 경고 — `PagedModel` 또는 응답 DTO 래퍼
4. `jwt.secret` 시크릿 관리 — 환경 변수 / Vault로 분리
5. 댓글 도메인 추가
6. JUnit + MockMvc 통합 테스트
7. Refresh Token 흐름
