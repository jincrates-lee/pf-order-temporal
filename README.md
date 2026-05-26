# PF Order Temporal

Java 21 기반 Spring Boot 주문/결제 Temporal 데모 스캐폴드입니다.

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

테스트 실행:

```bash
./gradlew test
```
