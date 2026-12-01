#!/usr/bin/env bash
# ======================================================================================
# Language / Stack   : Java 21 · Spring Boot 3.3 · Spring Security 6 (OAuth2 resource server) · Spring Data JPA · PostgreSQL 16 · Maven · Docker
# Tool               : Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session
# Prompt Summary     : "You're a security engineer hardening an existing codebase. Fix the security flaws without
#                      adding any new features, and keep the API routes and behaviour the same." (student prompt PA3-01,
#                      verbatim in PA3/.ai_logs/pa3-session-log.md)
# AI Contribution    : 100% AI generated / 0% human refactored (PA3 hardening of the PA2 file: end-to-end security smoke test with real issuer tokens, prints status codes only)
# Human Modifications: None
# Verification       : mvn -B verify (PA2 API integration tests + PA3 security tests) and smoke-test.sh against docker compose
#                      Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41)
# Confidence         : Medium
# ======================================================================================
# End-to-end security smoke test against the running docker compose stack (app + PostgreSQL + token-issuer).
# Tokens come from the real mock issuer service. Only status codes are printed: never tokens or keys.
#   cp .env.example .env  (fill in real values)
#   docker compose up --build -d && ./smoke-test.sh
set -euo pipefail
BASE=${BASE_URL:-http://localhost:8080}
ISSUER=${ISSUER_URL:-http://localhost:9000}
FAILS=0

json() { python3 -c 'import sys,json; d=json.load(sys.stdin); print(eval(sys.argv[1], {"d": d}))' "$1"; }
token() { curl -fsS -X POST "$ISSUER/token" -d "sub=$1&roles=$2" | json 'd["access_token"]'; }
code() { curl -s -o /dev/null -w '%{http_code}' "$@"; }
check() { # name expected actual
  if [ "$2" = "$3" ]; then echo "PASS  $1 ($3)"; else echo "FAIL  $1 expected $2 got $3"; FAILS=$((FAILS+1)); fi
}

for i in $(seq 1 40); do
  if curl -fsS "$BASE/actuator/health" 2>/dev/null | grep -q '"status":"UP"'; then break; fi
  echo "waiting for app ($i)..."; sleep 5
done

echo "--- C2: public / missing token"
check "GET /actuator/health without token" 200 "$(code "$BASE/actuator/health")"
check "GET /api/v1/assets without token" 401 "$(code "$BASE/api/v1/assets")"
check "GET /actuator/info without token" 401 "$(code "$BASE/actuator/info")"

echo "--- C1 / O3: mock issuer negative-token set (GET /negative)"
curl -fsS "$ISSUER/negative?sub=alice&other_sub=bob" \
  | python3 -c 'import sys,json; [print(k, v["expect"], v["token"]) for k, v in json.load(sys.stdin).items()]' \
  > "${TMPDIR:-/tmp}/neg.$$"
while read -r name expect tok; do
  want=401; [ "$expect" = "accept" ] && want=200
  check "token case $name ($expect)" "$want" "$(code -H "Authorization: Bearer $tok" "$BASE/api/v1/assets")"
done < "${TMPDIR:-/tmp}/neg.$$"
rm -f "${TMPDIR:-/tmp}/neg.$$"

ALICE=$(token alice faculty_instructor)
BOB=$(token bob faculty_instructor)
ADMIN=$(token it-director admin)
H() { echo "Authorization: Bearer $1"; }

echo "--- C4 / C5 / O4: roles and row-level checks"
LAPTOP=$(curl -fsS -H "$(H "$ALICE")" "$BASE/api/v1/assets?category=LAPTOP" | json 'd[0]["id"]')
TICKET=$(curl -fsS -X POST -H "$(H "$ALICE")" -H 'Content-Type: application/json' "$BASE/api/v1/assets/tickets" \
  -d "{\"requesterName\":\"Smoke Test\",\"courseId\":\"CS763-F26\",\"items\":[{\"assetId\":\"$LAPTOP\",\"quantity\":1}]}" \
  | json 'd["id"]')
check "bob reads alice's ticket" 404 "$(code -H "$(H "$BOB")" "$BASE/api/v1/assets/tickets/$TICKET")"
check "alice reads her ticket" 200 "$(code -H "$(H "$ALICE")" "$BASE/api/v1/assets/tickets/$TICKET")"
check "alice approves her own ticket" 403 "$(code -X PUT -H "$(H "$ALICE")" -H 'Content-Type: application/json' \
  "$BASE/api/v1/assets/tickets/$TICKET" -d '{"status":"APPROVED"}')"
check "alice creates an asset" 403 "$(code -X POST -H "$(H "$ALICE")" -H 'Content-Type: application/json' \
  "$BASE/api/v1/assets" -d '{"name":"x","category":"LAPTOP"}')"
check "C8 negative quantity" 400 "$(code -X POST -H "$(H "$ALICE")" -H 'Content-Type: application/json' \
  "$BASE/api/v1/assets/tickets" -d "{\"items\":[{\"assetId\":\"$LAPTOP\",\"quantity\":-5}]}")"
check "C8 unknown field" 400 "$(code -X POST -H "$(H "$ALICE")" -H 'Content-Type: application/json' \
  "$BASE/api/v1/assets/tickets" -d "{\"requesterSub\":\"bob\",\"items\":[{\"assetId\":\"$LAPTOP\"}]}")"
check "admin approves" 200 "$(code -X PUT -H "$(H "$ADMIN")" -H 'Content-Type: application/json' \
  "$BASE/api/v1/assets/tickets/$TICKET" -d '{"status":"APPROVED","reviewedBy":"spoofed"}')"
check "admin allocates" 201 "$(code -X POST -H "$(H "$ADMIN")" "$BASE/api/v1/assets/tickets/$TICKET/allocate")"
check "alice sees allocations" 200 "$(code -H "$(H "$ALICE")" "$BASE/api/v1/assets/allocations?courseId=CS763-F26")"
BOBCOUNT=$(curl -fsS -H "$(H "$BOB")" "$BASE/api/v1/assets/allocations?courseId=CS763-F26" | json 'd["activeAllocations"]')
check "bob sees no CS763-F26 allocations" 0 "$BOBCOUNT"
REVIEWER=$(curl -fsS -H "$(H "$ALICE")" "$BASE/api/v1/assets/tickets/$TICKET" | json 'd["ticket"]["reviewedBy"]')
check "reviewer comes from the token (M6)" it-director "$REVIEWER"
check "admin processes return" 200 "$(code -X POST -H "$(H "$ADMIN")" "$BASE/api/v1/assets/$LAPTOP/return")"

echo "--- C6: license keys encrypted at rest, admin-only in responses"
LIC=$(curl -fsS -H "$(H "$ADMIN")" "$BASE/api/v1/assets?category=SOFTWARE_LICENSE" | json 'd[0]["licenseKey"] is not None')
check "admin sees pool key" True "$LIC"
LIC=$(curl -fsS -H "$(H "$ALICE")" "$BASE/api/v1/assets?category=SOFTWARE_LICENSE" | json 'd[0]["licenseKey"] is None')
check "faculty does not see pool key" True "$LIC"
STORED=$(docker compose exec -T db psql -U helpdesk_owner -d helpdesk -tAc \
  "select count(*) from asset where license_key is not null and license_key not like 'v1:%'")
check "no plaintext license keys in the database" 0 "$STORED"
LEAK=$(docker compose logs app 2>&1 | grep -c 'DEMO-JB' || true)
check "seeded license key not in app logs (M4)" 0 "$LEAK"

echo "--- T3 / S4: least privilege"
APPPW=$(docker compose exec -T db printenv DB_APP_PASSWORD)
denied() { docker compose exec -T -e PGPASSWORD="$APPPW" db psql -h 127.0.0.1 -U helpdesk_app -d helpdesk -tAc "$1" \
  >/dev/null 2>&1 && echo allowed || echo denied; }
check "app role can log in and read (control)" allowed "$(denied 'select count(*) from ticket_event')"
check "app role cannot delete audit history" denied "$(denied 'delete from ticket_event')"
check "app role cannot create tables" denied "$(denied 'create table pwn (x int)')"
check "app role is not superuser" denied "$(denied 'create role pwn superuser')"
check "app container user is not root" true "$([ "$(docker compose exec -T app id -u)" != 0 ] && echo true || echo false)"

if [ "$FAILS" -ne 0 ]; then echo "SMOKE TEST FAILED ($FAILS)"; exit 1; fi
echo "SMOKE TEST PASSED"
