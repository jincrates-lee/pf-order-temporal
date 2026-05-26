# Demo Verification

This checklist validates the local order/payment Temporal demo.

## Start Runtime

```bash
POSTGRESQL_PORT=15432 TEMPORAL_GRPC_PORT=17233 TEMPORAL_UI_PORT=18088 docker compose up -d
TEMPORAL_TARGET=127.0.0.1:17233 ./gradlew bootRun
```

Temporal UI: http://localhost:18088

## Success Scenario

```bash
curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-success","items":[{"sku":"demo-success","quantity":1,"unitPrice":19000}],"paymentScenario":"SUCCESS"}'
```

Expected API response fields:

- `status`: `PROCESSING` immediately after creation
- `paymentStatus`: `PENDING` immediately after creation
- `workflowId`: `order-{orderId}`

Expected Temporal result:

- Workflow ID appears in Temporal UI.
- `reserveOrder`, `authorizePayment`, and `confirmOrder` complete.
- `GET /api/orders/{orderId}` eventually returns `COMPLETED` and `APPROVED`.

## Transient Failure Scenario

```bash
curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-transient","items":[{"sku":"demo-transient","quantity":1,"unitPrice":13000}],"paymentScenario":"TRANSIENT_FAILURE"}'
```

Expected Temporal result:

- `authorizePayment` fails twice with a temporary payment error.
- Activity retry succeeds on the third attempt.
- `GET /api/orders/{orderId}` eventually returns `COMPLETED` and `APPROVED`.

## Permanent Failure Scenario

```bash
curl -s -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-permanent","items":[{"sku":"demo-permanent","quantity":1,"unitPrice":99000}],"paymentScenario":"PERMANENT_FAILURE"}'
```

Expected Temporal result:

- `authorizePayment` fails without retrying as a non-retryable payment failure.
- Compensation runs through `releaseReservation` and `cancelOrder`.
- `GET /api/orders/{orderId}` eventually returns `CANCELLED`, `FAILED`, and a non-empty `failureReason`.

## Automated Smoke

With Docker and the application available locally:

```bash
APP_PORT=8080 TEMPORAL_GRPC_PORT=17233 TEMPORAL_UI_PORT=18088 scripts/verify-demo.sh
```
