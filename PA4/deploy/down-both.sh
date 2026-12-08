#!/usr/bin/env bash
# AI Contribution Weight: [100%] AI Generated / [0%] Human Refactored
# Tool: Claude (claude-opus-5-5), PA4 planning session. Stops both PA4 targets and deletes their volumes.
# Verification: executed in GitHub Actions (runs 47910985291, 47938723963) against both live stacks, and in the student's Codespace during the demo. Confidence: High.
# Human modifications: none (student did not edit this file).
# Human review: pending
set -u
ROOT=$(cd "$(dirname "$0")/../.." && pwd); D="$ROOT/PA4/deploy"; SEC="$ROOT/PA3/secure-codebase"
docker compose -p pa4-naive -f "$ROOT/PA2/functional-codebase/docker-compose.yml" -f "$D/naive.override.yml" down -v
docker compose -p pa4-secure --env-file "$SEC/.env" -f "$SEC/docker-compose.yml" -f "$D/secure.override.yml" down -v
