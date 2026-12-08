# CLAUDE.md

## Build & Run

```bash
docker-compose up -d                    # MySQL + Kafka + Kafka UI (8089)
gradlew.bat build                       # Windows
./gradlew build                         # Linux/Mac
./gradlew bootRun                       # 앱 실행
./gradlew test                          # 전체 테스트
./gradlew test --tests "com.hyesoh.orders_kafka.SomeTest"
```

## 패키지 구조

```
com.hyesoh.orders_kafka
├── controller/     REST API (/api/orders, /api/inventory, /api/notifications)
├── service/        비즈니스 로직 (@Transactional)
├── kafka/          EventPublisher, OrderConsumer, OrderCancelConsumer
├── domain/         JPA 엔티티 (Order, Inventory, Notification, OrderStatus)
├── dto/            Java records (Request/Response/Event)
├── repository/     JPA Repository
└── config/         KafkaConfig (topics: orders, order-cancellations)
```

## 코딩 컨벤션 → `.claude/rules/java-conventions.md`
