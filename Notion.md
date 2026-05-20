# 게시판 API 토이 프로젝트 — 학습 정리

> 공공SI에서 Spring 위주로 일하던 개발자가 **모던 Spring 스택**을 익히기 위해 진행한 토이 프로젝트.
> SI에서 잘 안 다뤄지는 영역(JPA, Spring Security, JWT, 테스트, Docker, CI)을 직접 경험하는 게 목적.

- **레포**: https://github.com/oceanfromthewave/practiceSpring
- **기간**: 2026-05-19 ~ (진행 중)

---

## 기술 스택

| 분류 | 기술 |
|---|---|
| Language | Java 18 |
| Framework | Spring Boot 4.0.6 |
| Persistence | Spring Data JPA, Hibernate, H2 (인메모리) |
| Security | Spring Security 7, JJWT 0.12 |
| Test | JUnit 5, MockMvc, @SpringBootTest |
| Build / Infra | Gradle 9, Docker, GitHub Actions |

---

## 학습 타임라인

### 세션 1 — 프로젝트 셋업 + 게시판 CRUD (2026-05-19)

- Spring Initializr로 프로젝트 스캐폴드 생성
- H2 + JPA 설정 (`application.yml`)
- `User` / `Post` 도메인, JPA 연관관계
- 게시글 CRUD REST API + 페이징
- **N+1 문제 직접 체감 → 해결**

### 세션 2 — JWT 인증 (2026-05-19)

- Spring Security 7 + JJWT 의존성
- `SecurityConfig` 필터 체인 (Stateless)
- `JwtTokenProvider`, `JwtAuthenticationFilter`
- 로그인 API → JWT 발급
- `@AuthenticationPrincipal`로 인증 사용자 주입

### 세션 3 — 통합 테스트 (2026-05-20)

- JUnit 5 + MockMvc + `@SpringBootTest`
- `UserControllerTest` 5개, `PostControllerTest` 4개
- `@Transactional`로 테스트 격리, 헬퍼 메서드 패턴

### 세션 4 — Docker + CI (2026-05-20, 진행 중)

- GitHub Actions CI 워크플로
- Dockerfile (멀티스테이지 빌드)
- docker-compose + MySQL (예정)

---

## 핵심 개념 정리

### JPA

- **`@ManyToOne(fetch = LAZY)`** — 연관관계는 무조건 지연 로딩. 즉시 로딩(EAGER)은 불필요한 조회를 유발.
- **N+1 문제** — 목록 N건 조회 시 연관 엔티티를 건마다 추가 조회 → 1 + N 쿼리.
  - 해결: `@EntityGraph(attributePaths = {"author"})` — fetch join으로 한 번에 조회.
  - 실측: 게시글 5건 조회 시 SQL 6번 → 2번으로 감소.
- **dirty checking** — 영속 상태 엔티티의 필드를 바꾸면 트랜잭션 커밋 시 자동 UPDATE. `save()` 호출 불필요.
- **트랜잭션 전략** — 클래스에 `@Transactional(readOnly = true)`, 쓰기 메서드만 `@Transactional` 별도 지정.
- **OSIV(`open-in-view`)** — false로 끄는 게 정석. 영속성 컨텍스트 범위를 명시적으로 관리.

### 설계 / REST

- **DTO 분리** — 요청/응답, 상세/목록 용도별로 별도 DTO. 엔티티 직접 노출 금지.
- **정적 팩토리 메서드** — `XxxResponse.from(entity)`로 변환 책임을 DTO에 위임.
- **REST 컨벤션** — 명사형 URL + HTTP 메서드. 상태 코드(201/204/401/403/404/409)를 의미에 맞게.
- **`@RestControllerAdvice`** — 예외를 한 곳에서 잡아 일관된 JSON 응답으로.
- **엔티티 패턴** — `@NoArgsConstructor(PROTECTED)`, `@Builder` + private 생성자, setter 대신 의미 있는 메서드.

### Spring Security + JWT

- **Stateless 인증** — 세션 없이 매 요청 JWT로 인증. 서버 확장에 유리.
- **필터 체인** — `JwtAuthenticationFilter`(`OncePerRequestFilter`)가 토큰 검증 후 `SecurityContextHolder`에 인증 정보 저장.
- **JWT 구조** — Header.Payload.Signature. Payload는 인코딩일 뿐 암호화 아님 → 민감 정보 금지.
- **`@AuthenticationPrincipal`** — 인증된 사용자를 컨트롤러 파라미터로 자동 주입. 클라이언트가 신원을 직접 보내지 않음.
- **`BCryptPasswordEncoder.matches()`** — BCrypt는 매번 salt가 달라 단순 비교 불가, 전용 메서드로 검증.

### 테스트

- **`@SpringBootTest` + MockMvc** — 필터→컨트롤러→서비스→DB 전 구간 통합 검증.
- **`@Transactional` (테스트)** — 각 테스트 후 자동 롤백 → 테스트 간 데이터 격리.
- **given-when-then** — 테스트 가독성 표준 구조.
- **헬퍼 메서드** — 반복되는 준비(given) 로직 추출.
- **brittle test 피하기** — 자주 바뀌는 값(검증 메시지 등)까지 검증하지 않고 핵심 동작만.

### Docker / CI

- **멀티스테이지 빌드** — build 스테이지(JDK)에서 jar 생성, runtime 스테이지(JRE)는 jar만 복사 → 이미지 경량화.
- **레이어 / `.dockerignore`** — 불필요한 파일(빌드 산출물, .git)을 이미지에서 제외.
- **GitHub Actions** — push/PR마다 자동 빌드+테스트. 리눅스 러너라 한글 경로 문제 없음.

---

## 트러블슈팅 기록

실제로 막혔던 지점들 — 같은 문제 다시 만나면 빠르게 해결하기 위해 기록.

| 문제 | 원인 | 해결 |
|---|---|---|
| Gradle Wrapper 실행 실패 (`Unsupported major.minor version 52`) | `JAVA_HOME`이 옛 Java 7을 가리킴 | JDK 18로 `JAVA_HOME` 지정 |
| Spring Initializr 400 에러 | Spring Boot 3.3.5 버전이 너무 구버전 | 현재 안정 버전(4.0.6) 사용 |
| 앱 기동 실패 (Port 8080 in use) | 다른 프로세스가 점유 | `server.port`를 9090으로 변경 |
| 회원가입 JSON 파싱 에러 | PowerShell이 curl로 따옴표 전달 시 깨짐 | JSON을 파일로 저장 후 `--data-binary "@file"` |
| 게시글 작성 405 Method Not Allowed | `@PostMapping("/{id}")` 오타 (생성에 id 불필요) | `@PostMapping`으로 수정 |
| `@Value` 컴파일 에러 | `lombok.Value`를 잘못 import | `org.springframework.beans.factory.annotation.Value` |
| JWT 인증 시 403 (토큰 있는데도) | `BEARER_PREFIX = "Bearer"` — 끝 공백 누락 | `"Bearer "` (공백 포함) |
| 테스트 worker 실행 실패 (`GradleWorkerMain` 못 찾음) | 사용자 홈 경로의 한글(`김재현`) 인코딩 문제 | `GRADLE_USER_HOME`을 ASCII 경로(`C:\gradle-home`)로 |
| 테스트 `jsonPath` 심볼 못 찾음 | static import 누락 | `MockMvcResultMatchers.*` static import 추가 |
| `ObjectMapper` 패키지 혼동 | Jackson 3부터 `com.fasterxml.jackson` → `tools.jackson` | Spring Boot 4 환경은 `tools.jackson` 사용 |

---

## 다음 학습 계획

1. docker-compose + MySQL — H2에서 실DB로
2. 인증 실패 시 401 응답 (`AuthenticationEntryPoint`)
3. `PageImpl` JSON 직렬화 경고 해결
4. `jwt.secret` 환경 변수 분리
5. 댓글 도메인 추가
6. Refresh Token 흐름
7. Actuator + 모니터링

---

## 회고

- SI에서 5년 일해도 안 만져볼 수 있는 스택(JPA 연관관계, Spring Security, JWT, 테스트, Docker, CI)을 짧은 기간에 한 사이클 경험.
- 단순히 "동작하는 코드"가 아니라 **왜 그렇게 하는지**(LAZY 전략, DTO 분리, Stateless 인증, 멀티스테이지 빌드)를 이해하는 데 집중.
- 트러블슈팅 과정 자체가 학습 — 특히 `"Bearer "` 공백, `@Value` import 함정 같은 건 한 번 겪으면 평생 기억.
