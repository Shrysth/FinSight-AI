#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

if [[ ! -d .run ]]; then
  echo "No .run directory found. Nothing to stop."
  exit 0
fi

for pid_file in .run/*.pid; do
  [[ -e "$pid_file" ]] || continue
  name="$(basename "$pid_file" .pid)"
  pid="$(cat "$pid_file")"

  if kill -0 "$pid" 2>/dev/null; then
    echo "Stopping $name (PID $pid)..."
    kill "$pid"
  else
    echo "$name (PID $pid) is not running."
  fi
  rm -f "$pid_file"
done

echo "All FinSight AI services stopped."