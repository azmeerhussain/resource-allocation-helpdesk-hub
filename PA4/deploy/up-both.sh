#!/usr/bin/env bash
# AI Contribution Weight: [100%] AI Generated / [0%] Human Refactored
# Tool: Claude (claude-opus-5-5), PA4 planning session (PA4/.ai_logs/pa4-session-log.md, PA4-01).
# Starts both PA4 targets side by side from the repository's own code:
#   naive  (PA2/functional-codebase)  -> http://localhost:8081   (+ PostgreSQL on 5432, as shipped in PA2)
#   secure (PA3/secure-codebase)      -> http://localhost:8082   (+ token issuer on 9000)
# The secure stack needs a git-ignored .env; a throwaway one with random secrets is created if missing.
# Verification: executed in GitHub Actions (runs 47910985291, 47938723963) against both live stacks, and in the student's Codespace during the demo. Confidence: High.
# Human modifications: none (student did not edit this file).
# Human review: pending
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/../.." && pwd)
D="$ROOT/PA4/deploy"

SEC="$ROOT/PA3/secure-codebase"
if [ ! -f "$SEC/.env" ]; then
  ( umask 077
    { echo "DB_OWNER_PASSWORD=$(openssl rand -hex 24)"
      echo "DB_APP_PASSWORD=$(openssl rand -hex 24)"
      echo "HELPDESK_ENCRYPTION_KEY=$(openssl rand -base64 32)"; } > "$SEC/.env" )
  echo "created $SEC/.env with random values (git-ignored)"
fi

echo "== starting naive (PA2) on :8081"
docker compose -p pa4-naive -f "$ROOT/PA2/functional-codebase/docker-compose.yml" -f "$D/naive.override.yml" \
  up -d --build --wait --wait-timeout 300
echo "== starting secure (PA3) on :8082"
docker compose -p pa4-secure --env-file "$SEC/.env" -f "$SEC/docker-compose.yml" -f "$D/secure.override.yml" \
  up -d --build --wait --wait-timeout 300

# the naive app has no container healthcheck, so wait on its actuator
for i in $(seq 1 60); do
  curl -fsS http://localhost:8081/actuator/health 2>/dev/null | grep -q UP && break; sleep 3
done
echo; docker ps --format 'table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}'
echo; echo "naive : $(curl -s http://localhost:8081/actuator/health)"
echo "secure: $(curl -s http://localhost:8082/actuator/health)"
