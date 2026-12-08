# Orders Kafka

Spring Boot + Kafka 기반 주문 처리 시스템. 주문 생성·취소를 Kafka 이벤트로 처리하고 재고를 비동기로 관리합니다.

## 기술 스택

| 분류 | 기술 |
|------|------|
| 언어 / 프레임워크 | Java 17, Spring Boot 4.2.0 |
| 메시지 큐 | Apache Kafka (KRaft 모드) |
| DB | MySQL 8 + Spring Data JPA (Hibernate 7) |
| 직렬화 | Jackson 3.x (`tools.jackson`) |
| 인프라 | Docker Compose |

## 아키텍처

```
클라이언트 (index.html)
       │
       ▼
  REST API (Controller)
       │
       ▼
  OrderService ──────────────────┐
       │  주문 저장 (PENDING)       │
       │  이벤트 발행                │
       ▼                           ▼
  Kafka Topic: orders     Kafka Topic: order-cancellations
       │                           │
       ▼                           ▼
  OrderConsumer            OrderCancelConsumer
  - 재고 확인·차감           - 재고 복구 (취소 대상일 때)
  - 상태: COMPLETED / FAILED  - 상태: CANCELLED
  - 알림 저장                 - 알림 저장
```

### 주문 흐름

1. `POST /api/orders` → DB 저장(PENDING) → `orders` 토픽 발행
2. `OrderConsumer` 수신 → 재고 충분 시 차감 + COMPLETED, 부족 시 FAILED
3. `POST /api/orders/{id}/cancel` → CANCELLING으로 변경 → `order-cancellations` 토픽 발행
4. `OrderCancelConsumer` 수신 → 재고 복구(COMPLETED 취소 시) + CANCELLED

## 실행 방법

### 1. 인프라 시작

```bash
docker-compose up -d
```

| 서비스 | 접속 |
|--------|------|
| MySQL | localhost:3306 (DB: orders_db, root/password) |
| Kafka | localhost:9092 |
| Kafka UI | http://localhost:8089 |

### 2. 앱 실행

```bash
# Windows
gradlew.bat bootRun

# Linux / Mac
./gradlew bootRun
```

앱 기동 후 http://localhost:8080 에서 UI 접근 가능.

### 3. 빌드 / 테스트

```bash
gradlew.bat build          # Windows
./gradlew build            # Linux/Mac
./gradlew test             # 전체 테스트
./gradlew test --tests "com.hyesoh.orders_kafka.SomeTest"
```

## REST API

### 주문

| 메서드 | 경로 | 설명 |
|--------|------|------|
| `POST` | `/api/orders` | 주문 생성 |
| `GET` | `/api/orders` | 전체 주문 조회 |
| `GET` | `/api/orders/{id}` | 주문 단건 조회 |
| `POST` | `/api/orders/{id}/cancel` | 주문 취소 |

**주문 생성 요청**
```json
{
  "customerId": "user01",
  "productId": "product-A",
  "quantity": 2,
  "phoneNumber": "010-1234-5678"
}
```
> 가격은 재고에 등록된 `unitPrice`로 자동 계산됩니다.

### 재고

| 메서드 | 경로 | 설명 |
|--------|------|------|
| `POST` | `/api/inventory` | 재고 등록 |
| `GET` | `/api/inventory` | 전체 재고 조회 |

**재고 등록 요청**
```json
{
  "productId": "product-A",
  "stock": 100,
  "unitPrice": 15000
}
```

### 알림

| 메서드 | 경로 | 설명 |
|--------|------|------|
| `GET` | `/api/notifications` | 전체 알림 조회 |

## 패키지 구조

```
com.hyesoh.orders_kafka
├── controller/     REST API 엔드포인트
├── service/        비즈니스 로직 (@Transactional)
├── kafka/          EventPublisher, OrderConsumer, OrderCancelConsumer
├── domain/         JPA 엔티티 (Order, Inventory, Notification, OrderStatus)
├── dto/            Java records (Request / Response / Event)
├── repository/     Spring Data JPA Repository
└── config/         KafkaConfig (토픽 상수 및 Bean 설정)
```

## 주문 상태

```
PENDING → COMPLETED → CANCELLING → CANCELLED
       └→ FAILED
```

| 상태 | 설명 |
|------|------|
| PENDING | 주문 접수, Kafka 이벤트 발행 대기 |
| COMPLETED | 재고 차감 완료 |
| FAILED | 재고 부족 또는 상품 없음 |
| CANCELLING | 취소 이벤트 발행 중 |
| CANCELLED | 취소 완료, 재고 복구(해당 시) |

## Kafka 토픽

| 토픽 | 프로듀서 | 컨슈머 |
|------|----------|--------|
| `orders` | OrderService | OrderConsumer |
| `order-cancellations` | OrderService | OrderCancelConsumer |

컨슈머 그룹: `orders-group`

## 주의사항

- **Jackson 3.x**: Spring Boot 4.x는 `tools.jackson.*` 사용. `com.fasterxml.jackson.*` import 금지.
- **Hibernate 7.x**: `@Enumerated(EnumType.STRING)`은 `columnDefinition = "VARCHAR(N)"` 명시 필요 — 미지정 시 MySQL ENUM 타입으로 DDL 생성되어 enum 값 추가 시 오류 발생.
- **`ddl-auto=update`**: 기존 ENUM 컬럼의 값 목록은 자동 갱신되지 않으므로, 스키마 변경 시 `ALTER TABLE` 직접 실행 필요.
