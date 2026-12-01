#!/usr/bin/env bash
# ======================================================================================
# AI Contribution Weight: [100%] AI Generated / [0%] Human Refactored
# Tool: Claude (claude-opus-5-5), planning session (PA3-13). Purpose: the student's hand-run negative
# re-tests for security_remediation_journal.md section 2 (prints each result; nothing is asserted).
# Human review: run by the student (results recorded in PA3/evidence/)
# ======================================================================================
# Usage (from PA3/secure-codebase):  bash manual-retest.sh
set -u
cd "$(dirname "$0")"
[ -f .env ] || printf "DB_OWNER_PASSWORD=%s\nDB_APP_PASSWORD=%s\nHELPDESK_ENCRYPTION_KEY=%s\n" \
  "$(openssl rand -hex 24)" "$(openssl rand -hex 24)" "$(openssl rand -base64 32)" > .env
echo "Starting stack (db + token issuer + app)..."
docker compose up -d --build --wait --wait-timeout 300 >/dev/null 2>&1 || { echo "stack failed to start"; docker compose logs --tail 40; exit 1; }

B=http://localhost:8080/api/v1/assets; I=http://localhost:9000
tok(){ curl -fsS -X POST "$I/token" -d "sub=$1&roles=$2" | python3 -c 'import sys,json;print(json.load(sys.stdin)["access_token"])'; }
NEG=$(curl -fsS "$I/negative?sub=alice&other_sub=bob")
neg(){ echo "$NEG" | python3 -c "import sys,json;print(json.load(sys.stdin)['$1']['token'])"; }
code(){ curl -s -o /dev/null -w '%{http_code}' "$@"; }
ALICE=$(tok alice faculty_instructor); BOB=$(tok bob faculty_instructor)
LAPTOP=$(curl -fsS -H "Authorization: Bearer $ALICE" "$B?category=LAPTOP" | python3 -c 'import sys,json;print(json.load(sys.stdin)[0]["id"])')
T=$(curl -fsS -X POST -H "Authorization: Bearer $ALICE" -H 'Content-Type: application/json' "$B/tickets" \
  -d "{\"courseId\":\"CS763-F26\",\"items\":[{\"assetId\":\"$LAPTOP\",\"quantity\":1}]}" | python3 -c 'import sys,json;print(json.load(sys.stdin)["id"])')

echo
echo "=== Manual negative re-tests ($(date -u +%Y-%m-%dT%H:%MZ)) ==="
echo "1 no token                       (expect 401): $(code $B)"
echo "2 forged alg=none token          (expect 401): $(code -H "Authorization: Bearer $(neg alg_none)" $B)"
echo "3 HS256 key-confusion token      (expect 401): $(code -H "Authorization: Bearer $(neg hs256_key_confusion)" $B)"
echo "4 expired token                  (expect 401): $(code -H "Authorization: Bearer $(neg expired)" $B)"
echo "5 bob reads alice's ticket       (expect 404): $(code -H "Authorization: Bearer $BOB" $B/tickets/$T)"
echo "6 alice approves her own ticket  (expect 403): $(code -X PUT -H "Authorization: Bearer $ALICE" -H 'Content-Type: application/json' $B/tickets/$T -d '{"status":"APPROVED"}')"
echo "7 PA2 attack: quantity -5        (expect 400): $(code -X POST -H "Authorization: Bearer $ALICE" -H 'Content-Type: application/json' $B/tickets -d "{\"items\":[{\"assetId\":\"$LAPTOP\",\"quantity\":-5}]}")"
echo "8 license keys as stored in the database (expect values starting v1: = ciphertext):"
docker compose exec -T db psql -U helpdesk_owner -d helpdesk -tAc "select left(license_key,30) from asset where license_key is not null limit 2" | sed 's/^/    /'
echo "9 secrets tracked by git (expect none): $(git ls-files .. | grep -E '\.env$|\.pem$|keys/' || echo none)"
echo
docker compose down -v >/dev/null 2>&1
echo "Done (stack stopped)."
