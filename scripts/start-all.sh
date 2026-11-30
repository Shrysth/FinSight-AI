#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

mkdir -p .run

if [[ -f .env ]]; then
  set -a
  source .env
  set +a
fi

# Build each microservice (works with or without a root aggregator pom.xml)
SERVICES=("eureka_server" "api_gateway" "user_auth_service" "finance_ai_service")
for dir in "${SERVICES[@]}"; do
  # Fallback to hyphenated folder name if underscore folder doesn't exist
  if [[ ! -d "$dir" ]]; then
    dir="${dir//_/-}"
  fi
  echo "Building $dir..."
  (cd "$dir" && chmod +x mvnw && ./mvnw clean package -DskipTests -q)
done

start_service() {
  local name="$1"
  local dir="$2"
  local heap="$3"

  if [[ ! -d "$dir" ]]; then
    dir="${dir//_/-}"
  fi

  local jar
  jar="$(find "$dir/target" -maxdepth 1 -name "*.jar" ! -name "*-sources.jar" ! -name "*.original" | head -n 1)"

  if [[ -z "$jar" ]]; then
    echo "ERROR: No executable JAR found in $dir/target"
    exit 1
  fi

  echo "Starting $name ($jar) with -Xmx$heap..."
  java -Xms64m -Xmx"$heap" -XX:+UseSerialGC -jar "$jar" > ".run/$name.log" 2>&1 &
  echo "$!" > ".run/$name.pid"
}

start_service "eureka-server" "eureka_server" "256m"

echo "Waiting for Eureka Server (port 8761) to accept connections..."
for i in {1..30}; do
  if curl -sf http://localhost:8761/ > /dev/null; then
    echo "Eureka Server is UP!"
    break
  fi
  sleep 1
done

start_service "user-auth-service" "user_auth_service" "384m"
start_service "finance-ai-service" "finance_ai_service" "512m"
start_service "api-gateway" "api_gateway" "256m"

echo "All 4 FinSight AI services started! Tail logs with: tail -f .run/*.log"