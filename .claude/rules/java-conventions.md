# Java 코딩 컨벤션

## 의존성 주입
- `@Autowired` 금지 — 생성자 주입만 허용
- Lombok `@RequiredArgsConstructor` + `private final` 필드 사용
- 필드 주입 (`@Autowired SomeBean bean`) 절대 금지

```java
// 올바른 방식
@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
}
```

## Lombok
- 도메인 엔티티: `@Getter` 허용, `@Setter` 최소화 (상태 변경은 명시적 메서드)
- DTO: Java record 사용 (Lombok 불필요)
- 로깅: `@Slf4j`
- 빌더: `@Builder` + `@NoArgsConstructor(access = AccessLevel.PROTECTED)`

## DTO
- Request/Response/Event는 Java record 사용
- 불변 데이터에만 record 적용

```java
public record OrderRequest(String customerId, String productId, Integer quantity) {}
```

## 네이밍
- 클래스: PascalCase (`OrderService`)
- 필드/메서드: camelCase (`findByProductId`)
- 상수: UPPER_SNAKE_CASE (`ORDERS_TOPIC`)
- 패키지: 소문자 (`com.hyesoh.orders_kafka`)

## 트랜잭션
- 서비스 메서드에 `@Transactional` 선언
- 읽기 전용 메서드: `@Transactional(readOnly = true)`

## Jackson (Spring Boot 4.x 필수)
- `tools.jackson.databind.ObjectMapper` 사용 (Jackson 3.x)
- `tools.jackson.core.JacksonException` 사용
- `com.fasterxml.jackson.*` 절대 금지 — Spring Boot 4.x와 충돌

## Kafka
- `@EnableKafka`는 메인 애플리케이션 클래스에 선언
- `@KafkaListener` 메서드 파라미터는 `String payload` + ObjectMapper 역직렬화
- 토픽명은 `KafkaConfig` 상수 사용

## 기타
- `Optional` 사용: Repository 반환값 처리 시
- 주석: WHY가 비명백할 때만 (무엇을 하는지 설명하는 주석 금지)
- 빈 컬렉션: `List.of()` 반환
