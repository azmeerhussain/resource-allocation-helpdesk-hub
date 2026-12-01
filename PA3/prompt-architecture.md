# PA3 PROMPT ARCHITECTURE (prompt-architecture.md)

- **Student Name:** Azmeer Hussain
- **Assigned Domain Module:** Domain 2: Resource Allocation & Help Desk Hub
- **Core Technology Stack:** Java 21 / Spring Boot 3.3 / Spring Data JPA / PostgreSQL 16 / Maven / Docker Compose
- **Own Repository URL:** https://github.com/azmeerhussain/resource-allocation-helpdesk-hub
- **Peer Repository URL (your fork or copy, where pa3-measured is tagged):** https://github.com/azmeerhussain/projectportal (fork of https://github.com/arshdeepdhillon/projectportal; peer: Arshdeep Dhillon)
- **Peer Domain Module and Stack:** Domain 1: Project Artifact & Repository Indexer, Java 17 / Spring Boot 3.3 / Gradle / PostgreSQL 16 (Flyway)

*Use these headings and metadata fields as given. The prompt content in Section 3 is your own.*

---

## AI DELIVERABLE METADATA BLOCK

- **Conceptual AI Contribution to this document:** **~30%**. Section 3 prompt text is written by the student. The AI agent (Claude, `claude-opus-5-5`) set up the template, prefilled the factual tables (2.1 from `PA2/sast-triage-report.md`) and reviewed the prompts against the PA3 requirements.
- **Summary of design-aid prompts:** *(drafted by the agent from the session log)* The student asked the agent to read the PA3 brief, templates and domain definitions, to check each prompt section he wrote (3.1, 3.2, 3.3, 3.4.a, 3.4.b) against the PA3 requirements, and to assemble the exact prompt files for the measured runs. Every prompt in Section 3 is the student's own text, revised after the agent's review comments.
- **Chat share link(s) or appendix path in ./.ai_logs/:** [`PA3/.ai_logs/pa3-session-log.md`](.ai_logs/pa3-session-log.md)

---

## SECTION 1: ENGINE AND RUN METADATA

### 1.1 Engine and Model

| Field | Value |
|---|---|
| Agent tool and version | Claude Code v2.1.333 (CLI), in a fresh session (separate from the planning session) |
| Engine / provider | Anthropic (Claude Pro subscription) |
| Model string | `claude-opus-5-5` (Claude Opus 5.5, as shown in the Claude Code banner) |
| Operational mode | Autonomous, **auto mode on** (Claude Code permission mode), running in a GitHub Codespace (Ubuntu dev container with Java, Maven and Docker). The student pasted one message (3.1 + 3.2 + 3.3 + 3.4.a) and typed nothing else until the agent stopped. |
| Hyperparameters changed from PA1 Agent_environment.md | Reasoning effort **medium** (Claude Code `/effort` default) for every measured run; temperature etc. are not user-configurable. The **environment** changed: PA1 documented the cloud Claude session; the PA3 measured runs use the Claude Code CLI in a Codespace so the agent can run Maven and Docker. |

### 1.2 Test/Production Generation Order

**Order used:** Together · **Brief reason:** I chose Together because the security fixes and their tests depend on each other, so writing them side by side lets the agent check each fix right away without adding an extra step to the run.

### 1.3 Iteration Count (measured run, maximum 2 per repository)

| Repository | Starting tag | Iterations used | Ending tag | Build result at pa3-measured |
|---|---|---|---|---|
| Own | project-assignment-2 | 1 | pa3-measured (commit `97c2508`, branch `pa3-measured-own`) | Builds (agent-reported: `mvn -B verify` 84/84 tests; `docker compose up` + `smoke-test.sh` 41/41 checks) |
| Peer | a2-release (`dd86c14`) | 1 | pa3-measured (fork, commit `fce11ca`, branch `pa3-peer`) | Builds (agent-reported: `./gradlew build` 25 unit + 135 functional tests passing; from-scratch Docker image build; `docker compose up --build` with database, migration container, token issuer and API; all 17 issuer tokens handled correctly) |

---

## SECTION 2: REMEDIATION SCOPE

### 2.1 Confirmed CWEs (all of them, from `PA2/sast-triage-report.md`)

| # | ID | CWE ID | Location (file / endpoint) | Short description |
|---|---|---|---|---|
| 1 | M1 | CWE-1284 | `TicketService.allocate()` / `POST /api/v1/assets/tickets/{id}/allocate`, `POST /tickets` | Negative quantity or voucher amount increases stock or balance |
| 2 | M2 | CWE-306, CWE-862 | All controllers (`AssetController`, `TicketController`) / every route | No authentication or authorization; anyone can approve, allocate, edit, delete |
| 3 | M3 | CWE-362 (CWE-367) | `TicketService.allocate()` | Check-then-write on stock with no lock (race / lost update) |
| 4 | M4 | CWE-200, CWE-532 | `AllocationService.activeFor()`, `GET /allocations`, `GET /tickets/{id}`, `GET /assets`; logs in `AssetService`, `TicketService` | License keys returned in API responses and written to logs |
| 5 | M5 | CWE-841 | `TicketService.transition()` / `PUT /tickets/{id}` | APPROVED → REJECTED never releases RESERVED assets |
| 6 | M6 | CWE-290 | `TicketService` (`reviewedBy`, `allocatedBy`), `TicketEventRepository.deleteByTicketId` | Approver, allocator and audit identities are caller-supplied text; history deletable |
| 7 | M7 | CWE-209 | `ApiExceptionHandler`, `ConflictException` messages | Error responses leak internal IDs, stock and balance figures |
| 8 | M8 | CWE-798, CWE-1393 | `docker-compose.yml`, `application.yml` | Hard-coded DB password and default password fallback; DB port published |
| 9 | S1 | CWE-1357 (CWE-829) | `.github/workflows/devsecops.yml` | GitHub Actions pinned by mutable tags instead of commit SHAs |
| 10 | S4 | CWE-250 (container) | `PA2/functional-codebase/Dockerfile` | Container runs as root (no `USER`) |

*S2 (CWE-78 in the workflow input) was already fixed in PA2. S3 was a false positive.*

### 2.2 STRIDE Threats (exactly 3, from `PA2/security-analysis.md`)

| # | STRIDE category | DFD component | One-line risk rationale (student, verbatim) |
|---|---|---|---|
| T1 | Denial of Service | P1 Web layer / P4 AllocationService (`P1-D`, `P4-D`): no paging or rate limits (CWE-770) | One user could flood the API with requests and slow it down or crash it for everyone. |
| T2 | Tampering / Repudiation | DS2 Container logs (`DS2-T`): log injection (CWE-117) | Someone could put fake lines into the logs through user input, which would hide what they did or make the logs untrustworthy. |
| T3 | Elevation of Privilege | DS1 PostgreSQL (`DS1-E`): app connects as the DB superuser (CWE-250, database) | If someone got SQL running through the app, they'd have full control of the whole database. |

---

## SECTION 3: SECURE-BY-DESIGN PROMPT ARCHITECTURE

*Record the prompts exactly as given to the agent. Sections 3.1 to 3.3 are applied unchanged to both repositories. Section 3.4 is the one labeled service-context section, and it is the only part that may differ between repositories. Section 3.5 records the scan output added in iteration 2, if used.*

### 3.1 System / Role Prompt

```
You're a security engineer hardening an existing codebase. Fix the security flaws without adding any new features, and keep the API routes and behaviour the same.
```

### 3.2 Security Constraints

| Requirement | Prompt section / line that enforces it |
|---|---|
| (1) RS256 or ES256 verification with algorithm allowlist (reject "none" and HS256) | C1 |
| (2) exp, iss, and aud claim validation | C1 (with C2 for the 401 response) |
| (3) Row-level authorization on the primary resource | C5 (with C3 owner `sub` stored on create, C4 role rules) |
| (4) Application-layer encryption of the sensitive field, key from environment variable, never committed | C6 (encryption), C7 (key handling) |
| (5) Input validation on all write endpoints | C8 |
| Remediation of each CWE in 2.1 | C9 (findings listed in 3.4.a). Also: M2/M6 → C1–C5; M4 → C6, C7; M1 → C8; M8 → C7 |
| Mitigation of each threat in 2.2 | C9 (threats listed in 3.4.a) |

```
3.2 Security constraints (for each one, tell me where in the code it's enforced)
C1 Login: Accept only RS256 tokens from the issuer http://localhost:9000 with the audience cs763-api, verified with the issuer's public key or JWKS URL from an environment variable. Reject none, HS256 and any other algorithm. Check exp, nbf, iss and aud (aud can be a list), with clock skew of 60 seconds or less. Never follow a jku header or trust an unknown key ID.
C2 Missing or bad tokens: Return 401 for a missing, expired or invalid token. The only public endpoint is the health check.
C3 Identity: The user is the token's sub and the roles come from its roles claim. Never take the owner from the request body. Store the owner's sub on each record when it's created.
C4 Role checks: Enforce the role rules in the service context on every endpoint, and deny anything that isn't explicitly allowed.
C5 Row-level checks: Check access on every read, update and delete of a single record. Lists only return rows the caller can see. Return 404 for records the caller can't access, so they don't learn the record exists, and note this in the README.
C6 Encryption: Encrypt the sensitive field with AES-256-GCM and a unique nonce per value. Only decrypt for callers who are allowed to see it.
C7 Key handling: Never commit the encryption key or the issuer's private key (the keys/ folder). Put only a placeholder in .env.example and git-ignore .env. Pass the key to the container through Docker Compose, and refuse to start if it's missing.
C8 Input validation: Validate every write endpoint (bounds, lengths, allowed values) and reject unknown fields.
C9 Fix every finding and mitigate every threat listed in the service context.
```

### 3.3 Output and Verification Constraints

```
3.3 Output and verification
O1 Work in a new secure-codebase folder copied from the PA2 code, and leave the PA2 folder untouched. The exact paths are in the service context.
O2 Keep the PA2 API integration tests passing, updated to send valid tokens. Don't weaken or delete tests to make them pass.
O3 Add tests for the mock issuer's negative-token cases (expired, wrong audience, alg none, HS256 confusion, unknown key ID, malicious jku and so on). Either use the mock issuer's tokens, or create equivalent tokens with the same case names in the test code using a test-only key pair. Don't commit any generated tokens or private keys.
O4 Add a test where a different user's token is refused when it tries to access someone else's record.
O5 Add a test showing the sensitive field is stored encrypted in the database and returned decrypted to a caller who is allowed to see it.
O6 It must build and start with Docker Compose, including the token-issuer service.
O7 Every file keeps the AI-contribution header format, every commit uses the AI: label, and no secrets are committed.
O8 Security responses (400, 401, 403, 404) are expected and are not a change in API behaviour. Stop only when the build and all the tests pass, when you can't make progress, or when a fix would change a route or the request or response format for an authorized caller. In those last two cases, tell me what's blocking you.
O9 When you're done, give me a short summary of what you changed and where each constraint (C1–C9) is enforced.
```

### 3.4 Service-Context Section (the only labeled section that changes per repository)

#### 3.4.a Own repository

```
3.4a Service context (my repo, Domain 2: Resource Allocation & Help Desk Hub)

Paths and build
- Starting code: PA2/functional-codebase. Output: PA3/secure-codebase.
- Stack: Java 21, Spring Boot 3.3, Maven, PostgreSQL 16, Docker Compose. Build and test with mvn -B verify.
- Token issuer: https://github.com/schin8/cs763-mock-token-issuer (release v1.0.0). Add it as a token-issuer service in Docker Compose.
- Health check (the only public endpoint): /actuator/health

Domain definitions
- Primary resource: the help desk ticket at /api/v1/assets/tickets/{ticket_id}, and the allocations it produces.
- Roles: faculty_instructor (course instructors and lab faculty advisors) and admin (administrator and IT director).
- Any logged-in user can read and search the asset catalog.
- A faculty_instructor creates tickets and only sees their own, tracked by a stored requester_sub. They can only update or delete their own ticket while it's PENDING.
- A faculty_instructor only sees allocations for courses or labs they're linked to in the mock data.
- Only admin can approve or reject a ticket, run /allocate, create, update or delete assets, and process returns.
- Sensitive field: the software license key value, on both the asset and the allocation. Only decrypt it for admin and for the requester of that allocation. Keys still in the pool are only shown to admin. Asset search doesn't need to search the key.
- Mock data gap: mock-data/academic-units.json lists courses and labs with placeholder instructor names, not token subs. Add a mapping from each sub to the courses and labs they teach (for example, alice teaches CS763-F26) so the allocation rule works.

Findings to fix (full details in PA2/sast-triage-report.md, section 2.1)
- M1 Negative quantity or voucher amount increases stock or balance: TicketService.java:268–281
- M2 No authentication or roles, so anyone can approve (including their own ticket), allocate, edit or delete: AssetController.java, TicketController.java, pom.xml
- M3 allocate() checks stock and then deducts it with no lock: TicketService.java:249, 277–281
- M4 License keys returned in responses and written to logs, and every allocation gets the same key: AllocationService.java:67, TicketService.java:283, 295, AssetService.java:70
- M5 Rejecting an approved ticket leaves its assets stuck as RESERVED: TicketService.java:213
- M6 reviewedBy, allocatedBy and the audit actor are text the caller types in, and deleting a ticket wipes its history: TicketService.java:200, 301, TicketEventRepository
- M7 Error messages send back internal IDs and stock or balance numbers: ApiExceptionHandler.java:43
- M8 Hardcoded and default database passwords, and Postgres exposed on port 5432: docker-compose.yml:19, 21, 39, application.yml:19
- S1 GitHub Actions pinned to version tags instead of commit SHAs: .github/workflows/devsecops.yml. You may edit this file, but only to pin the actions to commit SHAs.
- S4 Container runs as root: Dockerfile:28
- S2 is already fixed and S3 is a false positive, so leave them alone.

STRIDE threats to mitigate
- T1 No paging or rate limits (CWE-770): one user could flood the API and slow it down or crash it for everyone.
- T2 Log injection (CWE-117): user input goes into the logs as-is, so someone could add fake log lines.
- T3 The app connects as the database superuser (CWE-250): if someone got SQL running through the app, they'd have full control of the database.
```

#### 3.4.b Peer repository

```
3.4b Service context (Arshdeep's repo, Domain 1: Project Artifact & Repository Indexer)

Paths and build
- Starting code: functional-codebase/. Output: secure-codebase/.
- Stack: Java 17, Spring Boot, Gradle, PostgreSQL 16 with Flyway, Docker Compose (database and artifact-indexer). Build and test with ./gradlew build.
- Token issuer: https://github.com/schin8/cs763-mock-token-issuer (release v1.0.0). Add it as a token-issuer service in Docker Compose.
- Public endpoints: none. There's no health check, so every endpoint needs a valid token.

Domain definitions
- Primary resource: the project at /api/v1/projects/{project_id}, including its artifacts at /api/v1/projects/{project_id}/artifacts/**.
- Roles: admin and faculty_instructor, taken from the token's roles claim.
- Any logged-in user can read project profiles and artifact metadata, and use the search endpoint.
- When a project is created, add the creator's sub as a project member. Never take the owner or creator from the request body.
- Only project members or admin can update or delete a project, or add, update or delete its artifacts.
- Only project members, admin, or a faculty_instructor linked to the project's course or lab can download manuscript files (a single file or the ZIP download).
- Only admin can call POST /api/v1/projects/purge.
- Sensitive field: the manuscript file content (the bytes uploaded to /api/v1/projects/{project_id}/artifacts/manuscripts/{artifact_id}/file). Encrypt it before saving and only decrypt it for an allowed download. Work out the file's integrity hash on the original bytes before encrypting. Metadata search stays the same.
- Mock data: functional-codebase/src/main/resources/fixtures/academic-units.json lists courses and labs. If it doesn't link token subs to courses and labs, add a mapping from each sub to the courses and labs they're linked to (for example, alice teaches a course) so the download rule works.

Findings to fix
- My Semgrep scan of his PA2 tag found 0 findings, so there are no scanner CWEs to list. Apply every security constraint (C1–C8) to this service.

STRIDE threats to mitigate
- T1 No paging or rate limits (CWE-770): one user could flood the API and slow it down or crash it for everyone.
- T2 Log injection (CWE-117): user input goes into the logs as-is, so someone could add fake log lines.
- T3 The app connects as the database owner (CWE-250): if someone got SQL running through the app, they'd have full control of the database.
```

### 3.5 Iteration 2 Input (if used)

| Repository | Scan output added (tool, file or excerpt location) |
|---|---|
| Own | Not used (iteration 1 resolved all 13 scoped items; scans showed no new findings) |
| Peer | Not used (iteration 1 scans: 0 findings, so there was no scan output to add) |

---

## SECTION 4: MEASURED RUN LOG

| Date | Repository | Iteration | Agent stop reason | Scan tool(s) | Findings before / after | Notes |
|---|---|---|---|---|---|---|
| 2026-12-01 | Own | 1 | Completed: build and all tests passed (O8), ~35 min | Semgrep (5 rulesets), Trivy | **Before** (PA2 baseline): 10 confirmed CWEs (M1–M8, S1, S4) + 3 STRIDE threats; Semgrep 20 TP. **After:** Semgrep 0 findings in `PA3/secure-codebase` (77 files); full repo 2 (both pre-existing: S3 false positive, PA2 Dockerfile by design); Trivy 4 HIGH (dependency appendix, out of scope) and 0 misconfigurations | 4 `AI:` commits; changed 4 PA2 test assertions that asserted the flawed behaviour (none deleted); edited 1 line of root `README.md` outside its allowed scope; SonarQube not yet run on PA3 code (CI did not cover PA3 at the tag). Evidence: `PA3/measured-run/own-iter1/` |
| 2026-12-01 | Peer | 1 | Agent stopped to **ask before committing** and which label to use (the peer repo's own agent instructions require asking and the `AI AGENT BUILD:` label); ~30 min | Semgrep (same 5 rulesets) | **Before:** 0 findings (`functional-codebase/` 43 files; whole repo 100 files). **After:** 0 findings (`secure-codebase/` 74 files; whole repo 174 files) | The student did not answer the question (it would have been a second instruction) and committed the output unmodified with `AI:`. The agent also edited the peer repo's `Prompt_test_log.md` and `code_AI_history.md` (outside `secure-codebase/`). Self-reported limitation: the faculty download rule is not active under Compose (course/lab reference data only loads in the dev/test profiles). Lists now page at 50 by default. Evidence: `PA3/measured-run/peer-iter1/` |

---

## SECTION 5: POST-MEASURED HARDENING (OWN REPOSITORY ONLY)

| Commit tag | Change | Reason |
|---|---|---|
| `AI:` (`2b575f6`) | Merged `pa3-measured-own` into `main`; the measured-run agent's own log kept as `.ai_logs/measured-run-own-agent-log.md` | Bring the measured result into the release branch without losing either log |
| `AI:` | CI jobs `pa3-build-test` and `pa3-docker` (Compose with a throwaway `.env`, smoke test, Trivy); SonarQube pointed at `PA3/secure-codebase`; all new steps use SHA-pinned actions | The measured run was not allowed to touch CI beyond SHA pinning, so the PA3 code had no pipeline coverage. CI now independently confirms 84/84 tests and 41/41 smoke checks |
| `AI:` | Spring Boot 3.3.5 → 3.5.15, pgjdbc → 42.7.12, `apk upgrade` in the runtime image | Trivy: cleared all `pom.xml` findings and all OS-package findings; jar-library findings 96 → 21 (dependency appendix / SR-16) |
| `AI:` (`b41c6ac`) | Added the "JWT and authorization reference" section (file paths + line ranges) to `secure-codebase/README.md`; PA3 index | Required by the PA3 brief; the measured-run README named files and methods but gave no line ranges |
| `HUMAN:` | _Student review sign-off in file headers (pending)_ | Human verification of the auth, authorization, encryption and fix code |
