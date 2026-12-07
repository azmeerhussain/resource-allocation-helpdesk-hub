# PA4 live demo runbook (10 minutes)

> **AI Usage Log:** Written by Claude (claude-opus-5-5) in the PA4 planning session (`PA4/.ai_logs/pa4-session-log.md`), ~100% AI. The student presents and runs every command live.

## Before the presentation (about 10 minutes, do not do this on camera)

1. On GitHub: **Code → Codespaces → Create codespace on main** (4-core is enough). Your own PC does not need Docker.
2. In the Codespace terminal:
   ```bash
   bash PA4/deploy/up-both.sh        # builds and starts both stacks, about 3-5 minutes the first time
   ```
   It ends by printing `docker ps` and `{"status":"UP"}` for both apps.
3. Do a dry run once: `bash PA4/exploits/pa4-exploits.sh E1`. Then reset to fresh data so the live numbers start clean:
   ```bash
   bash PA4/deploy/down-both.sh && bash PA4/deploy/up-both.sh
   ```
4. Open these tabs: the slides, this runbook, and the four code links in step 6.

## During the demo

| Time | Part | What to show |
|---|---|---|
| 0:00-1:00 | i. Domain, architecture, stack | Slides 1-2 |
| 1:00-2:00 | ii. AI agent setup | Slide 3 |
| 2:00-3:30 | iii. Phase 2 vs Phase 3 | Slides 4-5 |
| 3:30-8:00 | iv. Live demo | Steps 1-6 below |
| 8:00-10:00 | v. DAST findings, peer insight | Slides 6-8 |

### Step 1: both containers running

```bash
docker ps --format 'table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}'
```
Say: "naive PA2 on 8081 with its database published on 5432, secure PA3 on 8082 with the token issuer on 9000 and no database port."

### Step 2: one attack by hand, so the audience sees the raw request

```bash
N=http://localhost:8081; S=http://localhost:8082
curl -s -o /dev/null -w 'naive  no token -> %{http_code}\n' $N/api/v1/assets
curl -s -o /dev/null -w 'secure no token -> %{http_code}\n' $S/api/v1/assets
```
Expected: naive 200, secure 401.

### Step 3: forged tokens (the core PA3 requirement)

```bash
bash PA4/exploits/pa4-exploits.sh E2
```
Point at the three admin forgeries: alg=none, signed with an attacker's key, and a real token with an edited payload. Each one creates an asset on naive (201) and gets 401 on secure. Then the issuer's 17 test tokens: naive accepts every invalid one, secure handles 17/17 correctly.

### Step 4: authorization and business-logic attacks

```bash
bash PA4/exploits/pa4-exploits.sh E3 E4 E5
```
- E3: Bob reads and deletes Alice's ticket. naive 200/204, secure 404.
- E4: Alice approves her own ticket as "IT Director". naive 200 with the fake name in the audit trail, secure 403. The admin's real identity comes from the token.
- E5: quantity -5. naive stock goes from 10 to 15, secure 400.

### Step 5: data protection and concurrency

```bash
bash PA4/exploits/pa4-exploits.sh E6 E8 E9
```
- E6: license key in faculty responses, logs and the DB on naive. On secure: hidden, not logged, stored as `v1:...` ciphertext.
- E8: `psql` into naive's DB with `helpdesk/helpdesk`. Secure has no published port and no default password.
- E9: 10 parallel allocations against stock 3. naive lets all 10 through, secure exactly 3.

(If time allows: `bash PA4/exploits/pa4-exploits.sh` runs all 12 groups in about a minute and prints a summary.)

### Step 6: code walkthrough (GitHub, main branch)

| Defence | Link |
|---|---|
| RS256 allowlist, known kid only, `jku`/`jwk` ignored | [JwtDecoderConfig.java L162-195](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/blob/main/PA3/secure-codebase/src/main/java/edu/bu/cs763/helpdesk/security/JwtDecoderConfig.java#L162-L195) |
| exp (required), nbf, iss, aud checks, 60 s skew | [JwtDecoderConfig.java L78-99](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/blob/main/PA3/secure-codebase/src/main/java/edu/bu/cs763/helpdesk/security/JwtDecoderConfig.java#L78-L99) |
| Route role table, deny by default | [SecurityConfig.java L80-94](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/blob/main/PA3/secure-codebase/src/main/java/edu/bu/cs763/helpdesk/security/SecurityConfig.java#L80-L94) |
| Row-level check: `canSee` and `lockVisible` (404) | [TicketService.java L400-407](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/blob/main/PA3/secure-codebase/src/main/java/edu/bu/cs763/helpdesk/service/TicketService.java#L400-L407) |
| Sorted row locks before the stock check (race fix) | [TicketService.java L299-397](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/blob/main/PA3/secure-codebase/src/main/java/edu/bu/cs763/helpdesk/service/TicketService.java#L299-L397) |
| AES-256-GCM, random 12-byte nonce, column as AAD | [FieldEncryptor.java L70-110](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/blob/main/PA3/secure-codebase/src/main/java/edu/bu/cs763/helpdesk/crypto/FieldEncryptor.java#L70-L110) |
| Quantity must be 1-100 | [TicketItemRequest.java L30-36](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/blob/main/PA3/secure-codebase/src/main/java/edu/bu/cs763/helpdesk/web/dto/TicketItemRequest.java#L30-L36) |

For contrast, the naive check-then-write that E5 and E9 exploit: [PA2 TicketService.java allocate()](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/blob/main/PA2/functional-codebase/src/main/java/edu/bu/cs763/helpdesk/service/TicketService.java#L240-L309).

## After

```bash
bash PA4/deploy/down-both.sh
```
Then stop or delete the Codespace.

## If something goes wrong

- A stack does not come up: `docker compose -p pa4-secure logs app | tail -40` (or `pa4-naive`), then rerun `up-both.sh`.
- Port 5432 is already in use: another PostgreSQL is running in the Codespace. Stop it, or start from a new Codespace.
- Out of time: show the recorded CI run instead (`PA4/dast-scan-results/exploit-run.txt`), which contains the same output.
