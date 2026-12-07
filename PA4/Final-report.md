# FINAL TECHNICAL SECURITY ENGINEERING REPORT

**Title:** Empirical Security Evaluation of AI-Generated Microservices: Domain 2, Resource Allocation & Help Desk Hub
**Author:** Azmeer Hussain | **Tech Stack:** Java 21, Spring Boot 3 (Spring Security 6 OAuth2 resource server in Phase 3), PostgreSQL 16, Docker Compose, GitHub Actions | **AI Agent:** Claude Code with Claude Opus 5.5 (claude-opus-5-5)

> **AI Usage Log (this document)**
> | Field | Value |
> |---|---|
> | Conceptual AI contribution | ~60% AI. Claude compiled sections 1-3 from the measured results (the student reviewed section 3.2's root-cause analysis and accepted it). Section 4's analysis, section 5 and the closing reflection are the student's own words, with small factual corrections he accepted, each noted in place. |
> | Tool / model | Claude (Anthropic), claude-opus-5-5, Claude Code-based agentic session |
> | Prompt summary | PA4-00: "Time for the final deliverable ... lets get started"; PA4-05: restructure to the released template. Full history: `PA4/.ai_logs/pa4-session-log.md`. |

## 1. Executive Summary & AI Telemetry Disclosure

**Service:** the Project Portal's Domain 2 service lends lab assets to courses and labs: laptops, IoT nodes, software license keys and cloud credit vouchers. It runs a ticket workflow: submit → approve or reject → allocate → return. Tickets and allocations are the primary resource; license keys are the sensitive field.

**AI tools across Phases 1-4:** all were Claude Code sessions with Claude Opus 5.5.
- **Phase 1:** spec and repository scaffolding.
- **Phase 2:** a functional-only build from one happy-path prompt.
- **Phase 3:** a secure-by-design prompt architecture (constraints C1-C9, outputs O1-O9, a service-context section), applied once to this repo and once to the peer's repo.
- **Phase 4:** the agent wrote the deployment, the DAST tooling, the fuzzer and the PoC tooling, and ran it all in GitHub Actions.

**Transformation:**
- **Phase 2 (naive):** passed its functional tests, but every one of the 15 manual exploit cases succeeded:
  - forged admin tokens accepted
  - another user's tickets read and deleted
  - a negative quantity turning 10 laptops into 15
  - 10 concurrent allocations granted from a stock of 3
  - plaintext license keys
  - a database open to the host with the default password
  - and 43 of 658 fuzzer requests crashing it with HTTP 500
- **Phase 3 (hardened):** blocked all 15 cases. It returned 0 server errors under fuzzing and has one low-risk header finding left.

**Mandatory AI contribution summary:**

| Across the semester | Share |
|---|---|
| Application, test and pipeline code | **100% AI-generated / 0% manual human code patches.** Every security fix was written by the agent from the student's prompts. The student wrote no Java. |
| Human security work | Domain and stack choice; PA2 triage (every finding, with written rationale); PA3 threat selection (T1-T3) and the prompt architecture; line-by-line review of the six security-critical PA3 files; manual re-tests; this report's conclusions |
| Documents | ~70-95% AI per document, stated in each file's header |

**Telemetry logs:**
- [`/.ai_logs/`](../.ai_logs/) (Phase 1)
- [`PA2/.ai_logs/`](../PA2/.ai_logs/)
- [`PA3/.ai_logs/`](../PA3/.ai_logs/) (including the measured-run agent log and the Track A/B indexes)
- [`PA4/.ai_logs/pa4-session-log.md`](.ai_logs/pa4-session-log.md)
- [`code_AI_history.md`](../code_AI_history.md)

## 2. Empirical Defect Density & Automated DAST Summary

### 2.1 Master Defect Density Comparison (SAST vs. DAST vs. Manual)

| Metric / Testing Layer | Phase 2 (Naive Build) | Phase 3 (Secure Build) | Delta (% Reduction) |
|---|---|---|---|
| Total Lines of Code (LOC), Java `src/main`, non-blank | 1,827 (30 files; SonarQube counted 1,433 ncloc) | 3,389 (49 files) | +85% (larger: security code added) |
| SAST True Positives (Semgrep CWEs) | 20: CWE-1357 ×18 (mutable action tags), CWE-78 ×1 (CI input injection), CWE-250 ×1 (container runs as root). 0 in the Java code. | 0 (`PA3/secure-codebase`; repo-wide re-scan: 1 known FP and 1 PA2-only finding) | 100% |
| Code Quality / Maintainability (SonarQube Smells) | 0 smells, 0 issues | 0 smells; 1 issue (java:S4502 CSRF disabled, triaged FP for a token-only API) | 0% (none to reduce) |
| DAST Automated Alerts (OWASP ZAP High/Med) | High 0; Medium 2 alert types / 17 instances (Buffer Overflow ×11, Format String ×6; both FP) | High 0; Medium 0 (all three secure scans) | 100% |
| API Fuzzer Unhandled Crashes (500 Errors) | 43 of 658 requests (plus ZAP: 4) | 0 of 658 requests (ZAP: 0) | 100% |
| Manually Verified Exploitable Flaws (PoCs) | 15 of 15 cases succeeded (2 Track A, 13 Track B) | 0 of 15 | 100% |

**Sources:**
- SAST: `PA2/sast-triage-report.md`, `PA3/measured-run/own-iter1/semgrep-*.txt`, CI run 46583356581.
- DAST and fuzzer: `PA4/dast-scan-results/`.
- PoCs: `PA4/exploit-validation-log.md`.

### 2.2 Automated DAST Scan Triage (OWASP ZAP & Fuzzer Breakdown)

| DAST Alert Severity / Category | Phase 2 Count | Phase 3 Count (no token / admin / faculty) | True Positives Confirmed | False Positives Filtered |
|---|---|---|---|---|
| High Risk (e.g., SQLi, Path Traversal) | 0 | 0 / 0 / 0 | n/a. ZAP's SQLi, path traversal and injection rules all passed on both builds. | n/a |
| Medium Risk | 2 types, 17 instances (Buffer Overflow 11, Format String 6) | 0 / 0 / 0 | 0 | 17: memory-safe Java with no format-string use. Both were triggered by the 500s below. |
| Low / Informational | Low: Server Error 500 ×4, X-Content-Type-Options missing ×5, CORP missing ×5. Info: 4xx ×47, cacheability ×10 | Low: CORP missing 1 / 5 / 5. Info: 4xx 53 / 55 / 52, cacheability 5 each | Phase 2: 500 errors (real), missing `nosniff` (real, low), missing CORP (real, low). Phase 3: missing CORP (real, low, still open) | The 4xx and cacheability items are informational. On Phase 3 the 4xx are the controls working (401/403/400/404). |
| Fuzzer Boundary Crashes (500 Errors) | 43 of 658 requests | 0 of 658 | 43: unhandled exceptions (NUL byte ×21, 10,000-char strings ×15, out-of-range decimals ×6, 1 MB body ×1) | none (each was replayed as a 500 with the exact request in `fuzz-results.json`) |

**Confirmed true positives:**
- **ZAP on Phase 2:** server errors on a NUL byte in a query filter (`departmentProgram=%00`, `courseId=%00`) and on over-long fields in `POST /api/v1/assets`. Both were turned into exploits (Track A, cases 1-2). The fuzzer then found the same crash class on 19 more parameters, plus out-of-range numbers in the voucher fields and a 1 MB body.
- **Missing `X-Content-Type-Options`** on Phase 2.
- **All of them dropped to zero in Phase 3:** every one of these inputs now returns 400 (`"Invalid request parameter"`, `"courseId must match ^[A-Za-z0-9_-]{1,50}$"`), and Spring Security adds `nosniff`.
- **What is left:** Phase 3 still has no `Cross-Origin-Resource-Policy` header. It is low risk for a JSON API called by non-browser clients, and the fix is one header line.

**Filtered false positives:**
- "Buffer Overflow" (30001) and "Format String Error" (30002) do not apply to a JVM service. ZAP infers them from a 500 after a long or `%n`-style payload. The real defect behind them is missing input validation, which is already counted above.
- ZAP raised no anti-CSRF alert. SonarQube's one CSRF issue on Phase 3 (java:S4502) is a false positive: the API is stateless, uses no cookies, and only accepts `Authorization: Bearer` tokens, so a browser cannot attach credentials cross-site.

**Fuzzer exceptions** (`PA4/dast/fuzz.py`, raw output in `dast-scan-results/fuzzer/`): 658 mutated requests per build, from 18 mutation types (negative, overflowing and zero numbers; wrong JSON types; 10,000-char strings; NUL bytes; SQL, path, format-string, CR/LF and HTML payloads; malformed, deeply nested and 1 MB bodies).

| Phase 2 crash class | Count | Where |
|---|---|---|
| NUL byte (`x\u0000y`, `%00`) | 21 | every text field of `POST`/`PUT /assets` and `POST /tickets`, plus query filters `departmentProgram`, `courseId`, `labId`, `q` |
| 10,000-character string | 15 | `name`, `departmentProgram`, `courseId`, `labId`, `licenseKey`, `requesterName`, `projectName`, `justification` |
| Out-of-range number (`9223372036854775808`, `1e308`) | 6 | `voucherBalance`, `items[].voucherAmount` |
| 1 MB request body | 1 | `POST /tickets` |

- **What Phase 3 does with them:** none of the 500 responses leaked a stack trace (Spring's default error body), but every one is an unhandled exception in the data layer. On Phase 3 all 658 requests got a deliberate answer: 400 ×451, 403/404/409 for access and state, 2xx for the valid ones.
- **Accepted without a crash, but no safer for it:** Phase 2 took negative quantities, amounts and stock values with 201. These don't crash anything; they are the business-logic flaw exploited in case 8.

**Method note:** for the Phase 3 scans and the fuzzer only, the per-caller rate limit (120/min, threat T1) was raised so the payloads reach the handlers. The limiter itself is tested at its real setting (exploit case 15: 83 of 200 burst requests got 429).

## 3. Hybrid Penetration Testing & Root-Cause Analysis

### 3.1 Scanner-Guided vs. Threat-Model-Guided Exploitation

Full reproductions: `PA4/exploit-validation-log.md`. Raw output: `PA4/exploits/results/exploit-run.txt`.

**Track A: scanner-guided (2 PoCs)**
- **Case 1, null byte → 500 (CWE-20/248).** ZAP's 500 alert gave the exact parameter and payload. Replaying `GET /api/v1/assets?departmentProgram=%00` with cURL showed that any client, with no credentials, can make the service throw unhandled database exceptions on two endpoints. Phase 3 returns 400 `Invalid request parameter`.
- **Case 2, over-long field → 500 (CWE-20).** ZAP's "Buffer Overflow" alert pointed at fields that are not memory buffers. Replaying `POST /api/v1/assets` with a 300-character `courseId` showed the real defect: no length check, so the insert fails in PostgreSQL. Phase 3 returns 400 with the field's allowed pattern.

**Track B: threat-model-guided (13 PoCs)**
- **BOLA / IDOR (CWE-639):** Bob read and deleted Alice's ticket (200/204). Phase 3 returns 404.
- **JWT signature and claim tampering (CWE-347, CWE-345):** three forged admin tokens (alg=none, an attacker-signed RS256 token with the issuer's `kid`, and a real token with a swapped payload) created assets on Phase 2 (201). Phase 2 also accepted all 14 invalid tokens from the course issuer. Phase 3 rejected all three forgeries with 401, and handled all 17 issuer test tokens correctly.
- **Business-logic abuse (domain-specific):**
  - a quantity of −5 raised stock from 10 to 15 (CWE-1284);
  - faculty self-approval, written into the audit trail as "IT Director" (CWE-862/290);
  - 10 concurrent allocations granted from a stock of 3 (CWE-362);
  - a rejected ticket leaves the asset RESERVED forever (CWE-841).
- **Data protection:**
  - license keys in API responses, in logs and in plaintext at rest (CWE-200/532/312);
  - IDs and stock levels leaked in error messages (CWE-209);
  - the database reachable from the host with `helpdesk/helpdesk` (CWE-798).
- **Abuse resistance:** CR/LF log forging (CWE-117), and request flooding with unbounded result sets (CWE-770).

All 13 succeeded on Phase 2 and were blocked on Phase 3. **None of them was reported by ZAP, the fuzzer, Semgrep or SonarQube:** every one of these requests returns a normal-looking 2xx to a tool that does not know who is allowed to do what.

### 3.2 Static vs. Dynamic Detection & Why the AI Agent Failed

**SAST vs. DAST blind spots:**

| Found by | What it caught |
|---|---|
| SAST (Semgrep, SonarQube) | Only supply-chain and container issues: mutable action tags, a CI input injection, a root container. Nothing in the Java code. |
| DAST (ZAP, fuzzer) | Missing input validation (500s), missing headers. |
| Manual review and penetration testing only | All eight logic and authorization flaws (M1-M8), the forged-token acceptance and the race condition. |

The flaws that matter most were invisible to both tool families. They are correct-looking code that answers 200 to the wrong user. SQL injection was not exploitable at any layer, because the agent used JPA Criteria with bound parameters.

**AI root-cause analysis (top 3), drafted from the PA2 code and session log:**
1. **No access control at all (M2 → cases 3-7).** The functional prompt described what each role does but asked for no authentication. The agent treated roles as data (a `requesterRole` field, a `reviewedBy` string in the request body) rather than as identity. It chose the shortest path to green tests: a reviewer is whoever the client says it is.
2. **Validation only where the spec gave an example (M1 → case 8; cases 1-2).** The agent added the checks the spec spelled out (allowed status transitions, enough stock to allocate) but put no bounds on quantities, amounts or string lengths. The missing length checks surfaced as 500s and the missing sign check as stock inflation.
3. **Single-user, sequential reasoning about shared state (M3/M5 → cases 9, 13).** Allocation is written as read stock → check → write, with no locking. Reject only changes the ticket status. The agent implemented each transition on its own path and did not reason about concurrent requests or about undoing another state's side effects.

## 4. Cross-Service Remediation & Swap Evaluation

**Swap results** (`PA3/cross_service_remediation_analysis.md`): the same prompt sections 3.1-3.3 were applied unchanged to this repo and to Arshdeep Dhillon's Domain 1 service (Gradle, Java 17), with a service-specific section 3.4 for each. Both runs finished in one iteration.

In the student's words (PA3 §4.1-4.3):

> "Both runs covered everything they targeted in a single iteration. My repo had 10 specific findings with locations, so the agent had clear targets and I could check each one. Semgrep found nothing in Arshdeep's repo, so the agent worked only from the general constraints. One rule ended up partial: faculty download access only works in tests, because the course data doesn't load in Docker Compose."

> "On Arshdeep's repo, the agent followed his repo's own agent rules over my prompt. It asked before committing, used his commit label and edited his AI logs. On mine, it rewrote 4 PA2 test assertions and edited the root README, which was outside the folder it was allowed to change. It also skipped the README line ranges the brief asks for."

> "Keeping 3.1–3.3 generic and putting the service details in 3.4 made the same prompt work on both repos. … Next time I'd tell the agent to ignore repo-local agent instructions, list every required deliverable and say whether old test assertions can be changed."

**Where the prompts generalized cleanly:**
- The asymmetric JWT rules (C1/C2): both repos handled all 17 issuer tokens correctly.
- Encryption of the sensitive field with an environment key (C6/C7).
- Input validation (C8).
- Rate limiting and paging (T1).

PA4 confirms that on this repo these controls hold under live attack.

**Where human intervention remained mandatory:**
- **Row-level rules that depend on domain data:** the peer's faculty download rule worked only in tests.
- **Agent scope:** test assertions changed, files edited outside the allowed folder, and the peer repo's own agent rules followed over the prompt.
- **Required deliverables the agent skipped:** README line ranges, added afterwards.

The student's PA4 reflection:

> "Comparing my repo to Arshdeep's showed me how much detail matters. On my repo the agent had a list of exact findings and where they were, and those fixes held up when we attacked them. On his repo Semgrep found nothing, so the agent only had the general rules to go on, and one of the rules ended up only partly working."

## 5. Architectural Recommendations for Autonomous DevSecOps

*Written by the student (verbatim, with one accuracy correction suggested by the AI and accepted by the student: "by reading the code and testing with" in Guardrail 2).*

**Guardrail 1: Always put the security requirements in the prompt.**
In Phase 2, I only asked the agent for working code, so it didn't add any security, and all 8 of the logic flaws could be exploited. In Phase 3, I told it exactly what to do: only accept RS256 tokens, check who owns each record, put limits on every input and lock rows during allocation. Those were the fixes that held up when we attacked them. I think every prompt should have a security section that says who's allowed to do what, what valid input looks like and how sensitive data gets stored. Otherwise the agent just takes the easiest route.

**Guardrail 2: The pipeline needs abuse-case tests, not just scanners.**
None of the scanners caught the serious problems. Semgrep, SonarQube and ZAP all missed things like one user reading another user's ticket, because the app just returns a normal 200 and the scanner doesn't know anything is wrong. I only found them by reading the code and testing with different users, fake tokens, negative numbers and requests sent at the same time. Tests like these should run in CI on every change and block the merge if they fail. A clean scan doesn't mean the code is secure.

**Guardrail 3: Limit what the agent can touch, and have a person check the important parts.**
In both of my measured runs, the agent did things it wasn't supposed to. It edited files outside its folder, changed some old tests, followed the rules in Arshdeep's repo instead of my prompt and skipped something the brief required. The agent should only be able to write to the folders it's given, it shouldn't change existing tests without someone approving it, and my prompt should always come before any instructions sitting in the repo. Anything to do with login, access control or encryption should also get a human review before it's merged, like I did with the six main security files in PA3.

---

### Student reflection (written by the student)

*Verbatim, with two factual corrections suggested by the AI and accepted by the student: "10 allocation requests sent at the same time all went through" and "and some server errors on bad input".*

Going into this project I assumed the AI would add basic security on its own, but it didn't. In Phase 2 I only asked for working code and passing tests, and that's all it did. The tests passed, but when we attacked it in PA4, all 8 of the logic flaws from my PA2 triage worked. Anyone could approve a ticket, the negative quantity turned 10 laptops into 15, and 10 allocation requests sent at the same time all went through from a stock of 3. In Phase 3, once I told the agent what security rules to follow, those same attacks were blocked. It was the same model both times, so most of the difference came from my prompt.

I was also surprised by how little the scanners found. Semgrep and SonarQube mostly flagged things in the pipeline and the Dockerfile, and ZAP only found a few missing headers and some server errors on bad input. They didn't catch any of the serious problems, like one user reading another user's ticket or a faculty member approving their own request. A scanner has no idea who's supposed to be allowed to do what, so I only found those by reading the code and testing with different users myself.

Comparing my repo to Arshdeep's showed me how much detail matters. On my repo the agent had a list of exact findings and where they were, and those fixes held up when we attacked them. On his repo Semgrep found nothing, so the agent only had the general rules to go on, and one of the rules ended up only partly working.

I also learned not to fully trust the agent's summary. In both runs it did things it wasn't supposed to, like editing files outside its folder, following the rules in Arshdeep's repo instead of mine, and changing some of the old tests. I only noticed because I went through the important files myself and re-ran the attacks. Overall, I think AI can help build secure code, but someone still has to give it clear security requirements and then check what it actually did.

### Limitations

- **API description:** the ZAP API definition was written by the agent from the controllers. It covers all 13 operations (8 paths) plus health.
- **Rate limit raised for scans:** the Phase 3 scans and the fuzzer ran with the rate limit raised.
- **Where it ran:** all runtime results come from GitHub-hosted runners on fresh databases with mock data. The race (case 9) is timing-dependent, but it reproduced in every run.
- **Peer repository:** it was assessed with Semgrep and the agent's report only, and was not attacked at runtime.

### Appendix: where everything is

| Item | Path |
|---|---|
| Side-by-side deployment | `PA4/deploy/` |
| PoC script and raw results | `PA4/exploits/` |
| ZAP tooling, OpenAPI, fuzzer | `PA4/dast/`, `.github/workflows/pa4-dast.yml` |
| ZAP and fuzzer raw reports + triage | `PA4/dast-scan-results/` |
| Exploit walk-throughs | `PA4/exploit-validation-log.md` |
| Demo runbook | `PA4/demo/DEMO-RUNBOOK.md` |
| JWT / authorization line ranges | `PA3/secure-codebase/README.md` |
