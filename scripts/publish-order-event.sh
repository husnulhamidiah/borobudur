#!/usr/bin/env zsh
set -euo pipefail

BOOTSTRAP_SERVERS="${BOOTSTRAP_SERVERS:-localhost:6668}"
TOPIC="${TOPIC:-order-events}"
KEY="${KEY:-order-$(date +%s)}"
PAYLOAD="${1:-{\"orderId\":\"$KEY\",\"eventType\":\"ORDER_CREATED\",\"amount\":10000,\"currency\":\"IDR\"}}"

publish_with_local_cli() {
  printf '%s\n' "$KEY:$PAYLOAD" | kafka-console-producer \
    --bootstrap-server "$BOOTSTRAP_SERVERS" \
    --topic "$TOPIC" \
    --property parse.key=true \
    --property key.separator=:
}

publish_with_docker() {
  printf '%s\n' "$KEY:$PAYLOAD" | docker exec -i borodubur-kafka kafka-console-producer \
    --bootstrap-server localhost:9092 \
    --topic "$TOPIC" \
    --property parse.key=true \
    --property key.separator=:
}

if command -v kafka-console-producer >/dev/null 2>&1; then
  publish_with_local_cli
elif docker ps --format '{{.Names}}' | grep -qx 'borodubur-kafka'; then
  publish_with_docker
else
  echo "Kafka CLI not found and Docker container 'borodubur-kafka' is not running." >&2
  echo "Start Kafka with: docker compose up -d" >&2
  exit 1
fi

echo "Published event to topic '$TOPIC' with key '$KEY'."

