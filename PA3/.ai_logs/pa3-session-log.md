# PA3 AI Session Log (manual log of the agent session)

> **AI Usage Log:** Kept by the Claude agent (`claude-opus-5-5`, Claude Code agentic session) during the session. Student prompts are **verbatim**. Each entry has a date and a summary of the agent's output.

---

## PA3-01 · 2026-12-01 · Harden the PA2 codebase into PA3/secure-codebase
**Student prompt (verbatim):**
> You're a security engineer hardening an existing codebase. Fix the security flaws without adding any new features, and keep the API routes and behaviour the same.
>
> 3.2 Security constraints (for each one, tell me where in the code it's enforced)
> C1 Login: Accept only RS256 tokens from the issuer http://localhost:9000 with the audience cs763-api, verified with the issuer's public key or JWKS URL from an environment variable. Reject none, HS256 and any other algorithm. Check exp, nbf, iss and aud (aud can be a list), with clock skew of 60 seconds or less. Never follow a jku header or trust an unknown key ID.
> C2 Missing or bad tokens: Return 401 for a missing, expired or invalid token. The only public endpoint is the health check.
> C3 Identity: The user is the token's sub and the roles come from its roles claim. Never take the owner from the request body. Store the owner's sub on each record when it's created.
> C4 Role checks: Enforce the role rules in the service context on every endpoint, and deny anything that isn't explicitly allowed.
> C5 Row-level checks: Check access on every read, update and delete of a single record. Lists only return rows the caller can see. Return 404 for records the caller can't access, so they don't learn the record exists, and note this in the README.
> C6 Encryption: Encrypt the sensitive field with AES-256-GCM and a unique nonce per value. Only decrypt for callers who are allowed to see it.
> C7 Key handling: Never commit the encryption key or the issuer's private key (the keys/ folder). Put only a placeholder in .env.example and git-ignore .env. Pass the key to the container through Docker Compose, and refuse to start if it's missing.
> C8 Input validation: Validate every write endpoint (bounds, lengths, allowed values) and reject unknown fields.
> C9 Fix every finding and mitigate every threat listed in the service context.
>
> 3.3 Output and verification
> O1 Work in a new secure-codebase folder copied from the PA2 code, and leave the PA2 folder untouched. The exact paths are in the service context.
> O2 Keep the PA2 API integration tests passing, updated to send valid tokens. Don't weaken or delete tests to make them pass.
> O3 Add tests for the mock issuer's negative-token cases (expired, wrong audience, alg none, HS256 confusion, unknown key ID, malicious jku and so on). Either use the mock issuer's tokens, or create equivalent tokens with the same case names in the test code using a test-only key pair. Don't commit any generated tokens or private keys.
> O4 Add a test where a different user's token is refused when it tries to access someone else's record.
> O5 Add a test showing the sensitive field is stored encrypted in the database and returned decrypted to a caller who is allowed to see it.
> O6 It must build and start with Docker Compose, including the token-issuer service.
> O7 Every file keeps the AI-contribution header format, every commit uses the AI: label, and no secrets are committed.
> O8 Security responses (400, 401, 403, 404) are expected and are not a change in API behaviour. Stop only when the build and all the tests pass, when you can't make progress, or when a fix would change a route or the request or response format for an authorized caller. In those last two cases, tell me what's blocking you.
> O9 When you're done, give me a short summary of what you changed and where each constraint (C1–C9) is enforced.
>
> 3.4a Service context (my repo, Domain 2: Resource Allocation & Help Desk Hub)
>
> Paths and build
> - Starting code: PA2/functional-codebase. Output: PA3/secure-codebase.
> - Stack: Java 21, Spring Boot 3.3, Maven, PostgreSQL 16, Docker Compose. Build and test with mvn -B verify.
> - Token issuer: https://github.com/schin8/cs763-mock-token-issuer (release v1.0.0). Add it as a token-issuer service in Docker Compose.
> - Health check (the only public endpoint): /actuator/health
>
> Domain definitions
> - Primary resource: the help desk ticket at /api/v1/assets/tickets/{ticket_id}, and the allocations it produces.
> - Roles: faculty_instructor (course instructors and lab faculty advisors) and admin (administrator and IT director).
> - Any logged-in user can read and search the asset catalog.
> - A faculty_instructor creates tickets and only sees their own, tracked by a stored requester_sub. They can only update or delete their own ticket while it's PENDING.
> - A faculty_instructor only sees allocations for courses or labs they're linked to in the mock data.
> - Only admin can approve or reject a ticket, run /allocate, create, update or delete assets, and process returns.
> - Sensitive field: the software license key value, on both the asset and the allocation. Only decrypt it for admin and for the requester of that allocation. Keys still in the pool are only shown to admin. Asset search doesn't need to search the key.
> - Mock data gap: mock-data/academic-units.json lists courses and labs with placeholder instructor names, not token subs. Add a mapping from each sub to the courses and labs they teach (for example, alice teaches CS763-F26) so the allocation rule works.
>
> Findings to fix (full details in PA2/sast-triage-report.md, section 2.1)
> - M1 Negative quantity or voucher amount increases stock or balance: TicketService.java:268–281
> - M2 No authentication or roles, so anyone can approve (including their own ticket), allocate, edit or delete: AssetController.java, TicketController.java, pom.xml
> - M3 allocate() checks stock and then deducts it with no lock: TicketService.java:249, 277–281
> - M4 License keys returned in responses and written to logs, and every allocation gets the same key: AllocationService.java:67, TicketService.java:283, 295, AssetService.java:70
> - M5 Rejecting an approved ticket leaves its assets stuck as RESERVED: TicketService.java:213
> - M6 reviewedBy, allocatedBy and the audit actor are text the caller types in, and deleting a ticket wipes its history: TicketService.java:200, 301, TicketEventRepository
> - M7 Error messages send back internal IDs and stock or balance numbers: ApiExceptionHandler.java:43
> - M8 Hardcoded and default database passwords, and Postgres exposed on port 5432: docker-compose.yml:19, 21, 39, application.yml:19
> - S1 GitHub Actions pinned to version tags instead of commit SHAs: .github/workflows/devsecops.yml. You may edit this file, but only to pin the actions to commit SHAs.
> - S4 Container runs as root: Dockerfile:28
> - S2 is already fixed and S3 is a false positive, so leave them alone.
>
> STRIDE threats to mitigate
> - T1 No paging or rate limits (CWE-770): one user could flood the API and slow it down or crash it for everyone.
> - T2 Log injection (CWE-117): user input goes into the logs as-is, so someone could add fake log lines.
> - T3 The app connects as the database superuser (CWE-250): if someone got SQL running through the app, they'd have full control of the database.

**Agent output (2026-12-01):**
- Copied `PA2/functional-codebase/` to `PA3/secure-codebase/` (PA2 left untouched) and confirmed the baseline first: 19/19 PA2 tests green.
- Security layer: Spring Security OAuth2 resource server with a custom Nimbus processor (RS256 only, strict key selector: requires a known `kid`, ignores `jku`/`jwk`/`x5u`/`x5c`), `iss`/`aud`/`exp`/`nbf`/`sub` validators with 60 s skew, a deny-by-default URL role table plus `@PreAuthorize`, JSON 401/403 handlers, and a per-caller rate limiter.
- Domain: `requester_sub` / `created_by_sub` / allocation `requester_sub`; row-level checks (404) in the services; AES-256-GCM `FieldEncryptor` with ciphertext-only entities and a `ResponseMapper` that decrypts only for admin/requester; response DTOs with the PA2 JSON fields; Bean Validation and unknown-field rejection; row locks; M5 reservation release; append-only history; generic error messages; `LogSafe` + log pattern guard.
- Deployment: non-root Dockerfile; Compose with `db` (no host port), `token-issuer` (upstream v1.0.0, keys in a volume) and `app`; secrets only from git-ignored `.env`; a least-privileged `helpdesk_app` DB role created at init.
- Tests: 84 total (19 PA2 + 65 new), plus `smoke-test.sh` against the live stack (all 41 checks pass, including the issuer's full `/negative` set).
- CI: the 18 `uses:` lines in `.github/workflows/devsecops.yml` pinned to commit SHAs (S1). No other workflow change.
- Agent iterations: test-data bug in one extra token case (`iat` after `exp`) fixed; a JWKS rate-limit exception on bursts of unknown `kid` found in the live smoke run and turned into a clean rejection (regression test added); the M3 race test was checked to fail with the locks removed.

**Interpretation choices the agent made:**
1. **Allocation visibility:** a `faculty_instructor` sees allocations for linked courses/labs **and** allocations issued to them as requester (so a requester can always see their own keys). Allocation tokens (`LIC-`/`HW-`/`VCH-`) are all treated as sensitive and decrypted only for admin and the requester.
2. **M4 "same key":** each license allocation now gets its own random `LIC-` seat key; the pool key stays on the asset (admin-only). Two PA2 assertions that expected the shared pool key were changed to assert the fix. They were not removed.
3. **M6:** body fields `reviewedBy`, `allocatedBy`, `requesterRole` are still accepted (so request formats don't change) but ignored. Two PA2 assertions that expected the typed-in names now expect the token `sub`.
4. **Admins:** may read all tickets (needed to review them) but cannot create, edit or delete tickets. Nobody can approve or allocate a ticket they requested (covers a token that holds both roles).
5. **Close transitions** (REJECTED/ALLOCATED → CLOSED) are admin-only (deny by default; not granted to faculty in the service context).
6. **Paging:** optional `page`/`size` query parameters (default and maximum 100) keep the response a plain JSON array.
7. **Mock data:** `alice` → CS763-F26 + LAB-SEC, `bob` → CS673-F26 + LAB-IOT, `carol` → LAB-SEC (co-advisor, used to test "linked but not requester"), `it-director` = admin.
