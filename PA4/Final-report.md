# CS763 Final Report: Resource Allocation & Help Desk Hub (Domain 2)

Azmeer Hussain · Boston University MET CS763 Secure Software Development · December 2026
Repository: https://github.com/azmeerhussain/resource-allocation-helpdesk-hub

## AI Usage Log

| Field | Value |
|---|---|
| Conceptual AI contribution | ~75% AI. Claude drafted sections 1-7 and 9 from the measured results. Section 8 and the quoted PA3 passages are the student's own words (section 8 with two factual corrections the student accepted). |
| Tool / model | Claude (Anthropic), claude-opus-5-5, Claude Code-based agentic session in a cloud workspace |
| Design-aid prompts (summary) | PA4-00: "Time for the final deliverable. take a look in the folder for any updated instructions and lets get started." The AI planned PA4, wrote the deployment, exploit and DAST tooling, ran it in GitHub Actions, and drafted the PA4 documents. Full history with dates: `PA4/.ai_logs/pa4-session-log.md`. PA1-PA3 logs: `code_AI_history.md`, `PA2/.ai_logs/`, `PA3/.ai_logs/`. |
| Human oversight | The student chose the domain, stack and agent; triaged every PA2 finding; wrote the PA3 prompt architecture and threat selection; reviewed the six security-critical PA3 files line by line; runs the live demo. |

## 1. Summary

An AI agent (Claude Code, claude-opus-5-5) built the same Domain 2 service twice:
- **Phase 2:** a happy-path prompt that never mentioned security.
- **Phase 3:** a secure-by-design prompt architecture.

Both versions were deployed side by side with Docker Compose and attacked with:
- the OWASP ZAP API scan, with four scans: naive; secure without a token; secure with an admin token; secure with a faculty token;
- 12 groups of hand-built proof-of-concept attacks.

**Results:**
- **Phase 2:** all 8 confirmed logic and design weaknesses from the PA2 triage (M1-M8) were **exploitable at runtime**. So were the 3 STRIDE threats chosen in PA3 (T1-T3). Examples:
  - unsigned and attacker-signed admin tokens were accepted;
  - a negative quantity turned 10 laptops into 15;
  - 10 parallel allocations were all granted from a stock of 3;
  - license keys were stored and returned in plaintext;
  - the database accepted the default password from the host.
- **Phase 3:** every one of these attacks was **blocked**.
- **ZAP:** 5 warning types on Phase 2 and 1 on Phase 3 (a missing CORP header, low risk). It found **none** of the authorization, logic or concurrency flaws. Those needed manual, identity-aware testing.

## 2. Service, architecture and stack

**Service:** Domain 2, the Project Portal's Resource Allocation & Help Desk Hub. It covers:
- lending hardware (laptops, IoT nodes, YubiKeys);
- software license keys and cloud credit vouchers for courses and labs;
- a ticket workflow: submit → approve or reject → allocate → return.

| Layer | Phase 2 (naive) | Phase 3 (secure) |
|---|---|---|
| Runtime | Java 21, Spring Boot 3.3, Spring Data JPA | Java 21, Spring Boot 3.5.15, Spring Security 6 OAuth2 resource server |
| Data | PostgreSQL 16, one superuser-like role | PostgreSQL 16, schema owner + least-privileged `helpdesk_app` role |
| Identity | none | RS256 JWTs from the CS763 mock issuer (iss `http://localhost:9000`, aud `cs763-api`), roles `admin` / `faculty_instructor` |
| Sensitive field | license key in plaintext | AES-256-GCM (`v1:` format, random 12-byte nonce, column as AAD), key from `HELPDESK_ENCRYPTION_KEY` |
| Deployment | `PA2/functional-codebase/docker-compose.yml` (app + db, db on host 5432) | `PA3/secure-codebase/docker-compose.yml` (app + db + token issuer, db not published, read-only non-root app) |
| Pipeline | GitHub Actions: Maven tests, Docker smoke test, Trivy, Semgrep, SonarQube Cloud | same, plus PA3 jobs and `pa4-dast.yml` |

## 3. AI agent setup

- **Agent:** Claude Code with model claude-opus-5-5, in auto mode with medium effort, running in a GitHub Codespace. The PA3 measured runs used Claude Code v2.1.333. Full details are in `Agent_environment.md` and `PA3/prompt-architecture.md` §1.1.
- **Phase 2:** one functional prompt (PA2-01), with security deliberately left out.
- **Phase 3:** a three-layer prompt architecture:
  - role and constraints (C1-C9);
  - output requirements (O1-O9);
  - a labelled service-context section.
- **Measured runs:** the architecture was applied unchanged to this repo and to the peer's repo (Arshdeep Dhillon, Domain 1), one iteration each, tagged `pa3-measured`.
- **PA4:** the agent wrote the attack and scan tooling and ran it in GitHub Actions.
  - Neither the agent's cloud sandbox (no registry access) nor the student's PC (virtualization disabled) could run containers.
  - The live demo runs in a Codespace.

## 4. Phase 2 vs Phase 3

| ID | Phase 2 weakness (from `PA2/sast-triage-report.md`) | Found by | Phase 3 control | PA4 runtime result |
|---|---|---|---|---|
| M1 | Negative quantity or voucher amount increases stock (CWE-1284) | manual review | `@Min(1) @Max(100)` and decimal bounds on every write DTO | naive 10 → 15; secure 400 |
| M2 | No authentication or authorization (CWE-306, CWE-862) | manual review | JWT resource server, role table, deny by default, row-level `canSee` | naive 200 to anyone; secure 401 / 403 / 404 |
| M3 | Allocation race, lost update (CWE-362) | manual review | `SELECT … FOR UPDATE` on asset rows in sorted order | naive 10 of 3 granted; secure 3 of 3 |
| M4 | License keys in responses and logs (CWE-200, CWE-532) | manual review | key hidden unless admin or requester, never logged, encrypted at rest | naive plaintext everywhere; secure `null` / 0 log lines / `v1:` ciphertext |
| M5 | Reject leaves asset RESERVED (CWE-841) | manual review | `releaseReservations` on APPROVED → REJECTED | naive stuck; secure AVAILABLE |
| M6 | Approver identity taken from the request body (CWE-290) | manual review | actor = token `sub` | naive "IT Director" spoofed; secure `it-director` from token |
| M7 | Errors leak IDs and stock (CWE-209) | manual review | fixed generic messages | naive leaks UUID + stock; secure generic |
| M8 | Hard-coded / default DB credentials, DB on host (CWE-798, CWE-1393) | manual review | env-only secrets, no defaults, no published port | naive `psql` with `helpdesk/helpdesk`; secure refused |
| S1, S4 | Mutable action tags; container runs as root | Semgrep | actions pinned to SHAs; non-root user | (pipeline / image hardening, verified by Semgrep and Trivy in PA3) |
| T1-T3 | DoS, log tampering, DB privilege | PA3 STRIDE | rate limit 120/min + paging; CR/LF neutralised; least-privilege DB role | naive 200/200 served, forged log line; secure 83 × 429, 400 |

**The main observation from PA2 holds at runtime.** SAST (Semgrep, SonarQube) reported only pipeline and container issues on the naive code. Every high-impact weakness was a logic or authorization flaw found by reading the code, and PA4 shows each one is exploitable.

**New issues seen in Phase 3:**
- ZAP found that neither variant sets `Cross-Origin-Resource-Policy` (low).
- The secure API stores HTML as plain data. That is fine for a JSON API, but a future web front end must encode output.
- The in-memory rate limiter resets on restart and is not shared across replicas.

No regression was found: the PA2 API integration tests (updated for authentication), 84/84 tests and the 41-check smoke test still pass on the PA3 code.

## 5. DAST results (OWASP ZAP 2.17.1, API scan)

Raw reports and full triage: `PA4/dast-scan-results/` (Readme.md).

| | Naive | Secure, no token | Secure, admin | Secure, faculty |
|---|---|---|---|---|
| FAIL alerts | 0 | 0 | 0 | 0 |
| WARN alert types | 5 | 1 | 1 | 1 |
| Rules passed | 116 | 119 | 119 | 119 |

**Naive warnings:**
- server 500s on a null byte or over-long input: true positive, missing validation (CWE-20);
- "Buffer Overflow" and "Format String": false positives in Java, caused by the same 500s;
- missing `X-Content-Type-Options`: true positive, low;
- missing CORP: true positive, low.

**Secure:**
- The only warning is the missing CORP header.
- The 4xx responses ZAP recorded are the controls working: 401 with no token, 403 from the role table and deny-by-default, 400 from validation, 404 from row-level checks.

**Method note:** for the secure scans only, the rate limit was raised so ZAP's payloads would reach the handlers. The limiter is tested at its real setting in E12.

**What ZAP could not see:** a black-box scanner does not know that Bob must not read Alice's ticket, that faculty must not approve tickets, or that a quantity must be positive. On the naive target it returned "200 OK" for all of these, and that looks normal to a scanner.

## 6. Manual penetration testing

Full step-by-step walk-throughs: `PA4/exploit-validation-log.md`. Raw output: `PA4/exploits/results/` (GitHub Actions run 47910985291; the same verdicts in run 47909671159).

| # | Attack | Naive | Secure |
|---|---|---|---|
| E1 | No token | exploited | 401 |
| E2 | alg=none, attacker-key, payload-swapped admin tokens; 17 mock-issuer cases | all accepted (201) | all forged 401; 17/17 correct |
| E3 | BOLA: read/delete another user's ticket | 200 / 204 | 404 |
| E4 | Faculty self-approval as "IT Director" | 200, audit spoofed | 403 |
| E5 | Negative quantity | stock 10 → 15 | 400 |
| E6 | License key in API, logs, DB | plaintext | hidden, not logged, `v1:` ciphertext |
| E7 | Error leakage | UUID + stock in message | generic |
| E8 | DB with default password | readable | no port, password refused |
| E9 | Parallel allocations | 10 of stock 3 | exactly 3 |
| E10 | Reject after approve | stays RESERVED | AVAILABLE |
| E11 | SQLi / CR-LF log injection / stored script | SQLi not exploitable; forged log line; stored as data | SQLi not exploitable; 400; stored as data |
| E12 | 200-request burst; size=100000 | all served; no paging | 83 × 429; 400 |

**The cryptographic defences behind E2 and E6:**
- **Token verification:** the decoder accepts only RS256 signatures made with a key fetched from the trusted JWKS URL for a known `kid`. `none`, HS256 and PS256 are refused by an explicit allowlist (`JwtDecoderConfig.java` 162-195). `exp` is required, and `nbf`, `iss` and `aud` are validated with a 60 s skew (78-99). This is why an unsigned token, an HMAC "key confusion" token, an attacker's RSA signature and an edited payload all fail.
- **License keys:** encrypted with AES-256-GCM. Each value gets a fresh 12-byte nonce, and the column name is bound as additional authenticated data, so ciphertext cannot be moved to another column undetected (`FieldEncryptor.java` 70-110). The 32-byte key exists only in the environment, and the app refuses to start without it.

## 7. Insight from securing the peer's codebase

The same PA3 prompt architecture was applied to Arshdeep Dhillon's Domain 1 service: Gradle, Java 17, a different data model. In the student's words (`PA3/cross_service_remediation_analysis.md` §4-5):

> "Both runs covered everything they targeted in a single iteration. My repo had 10 specific findings with locations, so the agent had clear targets and I could check each one. Semgrep found nothing in Arshdeep's repo, so the agent worked only from the general constraints. One rule ended up partial: faculty download access only works in tests, because the course data doesn't load in Docker Compose."

> "On Arshdeep's repo, the agent followed his repo's own agent rules over my prompt. It asked before committing, used his commit label and edited his AI logs."

> "I only scanned Arshdeep's repo with Semgrep, and finding 0 doesn't mean there were no flaws."

**What PA4 adds:**
- The PA3 controls that were specific and testable in the prompt (asymmetric JWT, row-level checks, validation bounds, row locks) are exactly the ones that held under live attack here.
- The prompt worked best where the triage gave concrete findings. On the peer repo, with no SAST findings, the agent relied on generic constraints and one rule ended up partial.
- DAST alone would not have closed that gap. As section 5 shows, ZAP does not test who may do what.

## 8. Student conclusions

*Written by the student (verbatim, two factual corrections suggested by the AI and accepted by the student: "10 allocation requests sent at the same time all went through" and "and some server errors on bad input").*

Going into this project I assumed the AI would add basic security on its own, but it didn't. In Phase 2 I only asked for working code and passing tests, and that's all it did. The tests passed, but when we attacked it in PA4, all 8 of the logic flaws from my PA2 triage worked. Anyone could approve a ticket, the negative quantity turned 10 laptops into 15, and 10 allocation requests sent at the same time all went through from a stock of 3. In Phase 3, once I told the agent what security rules to follow, those same attacks were blocked. It was the same model both times, so most of the difference came from my prompt.

I was also surprised by how little the scanners found. Semgrep and SonarQube mostly flagged things in the pipeline and the Dockerfile, and ZAP only found a few missing headers and some server errors on bad input. They didn't catch any of the serious problems, like one user reading another user's ticket or a faculty member approving their own request. A scanner has no idea who's supposed to be allowed to do what, so I only found those by reading the code and testing with different users myself.

Comparing my repo to Arshdeep's showed me how much detail matters. On my repo the agent had a list of exact findings and where they were, and those fixes held up when we attacked them. On his repo Semgrep found nothing, so the agent only had the general rules to go on, and one of the rules ended up only partly working.

I also learned not to fully trust the agent's summary. In both runs it did things it wasn't supposed to, like editing files outside its folder, following the rules in Arshdeep's repo instead of mine, and changing some of the old tests. I only noticed because I went through the important files myself and re-ran the attacks. Overall, I think AI can help build secure code, but someone still has to give it clear security requirements and then check what it actually did.

## 9. Limitations

- **Coverage of the API description:** the ZAP API definition was written by the agent from the controllers. Routes missing from it would not have been scanned. It covers all 13 operations (8 paths) in the two controllers plus health.
- **Rate limit raised for DAST:** the secure DAST scans ran with the rate limit raised. Real attackers would see 429s much sooner.
- **Where it ran:** all runtime results come from GitHub-hosted runners (ubuntu-latest), on fresh databases seeded with mock data. The race result (E9) depends on timing. It reproduced in both runs, but the exact lost-update count can vary.
- **Peer repository:** it was only scanned with Semgrep and was not attacked at runtime in PA4.

## Appendix: where everything is

| Item | Path |
|---|---|
| Side-by-side deployment | `PA4/deploy/` |
| PoC script and raw results | `PA4/exploits/` |
| ZAP tooling and API definition | `PA4/dast/`, `.github/workflows/pa4-dast.yml` |
| ZAP raw reports + triage | `PA4/dast-scan-results/` |
| Exploit walk-throughs | `PA4/exploit-validation-log.md` |
| Demo runbook | `PA4/demo/DEMO-RUNBOOK.md` |
| AI session log | `PA4/.ai_logs/pa4-session-log.md` |
| JWT / authorization line ranges | `PA3/secure-codebase/README.md` |
