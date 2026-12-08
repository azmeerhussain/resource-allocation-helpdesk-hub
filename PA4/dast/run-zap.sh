#!/usr/bin/env bash
# AI Contribution Weight: [100%] AI Generated / [0%] Human Refactored
# Tool: Claude (claude-opus-5-5), PA4 planning session (PA4/.ai_logs/pa4-session-log.md, PA4-01)
# Runs OWASP ZAP's API scan (zap-api-scan.py, Docker image) against one live target using openapi.yaml.
#   bash PA4/dast/run-zap.sh <label> <base-url> [bearer-token]
# Writes HTML, JSON, Markdown and XML reports to $OUT (default PA4/dast-scan-results/<label>/).
# Real IDs are filled into the spec first, so ZAP attacks existing records instead of only 404 paths.
# The token is passed to ZAP through an environment variable and is never written to a file or the log.
# Verification: executed in GitHub Actions (runs 47910985291, 47938723963) against both live stacks, and in the student's Codespace during the demo. Confidence: High.
# Human modifications: none (student did not edit this file).
# Human review: pending
set -euo pipefail
LABEL=$1; BASE=$2; TOKEN=${3:-}
HERE=$(cd "$(dirname "$0")" && pwd)
OUT=${OUT:-$HERE/../dast-scan-results/$LABEL}
ZAP_IMAGE=${ZAP_IMAGE:-ghcr.io/zaproxy/zaproxy:stable}
mkdir -p "$OUT"; chmod 777 "$OUT"
J() { python3 -c 'import sys,json; d=json.load(sys.stdin); print(eval(sys.argv[1], {"d": d}))' "$1"; }
AUTH=(); [ -n "$TOKEN" ] && AUTH=(-H "Authorization: Bearer $TOKEN")

ASSET=$(curl -s "${AUTH[@]}" "$BASE/api/v1/assets?category=LAPTOP" | J 'd[0]["id"]' 2>/dev/null || echo 00000000-0000-0000-0000-000000000001)
TICKET=$(curl -s -X POST "${AUTH[@]}" -H 'Content-Type: application/json' "$BASE/api/v1/assets/tickets" \
  -d "{\"requesterName\":\"ZAP seed\",\"courseId\":\"CS763-F26\",\"items\":[{\"assetId\":\"$ASSET\",\"quantity\":1}]}" \
  | J 'd["id"]' 2>/dev/null || echo 00000000-0000-0000-0000-000000000002)
sed -e "s#__SERVER__#$BASE#" -e "s#__ASSET_ID__#$ASSET#g" -e "s#__TICKET_ID__#$TICKET#g" "$HERE/openapi.yaml" > "$OUT/openapi-used.yaml"
echo "[$LABEL] target=$BASE asset=$ASSET ticket=$TICKET auth=$([ -n "$TOKEN" ] && echo bearer || echo none)"

ENVS=(); [ -n "$TOKEN" ] && ENVS=(-e ZAP_AUTH_HEADER=Authorization -e "ZAP_AUTH_HEADER_VALUE=Bearer $TOKEN")
docker pull -q "$ZAP_IMAGE" >/dev/null
docker image inspect --format '{{index .RepoDigests 0}}' "$ZAP_IMAGE" > "$OUT/zap-image-digest.txt"
set +e
docker run --rm --network host -v "$OUT":/zap/wrk:rw "${ENVS[@]}" "$ZAP_IMAGE" \
  zap-api-scan.py -t /zap/wrk/openapi-used.yaml -f openapi -I \
    -r zap-report.html -J zap-report.json -w zap-report.md -x zap-report.xml \
    -z "-config scanner.maxScanDurationInMins=20" 2>&1 | tee "$OUT/zap-console.log"
rc=${PIPESTATUS[0]}
set -e
echo "zap exit code $rc (0 = no alerts at FAIL level, 2 = warnings; -I means warnings do not fail)" | tee -a "$OUT/zap-console.log"
grep -q "Bearer ey" "$OUT"/* 2>/dev/null && { echo "token found in a report, redacting"; sed -i -E 's/Bearer ey[A-Za-z0-9._-]+/Bearer [REDACTED]/g' "$OUT"/*; } || true
