#!/bin/sh
set -eu

APP_PORT=${APP_PORT:-8080}
APP_URL=${APP_URL:-http://localhost:$APP_PORT}
TEMPORAL_GRPC_PORT=${TEMPORAL_GRPC_PORT:-7233}
TEMPORAL_UI_PORT=${TEMPORAL_UI_PORT:-8088}

need_command() {
  if ! command -v "$1" >/dev/null 2>&1; then
    echo "Missing required command: $1"
    exit 1
  fi
}

wait_http() {
  url="$1"
  label="$2"
  attempt=1
  while ! curl -fsS "$url" >/dev/null; do
    if [ "$attempt" -ge 30 ]; then
      echo "$label did not become ready"
      exit 1
    fi
    attempt=$((attempt + 1))
    sleep 2
  done
}

post_order() {
  scenario="$1"
  price="$2"
  curl -fsS -X POST "$APP_URL/api/orders" \
    -H 'Content-Type: application/json' \
    -d "{\"customerId\":\"demo-$scenario\",\"items\":[{\"sku\":\"sku-$scenario\",\"quantity\":1,\"unitPrice\":$price}],\"paymentScenario\":\"$scenario\"}"
}

need_command curl
need_command docker

POSTGRESQL_PORT=${POSTGRESQL_PORT:-15432} \
TEMPORAL_GRPC_PORT="$TEMPORAL_GRPC_PORT" \
TEMPORAL_UI_PORT="$TEMPORAL_UI_PORT" \
docker compose up -d

wait_http "$APP_URL/actuator/health" "Spring Boot app"
wait_http "http://localhost:$TEMPORAL_UI_PORT" "Temporal UI"

success_response=$(post_order SUCCESS 19000)
transient_response=$(post_order TRANSIENT_FAILURE 13000)
permanent_response=$(post_order PERMANENT_FAILURE 99000)

printf '%s\n' "$success_response" | grep '"paymentScenario":"SUCCESS"' >/dev/null
printf '%s\n' "$transient_response" | grep '"paymentScenario":"TRANSIENT_FAILURE"' >/dev/null
printf '%s\n' "$permanent_response" | grep '"paymentScenario":"PERMANENT_FAILURE"' >/dev/null

echo "Demo smoke requests accepted by $APP_URL"
