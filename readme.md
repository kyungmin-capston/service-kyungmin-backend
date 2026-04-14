- Java Version 21 사용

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