최근 변경된 코드를 리뷰해주세요. 다음 항목을 순서대로 확인하세요:

1. **정확성**: 로직 오류, 엣지 케이스, 잠재적 버그
2. **컨벤션**: `.claude/rules/java-conventions.md` 위반 여부
   - `@Autowired` 사용 여부
   - `com.fasterxml.jackson.*` import 여부 (Spring Boot 4.x에서 금지)
   - record 대신 class로 DTO 작성 여부
3. **Spring 패턴**: `@Transactional` 누락, 트랜잭션 경계 오류
4. **보안**: 입력 검증, SQL 인젝션 가능성
5. **성능**: N+1 쿼리, 불필요한 DB 호출

발견된 항목을 심각도(critical / major / minor)와 파일명:줄번호로 보고하세요.
