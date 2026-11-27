- Java Version 21 사용

# 운영 환경 (서버 · 배포 · DB 접속)

> 비밀번호, 키 같은 비밀값은 이 문서에 적지 않는다. 값은 GitHub Secrets 또는 서버 안의 파일에서 확인한다.

## 구성

연구실 OpenStack VM 4대 위에서 돌아간다. 외부 접속은 CI VM에 설치된 Cloudflare Tunnel이 받아서 내부망으로 넘긴다.

```
사용자 ──https──> Cloudflare ──Tunnel──> CI VM ──내부망──> frontend VM / backend VM ──> DB VM
```

| 주소 | 연결 대상 |
|---|---|
| https://www.kyungmincapston.shop | frontend VM nginx:80 → 프론트 컨테이너 |
| https://api.kyungmincapston.shop | backend VM nginx:80 → 백엔드 컨테이너 |
| ssh.kyungmincapston.shop | CI VM SSH (학교 밖에서 서버 접속용) |

| VM | 내부 IP | 역할 |
|---|---|---|
| kyungmin-ci | 10.10.0.176 (Floating 10.1.24.196) | Cloudflare Tunnel, GitHub Actions self-hosted runner(`kyungmin-ci`) |
| kyungmin-frontend | 10.10.0.112 | 프론트 컨테이너 (blue/green) |
| kyungmin-backend | 10.10.0.165 | 백엔드 컨테이너 (blue/green) |
| kyungmin-db | 10.10.1.210 | PostgreSQL 16 (5432), 이미지 저장소 SeaweedFS (S3 호환, 9000) |

- 모든 VM은 Ubuntu 24.04, 로그인 사용자는 `ubuntu`.
- 10.x 주소는 학내망 주소라 학교 밖에서는 직접 닿지 않는다. 학교 밖에서는 아래 SSH 설정(Cloudflare 경유)을 쓴다.
- 도메인·Tunnel 설정은 Cloudflare 대시보드 → Zero Trust → Networks → Tunnels → `kyungmin-ci`에서 관리한다.

## 서버 접속 준비 (처음 한 번, Windows)

1. 팀에 공유된 키 파일 `pet-care.pem`을 받는다. **절대 커밋하지 않는다.**
2. PowerShell에서 cloudflared 설치, 키 복사, 권한 제한:

   ```powershell
   winget install --id Cloudflare.cloudflared
   New-Item -ItemType Directory -Force "$HOME\.ssh"
   Copy-Item "<받은 경로>\pet-care.pem" "$HOME\.ssh\pet-care.pem"
   icacls "$HOME\.ssh\pet-care.pem" /inheritance:r
   icacls "$HOME\.ssh\pet-care.pem" /grant:r "$($env:USERNAME):(R)"
   ```

3. `$HOME\.ssh\config` 파일에 아래를 넣는다.

   ```
   Host pet-ci
       HostName ssh.kyungmincapston.shop
       User ubuntu
       IdentityFile ~/.ssh/pet-care.pem
       ProxyCommand "C:/Program Files (x86)/cloudflared/cloudflared.exe" access ssh --hostname %h

   Host pet-front
       HostName 10.10.0.112
       User ubuntu
       IdentityFile ~/.ssh/pet-care.pem
       ProxyJump pet-ci

   Host pet-back
       HostName 10.10.0.165
       User ubuntu
       IdentityFile ~/.ssh/pet-care.pem
       ProxyJump pet-ci

   Host pet-db
       HostName 10.10.1.210
       User ubuntu
       IdentityFile ~/.ssh/pet-care.pem
       ProxyJump pet-ci
   ```

4. 접속 테스트: `ssh pet-ci`, `ssh pet-front`, `ssh pet-back`, `ssh pet-db`

- macOS/Linux는 `brew install cloudflared` 후 ProxyCommand를 `cloudflared access ssh --hostname %h`로, 키 권한은 `chmod 600`으로 한다.
- 학내망에서는 Cloudflare 없이 `ssh -i pet-care.pem ubuntu@10.1.24.196`으로도 CI VM에 들어갈 수 있다.

## DB 접속 (DBeaver)

DB는 내부망에만 있으므로 SSH 터널로 내 PC 포트를 DB VM에 연결한 뒤 `localhost`로 접속한다.

1. PowerShell 창 하나에서 터널을 열고 **DB를 쓰는 동안 켜 둔다** (아무것도 안 나오는 게 정상).

   ```powershell
   ssh -N -L 15432:localhost:5432 pet-db
   ```

2. DBeaver → 새 연결 → PostgreSQL

   | 항목 | 값 |
   |---|---|
   | Host | `localhost` |
   | Port | `15432` |
   | Database | `kyungmin` |
   | Username | `kyungmin` |
   | Password | `BACKEND_ENV` secret의 `SPRING_DATASOURCE_PASSWORD` 값 (팀장에게 문의) |

- DBeaver의 SSH 탭은 쓰지 않는다 (Cloudflare 경유 SSH를 지원하지 않음). 1번 터널이 그 역할을 한다.
- `Connection refused` → 터널 창이 꺼졌다. `Address already in use` → 15432 대신 다른 포트를 쓴다.
- DB 접속 허용(pg_hba)은 backend VM(10.10.0.165)과 DB VM 내부(localhost)만 열려 있다. 그래서 터널은 반드시 `pet-db`의 `localhost:5432`로 연다.
- 운영 DB다. 데이터 수정·삭제는 팀과 먼저 공유한다.

## 배포 (GitHub Actions)

**`dev` 브랜치에 push(또는 PR merge)하면 자동 배포된다.** 백엔드·프론트 각각 약 2~3분.

```
build  (GitHub 호스티드 러너) : jar/vite 빌드 → Docker 이미지 → GHCR(ghcr.io)에 push
deploy (CI VM의 self-hosted 러너): 내부망 SSH로 대상 VM 접속 → 이미지 pull → deploy/deploy.sh 로 blue-green 교체
```

- 수동 실행: GitHub → Actions → `BUILD - DEPLOY - dev` → **Run workflow**
- blue-green 방식이라 새 컨테이너가 헬스체크(`/actuator/health`, 최대 2분)를 통과해야 트래픽이 넘어간다. **실패하면 새 컨테이너만 지우고 기존 버전이 그대로 서비스된다.** 실패 원인은 Actions 로그의 `Deploy (blue-green)` 단계에 컨테이너 로그로 찍힌다.
- 워크플로: [.github/workflows/build-dev.yml](.github/workflows/build-dev.yml), 배포 스크립트: [deploy/deploy.sh](deploy/deploy.sh)

### GitHub Secrets

| 이름 | 리포지토리 | 내용 |
|---|---|---|
| `BACKEND_ENV` | backend | 컨테이너 런타임 환경변수 (`KEY=VALUE` 한 줄씩). 배포 때 backend VM의 `/opt/app/backend/.env`로 써진다 |
| `FRONTEND_ENV` | frontend | 빌드 타임 환경변수 (`VITE_API_BASE_URL=https://api.kyungmincapston.shop` 등) |

`BACKEND_ENV`에 들어가는 키:

```
SPRING_DATASOURCE_URL=jdbc:postgresql://10.10.1.210:5432/kyungmin
SPRING_DATASOURCE_USERNAME=kyungmin
SPRING_DATASOURCE_PASSWORD=...
CORS_ALLOWED_ORIGINS=https://www.kyungmincapston.shop
JAVA_TOOL_OPTIONS=-Xms256m -Xmx1g -XX:+UseSerialGC
S3_ENDPOINT=http://10.10.1.210:9000
S3_PATHSTYLEACCESS=true
S3_BUCKET=kyungmin-backend-images
S3_ACCESSKEY=...        # DB VM의 /opt/db/s3.json (kyungmin-backend 항목)
S3_SECRETKEY=...
LLM_API_KEY=...
```

Secret을 바꾼 뒤에는 워크플로를 다시 실행해야 반영된다.

## 자주 쓰는 명령

```powershell
# 백엔드 로그 보기 (지금 활성 색상의 컨테이너)
ssh pet-back "sudo docker ps --filter name=backend"
ssh pet-back "sudo docker logs -f --tail 200 backend-green"   # 또는 backend-blue

# 백엔드 재시작
ssh pet-back "sudo docker restart backend-green"

# 프론트 컨테이너 확인
ssh pet-front "sudo docker ps --filter name=frontend"

# 헬스체크
curl https://api.kyungmincapston.shop/actuator/health

# self-hosted 러너 상태 (GitHub org → Settings → Actions → Runners 에서도 확인 가능)
ssh pet-ci "sudo systemctl status actions.runner.kyungmin-capston.kyungmin-ci --no-pager"

# Cloudflare Tunnel 상태
ssh pet-ci "sudo systemctl status cloudflared --no-pager"
```

## 주의사항

- **이미지 파일**은 DB VM의 SeaweedFS(`kyungmin-backend-images` 버킷)에 저장된다. DB에는 경로(objectKey)만 있고, 프론트는 `/api/images/view?objectKey=...`로 백엔드를 거쳐 받는다.
- **Docker MTU**: OpenStack 네트워크 MTU가 1442라서 CI·frontend·backend VM의 `/etc/docker/daemon.json`에 `{ "mtu": 1442 }`를 넣어 두었다. 새 VM을 만들면 똑같이 해야 컨테이너의 외부 HTTPS 요청(Gemini API 등)이 멈추지 않는다.
- CI VM이 꺼지면 **사이트 전체와 배포가 같이 멈춘다** (Tunnel과 러너가 둘 다 CI VM에 있음).
- 배포 키: CI VM의 `~/.ssh/deploy_ed25519`가 frontend/backend VM에 등록되어 있다. 러너는 이 키로 내부망 SSH를 한다.
- 예전 AWS 인프라(EC2, ECR, S3, Terraform 상태)는 2026-11-27에 모두 삭제했다. `infra/` 폴더의 Terraform 설정은 더 이상 쓰지 않는다.

---

# 코딩 컨벤션

## 코드 구조 및 패키지 구성

- **계층형 구조 사용:** Controller, Service, Repository 계층을 명확히 분리합니다.
- **패키지 명명 규칙:** 도메인 중심으로 패키지를 구성합니다. 예: `com.example.project.domain.user`
- **공통 코드 분리:** 공통으로 사용되는 유틸리티나 설정은 별도 패키지로 분리합니다.

## 명명 규칙

- **클래스명:** PascalCase를 사용합니다. 예: `UserService`, `OrderController`
- **메서드명:** camelCase를 사용하고 동사로 시작합니다. 예: `getUserById()`, `createOrder()`
- **변수명:** camelCase를 사용하고 의미 있는 이름을 사용합니다.
- **상수명:** UPPER_SNAKE_CASE를 사용합니다. 예: `MAX_RETRY_COUNT`
- **Boolean 변수:** `is`, `has`, `can` 등의 접두사를 사용합니다. 예: `isActive`, `hasPermission`

## 의존성 주입

- **생성자 주입 우선:** 필드 주입보다 생성자 주입을 사용합니다. 생성자 주입 시 @Getter, @Setter는 필요 시 사용, @Builder를 주로 사용.
- **Lombok @RequiredArgsConstructor 활용:** final 필드에 대한 생성자를 자동으로 생성합니다.
- **순환 참조 방지:** 의존성 구조를 명확히 설계하여 순환 참조를 피합니다.

## Controller 작성 규칙

- **RESTful API 설계:** HTTP 메서드(GET, POST, PUT, DELETE)를 적절히 사용합니다.
- **@RestController 사용:** REST API의 경우 `@RestController`를 사용합니다.
- **DTO 사용:** Entity를 직접 노출하지 않고 DTO를 사용합니다.
- **명확한 엔드포인트:** URL 경로는 명확하고 일관성 있게 작성합니다. 예: `/api/v1/users`
- **검증 어노테이션 사용:** `@Valid`, `@NotNull` 등으로 입력값을 검증합니다.

## Service 작성 규칙

- **비즈니스 로직 집중:** Service 계층에는 비즈니스 로직만 포함합니다.
- **@Transactional 적절히 사용:** 트랜잭션이 필요한 메서드에만 사용합니다.
- **단일 책임 원칙:** 하나의 Service 클래스는 하나의 도메인 영역을 담당합니다.
- **예외 처리:** 비즈니스 예외는 명확한 커스텀 예외로 처리합니다.

## Repository 작성 규칙

- **JpaRepository 상속:** Spring Data JPA의 JpaRepository를 상속하여 사용합니다.
- **쿼리 메서드 명명 규칙:** Spring Data JPA의 메서드 명명 규칙을 따릅니다. 예: `findByUsername`
- **@Query 사용 금지:** JPQL이나 Native Query 사용 금지
- **QueryDSL 고려:** 동적 쿼리가 필요한 경우 QueryDSL을 사용합니다.

## Entity 작성 규칙

- **명확한 테이블 매핑:** `@Entity`, `@Table`로 명확히 매핑합니다.
- **기본 키 전략:** `@GeneratedValue`로 적절한 생성 전략을 설정합니다.
- **연관관계 명확히:** `@OneToMany`, `@ManyToOne` 등을 명확히 설정합니다.
- **Lazy Loading 기본 사용:** 성능을 위해 지연 로딩을 기본으로 사용합니다.
- **Lombok 활용:** `@Getter`, `@NoArgsConstructor` 등을 적절히 사용합니다.

## MongoDB Entity 작성 규칙

- **@Document 사용:** `@Document(collection = "collectionName")`로 컬렉션에 매핑합니다.
- **기본 키 설정:** `@Id`를 사용하여 ObjectId 타입의 _id 필드를 정의합니다.
- **@Field 어노테이션:** 필드명과 MongoDB 필드명이 다를 경우 `@Field("field_name")`을 사용합니다.
- **임베디드 문서:** 중첩된 객체는 별도 `@Document` 없이 POJO로 정의하거나 `@DBRef`로 참조합니다.
- **인덱싱:** `@Indexed`로 인덱스를 설정하여 조회 성능을 최적화합니다.
- **Lombok 활용:** `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`를 적절히 사용합니다.
- **생성/수정 시간 추적:** `@CreatedDate`, `@LastModifiedDate`를 사용하여 자동으로 시간을 관리합니다.

## MongoDB Repository 작성 규칙

- **MongoRepository 상속:** Spring Data MongoDB의 MongoRepository를 상속하여 사용합니다.
- **쿼리 메서드 명명 규칙:** Spring Data의 메서드 명명 규칙을 따릅니다. 예: `findByName`, `findByAgeGreaterThan`
- **@Query 어노테이션 활용:** 복잡한 쿼리는 JSON 형식의 쿼리를 `@Query`로 작성합니다.
- **Aggregation 사용:** 복잡한 집계 작업은 MongoTemplate이나 Aggregation API를 사용합니다.
- **정렬 및 페이징:** `Pageable`, `Sort`를 활용하여 정렬과 페이징을 처리합니다.
- **삭제 메서드:** `deleteBy...` 형식의 메서드로 조건부 삭제를 구현합니다.
- **존재 여부 확인:** `existsBy...` 메서드로 문서 존재 여부를 효율적으로 확인합니다.

## 예외 처리

- **@ControllerAdvice 사용:** 전역 예외 처리를 위해 사용합니다.
- **커스텀 예외 정의:** 비즈니스 예외는 명확한 커스텀 예외 클래스로 정의합니다.
- **일관된 에러 응답:** 에러 응답 형식을 통일합니다.
- **적절한 HTTP 상태 코드:** 상황에 맞는 HTTP 상태 코드를 반환합니다.

## 로깅

- **SLF4J + Logback 사용:** Spring Boot의 기본 로깅 프레임워크를 사용합니다.
- **로그 레벨 적절히 사용:** ERROR, WARN, INFO, DEBUG, TRACE를 상황에 맞게 사용합니다.
- **Lombok @Slf4j 활용:** 로거 선언을 간소화합니다.
- **민감 정보 로깅 금지:** 비밀번호, 개인정보 등은 로그에 남기지 않습니다.

## 설정 파일 관리

- **application.yml 사용:** properties보다 가독성 좋은 yml을 사용합니다.
- **프로파일 분리:** 개발, 테스트, 운영 환경별로 프로파일을 분리합니다.
- **민감 정보 외부화:** 환경 변수나 외부 설정 서버를 활용합니다.
- **@ConfigurationProperties 사용:** 타입 안전한 설정 바인딩을 사용합니다.

## 테스트 코드 작성

- **단위 테스트 작성:** JUnit 5와 Mockito를 사용하여 단위 테스트를 작성합니다.
- **통합 테스트:** `@SpringBootTest`를 사용하여 통합 테스트를 작성합니다.
- **테스트 격리:** 각 테스트는 독립적으로 실행되어야 합니다.
- **@Transactional 활용:** 테스트 후 데이터를 자동 롤백합니다.
- **의미 있는 테스트명:** 테스트 메서드명은 테스트 내용을 명확히 설명합니다.

## 보안

- **Spring Security 활용:** 인증과 인가를 위해 Spring Security를 사용합니다.
- **비밀번호 암호화:** BCrypt 등을 사용하여 비밀번호를 암호화합니다.
- **CORS 설정:** 필요한 경우 명확하게 CORS를 설정합니다.
- **SQL Injection 방지:** Prepared Statement나 JPA를 사용합니다.
- **인코딩:** 보안상 인코딩이 필요한 Key, password 등은 base64 + sha256으로 인코딩 시켜 제공합니다.

## 성능 최적화

- **N+1 문제 해결:** Fetch Join이나 EntityGraph를 사용합니다.
- **캐싱 활용:** `@Cacheable`을 사용하여 자주 조회되는 데이터를 캐싱합니다.
- **커넥션 풀 설정:** HikariCP 설정을 적절히 조정합니다.
- **페이징 처리:** 대량 데이터 조회 시 Pageable을 사용합니다.

## 코드 품질

- **주석 작성:** 복잡한 로직에는 명확한 주석을 작성합니다.
- **매직 넘버 금지:** 상수로 정의하여 사용합니다.
- **코드 리뷰:** 정기적인 코드 리뷰를 통해 품질을 유지합니다.
- **정적 분석 도구:** SonarQube, Checkstyle 등을 활용합니다.
- **SOLID 원칙 준수:** 객체지향 설계 원칙을 따릅니다.

## Spring Boot 폴더 구조 예시

```
src
├── main
│   ├── java
│   │   └── com
│   │       └── example
│   │           └── project
│   │               ├── ProjectApplication.java
│   │               ├── common
│   │               │   ├── config
│   │               │   │   ├── SecurityConfig.java
│   │               │   │   ├── WebConfig.java
│   │               │   │   └── MongoConfig.java
│   │               │   ├── exception
│   │               │   │   ├── GlobalExceptionHandler.java
│   │               │   │   ├── BusinessException.java
│   │               │   │   └── ErrorResponse.java
│   │               │   └── util
│   │               │       ├── DateUtil.java
│   │               │       └── StringUtil.java
│   │               ├── domain
│   │               │   ├── user
│   │               │   │   ├── controller
│   │               │   │   │   └── UserController.java
│   │               │   │   ├── service
│   │               │   │   │   ├── UserService.java
│   │               │   │   │   └── UserServiceImpl.java
│   │               │   │   ├── repository
│   │               │   │   │   └── UserRepository.java
│   │               │   │   ├── entity
│   │               │   │   │   └── User.java
│   │               │   │   └── dto
│   │               │   │       ├── UserRequest.java
│   │               │   │       └── UserResponse.java
│   │               │   ├── order
│   │               │   │   ├── controller
│   │               │   │   │   └── OrderController.java
│   │               │   │   ├── service
│   │               │   │   │   ├── OrderService.java
│   │               │   │   │   └── OrderServiceImpl.java
│   │               │   │   ├── repository
│   │               │   │   │   └── OrderRepository.java
│   │               │   │   ├── entity
│   │               │   │   │   └── Order.java
│   │               │   │   └── dto
│   │               │   │       ├── OrderRequest.java
│   │               │   │       └── OrderResponse.java
│   │               │   └── product
│   │               │       ├── controller
│   │               │       │   └── ProductController.java
│   │               │       ├── service
│   │               │       │   ├── ProductService.java
│   │               │       │   └── ProductServiceImpl.java
│   │               │       ├── repository
│   │               │       │   └── ProductRepository.java
│   │               │       ├── document
│   │               │       │   └── Product.java
│   │               │       └── dto
│   │               │           ├── ProductRequest.java
│   │               │           └── ProductResponse.java
│   │               └── infrastructure
│   │                   ├── external
│   │                   │   └── PaymentClient.java
│   │                   └── messaging
│   │                       └── KafkaProducer.java
│   └── resources
│       ├── application.yml
│       ├── application-dev.yml
│       ├── application-prod.yml
│       ├── logback-spring.xml
│       └── static
│           └── index.html
└── test
    └── java
        └── com
            └── example
                └── project
                    ├── domain
                    │   ├── user
                    │   │   ├── service
                    │   │   │   └── UserServiceTest.java
                    │   │   └── repository
                    │   │       └── UserRepositoryTest.java
                    │   └── order
                    │       ├── service
                    │       │   └── OrderServiceTest.java
                    │       └── repository
                    │           └── OrderRepositoryTest.java
                    └── common
                        └── util
                            └── DateUtilTest.java
```

### 주요 폴더 설명

- **common:** 공통으로 사용되는 설정, 예외 처리, 유틸리티 클래스를 포함합니다.
- **domain:** 도메인별로 패키지를 구성하며, 각 도메인은 controller, service, repository, entity/document, dto를 포함합니다.
- **infrastructure:** 외부 시스템과의 통신이나 메시징 등 인프라 관련 코드를 포함합니다.
- **entity vs document:** JPA 사용 시 entity 폴더, MongoDB 사용 시 document 폴더를 사용합니다.
- **test:** main 구조와 동일한 패키지 구조로 테스트 코드를 작성합니다.