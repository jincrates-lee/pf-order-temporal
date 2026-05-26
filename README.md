# PF Order Temporal

Java 21 기반 Spring Boot 주문/결제 Temporal 데모입니다. 주문 생성 REST API가 Temporal Workflow를 시작하고, Activity retry와 결제 실패 보상 흐름을 로컬에서 확인할 수 있습니다.

## Prerequisites

- Java 21
- Docker Compose v2

## Local Temporal Runtime

Temporal Server, Temporal UI, PostgreSQL을 로컬에서 실행합니다.

```bash
docker compose up -d
```

- Temporal gRPC: `localhost:7233`
- Temporal UI: http://localhost:8088
- PostgreSQL: `localhost:5432`

이미 사용 중인 포트가 있다면 호스트 포트만 바꿔서 실행할 수 있습니다.

```bash
POSTGRESQL_PORT=15432 TEMPORAL_GRPC_PORT=17233 TEMPORAL_UI_PORT=18088 docker compose up -d
```

`TEMPORAL_GRPC_PORT`를 바꾼 경우 애플리케이션 실행 시 `TEMPORAL_TARGET=127.0.0.1:17233`처럼 같은 포트를 지정합니다.

중지:

```bash
docker compose down
```

볼륨까지 삭제:

```bash
docker compose down -v
```

## Run the Application

```bash
./gradlew bootRun
```

Gradle이 로컬에만 있다면 wrapper 생성 전에는 다음 명령도 사용할 수 있습니다.

```bash
gradle bootRun
```

기본 설정은 `src/main/resources/application.yml`에 있습니다.

```yaml
app:
  temporal:
    target: 127.0.0.1:7233
    namespace: default
    task-queue: order-task-queue
    worker:
      enabled: true
```

환경 변수로 덮어쓸 수 있습니다.

```bash
TEMPORAL_TARGET=127.0.0.1:7233 \
TEMPORAL_NAMESPACE=default \
TEMPORAL_TASK_QUEUE=order-task-queue \
./gradlew bootRun
```

## Smoke Checks

```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/actuator/health
```

## Order API

Create an order and start a Temporal Workflow:

```bash
curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{
    "customerId": "customer-1",
    "items": [
      { "sku": "demo-item", "quantity": 1, "unitPrice": 19000 }
    ],
    "paymentScenario": "SUCCESS"
  }'
```

Response fields include:

- `orderId`: generated order ID
- `workflowId`: deterministic Temporal Workflow ID, `order-{orderId}`
- `status`: `PROCESSING`, `COMPLETED`, or `CANCELLED`
- `paymentStatus`: `PENDING`, `APPROVED`, or `FAILED`
- `paymentScenario`: selected demo payment scenario
- `failureReason`: populated for failed/cancelled orders

Read current order, payment, and workflow status:

```bash
curl http://localhost:8080/api/orders/{orderId}
```

## Demo Scenarios

Successful payment:

```bash
curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-success","items":[{"sku":"success","quantity":1,"unitPrice":19000}],"paymentScenario":"SUCCESS"}'
```

Transient payment failure:

```bash
curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-transient","items":[{"sku":"transient","quantity":1,"unitPrice":13000}],"paymentScenario":"TRANSIENT_FAILURE"}'
```

`authorizePayment` fails twice and succeeds on the third Activity attempt.

Permanent payment failure:

```bash
curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-permanent","items":[{"sku":"permanent","quantity":1,"unitPrice":99000}],"paymentScenario":"PERMANENT_FAILURE"}'
```

`authorizePayment` fails as non-retryable, then compensation runs through reservation release and order cancellation. The order remains `CANCELLED` with `paymentStatus` `FAILED`.

In Temporal UI, search by the returned `workflowId` and inspect Activity attempts and compensation steps.

## Verification

테스트 실행:

```bash
./gradlew test
```

Build executable jar:

```bash
./gradlew bootJar
```

Validate Docker Compose:

```bash
docker compose config
```

Detailed verification checklist:

```bash
cat docs/demo-verification.md
```
