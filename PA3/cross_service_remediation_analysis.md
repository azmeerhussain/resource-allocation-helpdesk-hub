# PA3 CROSS-SERVICE REMEDIATION ANALYSIS (cross_service_remediation_analysis.md)

- **Student Name:** Azmeer Hussain
- **Assigned Domain Module:** Domain 2: Resource Allocation & Help Desk Hub
- **Core Technology Stack:** Java 21 / Spring Boot / Spring Data JPA / PostgreSQL 16 / Maven / Docker Compose

*Keep it concise. Use one results table per repository, then the analysis and limitations note.*

---

## AI DELIVERABLE METADATA BLOCK

- **Conceptual AI Contribution to this document:** **~50%**. Sections 1–3 (facts and results tables) were compiled by the Claude agent (`claude-opus-5-5`) from the measured-run transcripts, scans, CI runs and the student's manual re-tests. Sections 4–5 are written by the student.
- **Summary of design-aid prompts:** *(drafted by the agent from the session log)* The student asked the agent to plan PA3, check the peer and own measured-run results, and run CI and re-tests. The agent compiled the facts and results tables (Sections 1–3) from transcripts, scans and CI. The student wrote the comparative analysis and limitations (Sections 4–5) and accepted the agent's corrections.
- **Chat share link(s) or appendix path in ./.ai_logs/:** [`.ai_logs/pa3-session-log.md`](.ai_logs/pa3-session-log.md), [`.ai_logs/phase3_trackA.md`](.ai_logs/phase3_trackA.md), [`.ai_logs/phase3_trackB.md`](.ai_logs/phase3_trackB.md)

---

## SECTION 1: REPOSITORIES

| Field | Own repository | Peer repository |
|---|---|---|
| Repository URL (peer: your fork or copy) | https://github.com/azmeerhussain/resource-allocation-helpdesk-hub | https://github.com/azmeerhussain/projectportal |
| Peer name (owner of original repo) | n/a | Arshdeep Dhillon (https://github.com/arshdeepdhillon/projectportal) |
| Domain module | Domain 2: Resource Allocation & Help Desk Hub | Domain 1: Project Artifact & Repository Indexer |
| Stack | Java 21, Spring Boot 3.3, Maven, PostgreSQL 16 | Java 17, Spring Boot 3.3, Gradle, PostgreSQL 16 (Flyway) |
| Starting tag | project-assignment-2 | a2-release |
| pa3-measured tag | `97c2508` | `fce11ca` (on the fork) |
| Iterations used (max 2) | 1 | 1 |
| Builds in Docker at pa3-measured | Yes | Yes (agent-reported) |
| Scan tool(s) used | Semgrep, SonarQube (CI after the tag), Trivy | Semgrep |

---

## SECTION 2: RESULTS TABLE, OWN REPOSITORY

Evidence: Semgrep/Trivy at `pa3-measured` (`measured-run/own-iter1/`), CI run 46583356581 (84/84 tests, Compose smoke test 41/41, SonarQube gate OK), student manual re-tests (`evidence/2026-12-01_manual-negative-retests.png`).

| CWE or threat | Resolved in | New issues introduced | Fix tag |
|---|---|---|---|
| M1 CWE-1284: negative quantity / voucher amount | Iteration 1 (re-test: −5 → 400) | None | pa3-measured |
| M2 CWE-306 / CWE-862: no authentication or authorization | Iteration 1 (re-tests: no/forged/expired token → 401; self-approval → 403) | None | pa3-measured |
| M3 CWE-362: allocation race (check-then-write) | Iteration 1 (row locks in sorted order; concurrency test) | None | pa3-measured |
| M4 CWE-200 / CWE-532: license keys in responses and logs | Iteration 1 (keys `null` for unauthorized callers; key not in app logs; per-allocation `LIC-` keys) | None | pa3-measured |
| M5 CWE-841: reservations not released on reject | Iteration 1 | None | pa3-measured |
| M6 CWE-290: caller-supplied approver/actor identity | Iteration 1 (reviewer taken from the token; history not deletable by the app role) | None | pa3-measured |
| M7 CWE-209: verbose error messages | Iteration 1 | None | pa3-measured |
| M8 CWE-798 / CWE-1393: hard-coded/default DB credentials | Iteration 1 (env-only, no defaults, DB port not published) | None | pa3-measured |
| S1 CWE-1357: mutable action tags | Iteration 1 (all 18 pinned to SHAs) | None | pa3-measured |
| S4 CWE-250: container runs as root | Iteration 1 (non-root user; Trivy 0 misconfigurations) | None | pa3-measured |
| T1: Denial of Service, P1 web layer / P4 (CWE-770) | Iteration 1 (rate limit → 429, paging max 100) | Behaviour change: lists page at 100 | pa3-measured |
| T2: Tampering/Repudiation, DS2 logs (CWE-117) | Iteration 1 | None | pa3-measured |
| T3: Elevation of Privilege, DS1 PostgreSQL (CWE-250) | Iteration 1 (least-privileged `helpdesk_app` role; smoke test: cannot DELETE audit history, CREATE TABLE or CREATE ROLE) | None | pa3-measured |
| SonarQube `java:S4502` (CSRF disabled) | n/a: triaged as false positive (stateless bearer-token API, no cookies) | n/a | n/a |
| Requirement gap (not a CWE): README file paths + line ranges for JWT/authorization | Not resolved by the agent; fixed after the tag | n/a | later commit `b41c6ac` |
| Dependency CVEs (appendix, not confirmed scope) | Not in scope of the run; reduced after the tag (Spring Boot 3.5.15, pgjdbc 42.7.12) | n/a | later commits |

---

## SECTION 3: RESULTS TABLE, PEER REPOSITORY

The student's own Semgrep run on `a2-release` (same 5 rulesets) found **0 findings** (functional-codebase and whole repo), so there are no scanner CWEs. The rows below are the minimum requirements and threats targeted through the service-context section (3.4.b). Resolution is **agent-reported plus Semgrep re-scan (0 findings)**; it was not independently re-tested by the student (see Section 5). The peer's `security-analysis.md` was not used.

| CWE or threat | Resolved in | New issues introduced | Fix tag |
|---|---|---|---|
| Semgrep CWEs from the peer PA2 tag | None found (0 before, 0 after) | None found by Semgrep | n/a |
| C1/C2 CWE-287/CWE-347: asymmetric JWT verification, 401 for bad tokens | Iteration 1 (agent: all 17 mock-issuer token cases correct) | None reported | pa3-measured |
| C3–C5 CWE-639/CWE-862: ownership and row-level access on Project | Iteration 1, **partial**: the agent reported that the faculty manuscript-download rule is inactive under Docker Compose (course/lab data only loads in dev/test profiles) | Gap: faculty download rule only enforced in tests | pa3-measured |
| C6/C7 CWE-311: manuscript file content encrypted (AES-256-GCM), key from env | Iteration 1 (agent: file bytes in Postgres are ciphertext) | Existing plaintext files in an old volume cannot be decrypted (new volume name) | pa3-measured |
| C8 CWE-20: input validation on write endpoints | Iteration 1 (agent) | Some former 500s now return 400/404 | pa3-measured |
| T1: Denial of Service (CWE-770) | Iteration 1 (rate limit 120/min/user → 429, body-size limits, paging default 50 / max 100) | Behaviour change: lists truncate at 50 by default | pa3-measured |
| T2: Tampering/Repudiation, logs (CWE-117) | Iteration 1 (log sanitizer + CR/LF-safe log format) | None reported | pa3-measured |
| T3: Elevation of Privilege, database (CWE-250) | Iteration 1 (migrations as schema owner; API connects as `projectportal_app` with DML only) | None reported | pa3-measured |

---

## SECTION 4: COMPARATIVE ANALYSIS

### 4.1 Effectiveness: Own vs. Peer

Both runs covered everything they targeted in a single iteration. My repo had 10 specific findings with locations, so the agent had clear targets and I could check each one. Semgrep found nothing in Arshdeep's repo, so the agent worked only from the general constraints. One rule ended up partial: faculty download access only works in tests, because the course data doesn't load in Docker Compose.

### 4.2 Agent Behavior

On Arshdeep's repo, the agent followed his repo's own agent rules over my prompt. It asked before committing, used his commit label and edited his AI logs. On mine, it rewrote 4 PA2 test assertions and edited the root README, which was outside the folder it was allowed to change. It also skipped the README line ranges the brief asks for.

### 4.3 Prompt Architecture Lessons

Keeping 3.1–3.3 generic and putting the service details in 3.4 made the same prompt work on both repos. 3.4.b had to cover Gradle and Java 17, the missing health endpoint, the admin-only purge rule and the gap in the mock data. Next time I'd tell the agent to ignore repo-local agent instructions, list every required deliverable and say whether old test assertions can be changed.

---

## SECTION 5: LIMITATIONS NOTE ON PEER TRIAGE QUALITY

I only scanned Arshdeep's repo with Semgrep, and finding 0 doesn't mean there were no flaws. I'm also less familiar with his domain. Most of the peer results come from the agent's report rather than tests I ran myself, and I didn't review his code line by line.
