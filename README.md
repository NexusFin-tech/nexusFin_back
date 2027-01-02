# nexusFin_back

여신(대출 신청·상환) 사이드 프로젝트의 백엔드입니다. 현재 범위는 로그인, 내 정보 조회, 직원 등록과 목록 조회입니다.

## 기술 스택

| 구분 | 버전 |
|---|---|
| Java | 21 |
| Spring Boot | 4.0.11 (Web MVC, Data JPA, Security, Validation) |
| 빌드 | Gradle Kotlin DSL (Wrapper 포함) |
| DB | Oracle 26ai (팀 공용 Oracle Cloud DB), Flyway |
| 인증 | JWT HS256 (Spring Security OAuth2 Resource Server) |
| API 문서 | springdoc-openapi 3.0.3 |
| 테스트 | JUnit, Testcontainers |

springdoc은 Spring Boot 버전에 맞춰야 합니다. 3.0.x가 Boot 4.0용이고, 3.1.x는 4.1, 3.2.x 이상은 4.2 기준입니다.

## 실행 방법

JDK 21과 팀 공용 DB의 Wallet이 필요합니다.

1. `.env.example`을 `.env`로 복사하고 `DB_PASSWORD`와 `JWT_SECRET`(32바이트 이상)을 채웁니다.

   ```bash
   cp .env.example .env
   openssl rand -hex 32   # JWT_SECRET 값 생성 예
   ```

2. 팀에서 받은 Wallet을 `C:\wallet\Wallet_nexusfin`에 풉니다. 다른 위치에 두면 `.env`에 `DB_URL`을 지정합니다. Wallet과 비밀번호는 커밋하지 않습니다.

3. 애플리케이션을 실행합니다. 테이블은 Flyway가 만듭니다.

   ```bash
   ./gradlew bootRun
   ```

4. Swagger에 접속합니다: <http://localhost:8080/swagger-ui.html>

   로그인 → 응답의 `accessToken`을 **Authorize**에 입력(`Bearer ` 없이 토큰만) → `/api/members/me` 호출

공용 DB이므로 마이그레이션을 추가하거나 바꿀 때는 팀에 먼저 공유합니다. 애플리케이션을 실행하면 Flyway가 바로 적용합니다.

### 테스트

```bash
./gradlew build
```

Testcontainers가 Oracle을 따로 띄우므로 Docker가 켜져 있어야 합니다. 공용 DB에는 접속하지 않습니다.

## API

| 메서드 | 경로 | 인증 | 설명 |
|---|---|---|---|
| GET | `/api/members` | JWT | 직원 목록 조회 |
| POST | `/api/members` | JWT | 직원 등록 (201) |
| POST | `/api/auth/login` | 불필요 | 로그인, Access Token 발급 (3시간) |
| POST | `/api/auth/extend` | JWT | 로그인 시간 초기화, Access Token 재발급 |
| GET | `/api/members/me` | JWT | 내 정보 조회 |
| PUT | `/api/members/me/password` | JWT | 내 비밀번호 변경 (204) |
| GET | `/api/members/{memberId}` | JWT | 직원 정보 조회 |
| PUT | `/api/members/{memberId}` | JWT | 직원 정보 수정 |
| POST | `/api/members/{memberId}/password-reset` | JWT | 비밀번호 초기화, 임시 비밀번호 발급 |
| GET | `/api/loans` | JWT | 채권 목록 조회 |
| GET | `/api/loans/{loanId}` | JWT | 채권 상세 조회 (고객, 신청, 거래원장, 법착 포함) |
| GET | `/api/customers` | JWT | 고객 목록 조회 |
| GET | `/api/menus` | JWT | 내가 쓸 수 있는 메뉴 조회 |
| GET | `/api/menus/all` | JWT | 전체 메뉴 조회 (숨긴 메뉴 포함) |
| POST | `/api/menus` | JWT | 메뉴 등록 (201) |
| PUT | `/api/menus/{menuId}` | JWT | 메뉴 수정 |
| PUT | `/api/menus/order` | JWT | 메뉴 순서 변경 (204) |
| DELETE | `/api/menus/{menuId}` | JWT | 메뉴 삭제 (204) |
| GET | `/api/menu-permissions` | JWT | 메뉴별 권한 조회 |
| PUT | `/api/menu-permissions/{menuId}` | JWT | 메뉴 권한 변경 |
| GET | `/api/organizations` | JWT | 조직 목록 조회 |
| POST | `/api/organizations` | JWT | 조직 등록 (201) |
| PUT | `/api/organizations/{orgId}` | JWT | 조직 수정 |
| PUT | `/api/organizations/{orgId}/members` | JWT | 소속 직원 변경 |
| DELETE | `/api/organizations/{orgId}` | JWT | 조직 삭제 (204) |

메뉴 권한

- 메뉴마다 전체 직원, 또는 지정한 조직과 직원만 쓸 수 있게 정합니다. 조직에 준 권한은 하위 조직에도 적용됩니다.
- 소메뉴는 대메뉴 권한도 있어야 쓸 수 있습니다. 숨긴 메뉴는 아무도 쓸 수 없습니다.
- `admin` 계정은 권한과 관계없이 모든 메뉴를 씁니다.
- 새 API 에는 `@PreAuthorize("@menuAccess.allows(authentication.name, '화면 주소')")` 를 붙입니다. 권한이 없으면 403입니다.

입력 규칙

- 아이디: 영문 소문자로 시작하는 4~20자의 영문 소문자, 숫자, 밑줄
- 비밀번호: 영문과 숫자를 포함한 8~64자 (공백·한글 불가)
- 휴대폰: `010-1234-5678` 또는 `01012345678`. 하이픈을 빼고 저장합니다.
- 이메일: 선택 입력. 소문자로 저장합니다.

에러 응답은 모두 같은 형식입니다. 코드는 `ErrorCode`에서 관리합니다.

```json
{ "code": "DUPLICATE_LOGIN_ID", "message": "이미 사용 중인 아이디입니다.", "timestamp": "2026-01-01T12:00:00+09:00" }
```

## 패키지 구조

도메인별로 나눈 모듈러 모놀리스입니다.

```
com.loanproject
├── member
│   ├── api            컨트롤러, dto
│   ├── application    서비스
│   └── domain         엔티티, 리포지토리
├── customer           고객 (cust_info)
├── loan               계약, 채권 (loan_info)
├── legal              법착 (loan_info_law)
├── repayment          거래원장 (loan_info_trade)
├── menu               메뉴 (menu_info)
├── organization       조직 (org_info)
└── global
    ├── common         BaseTimeEntity
    ├── config         JPA, OpenAPI 설정
    ├── exception      ErrorCode, 공통 에러 응답
    └── security       Security 설정, JWT
```

`customer`, `loan`, `menu`, `organization`, `repayment`, `legal`은 `member`와 같은 구조입니다.

## 설계 원칙

- **도메인끼리는 엔티티를 직접 참조하지 않고 ID로만 연결합니다.** 예를 들어 `Loan`은 `Member`가 아니라 `Long memberId`를 가집니다. `@ManyToOne` 같은 연관관계는 같은 도메인 안에서만 씁니다.
- 다른 도메인의 데이터가 필요하면 그 도메인의 `application` 서비스를 호출합니다. 다른 도메인의 리포지토리는 쓰지 않습니다.
- `global`은 특정 도메인에 의존하지 않습니다.
- 스키마는 Flyway로만 바꿉니다. JPA는 `ddl-auto: validate`로 검증만 하며, 이미 적용된 마이그레이션 파일은 수정하지 않습니다.
- 비밀번호와 토큰은 로그와 에러 응답에 남기지 않습니다. 이런 값을 담는 DTO는 `toString()`에서 가립니다.
- 로그인 실패는 원인과 관계없이 같은 401로 응답합니다.

## TODO

- Refresh Token (재발급, 폐기)
- 주민등록번호 저장 (암호화 방식을 정한 뒤)
