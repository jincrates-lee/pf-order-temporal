# Temporal Order Processing

Spring Boot service that creates orders through a REST API and orchestrates validation, payment approval, and order confirmation with a Temporal workflow.

## Run

Start Temporal locally, then run:

```bash
gradle run
```

Create an order:

```bash
curl -X POST http://localhost:8080/orders \
  -H 'Content-Type: application/json' \
  -d '{"amount":19000,"currency":"KRW"}'
```

## Temporal Contract

- Workflow interface: `OrderWorkflow`
- Workflow implementation: `OrderWorkflowImpl`
- Activities: `validateOrder`, `authorizePayment`, `confirmOrder`
- Task queue: `ORDER_TASK_QUEUE`
- Workflow ID: `order-{orderId}`
- Temporal target: `localhost:7233`
- Namespace: `default`

## State Transitions

Orders are created as `PENDING`. The workflow moves them through:

```text
PENDING -> VALIDATED -> PAYMENT_APPROVED -> COMPLETED
```

Validation or payment failures leave the workflow retrying according to the activity retry policy. `IllegalArgumentException` is non-retryable, while transient activity failures retry up to three attempts.

## Activity Policy

Each activity uses:

- `startToCloseTimeout`: 10 seconds
- `scheduleToCloseTimeout`: 30 seconds
- initial retry interval: 1 second
- maximum retry interval: 10 seconds
- maximum attempts: 3
