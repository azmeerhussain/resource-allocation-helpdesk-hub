# PHASE 3 SECURITY REMEDIATION & AI TELEMETRY LOG

- **Student Name:** Azmeer Hussain
- **Track A (Own Service):** Domain 2: Resource Allocation & Help Desk Hub | Java 21 / Spring Boot 3.5 / PostgreSQL 16
- **Track B (Swapped Service):** Domain 1: Project Artifact & Repository Indexer (peer: Arshdeep Dhillon) | Java 17 / Spring Boot 3.3 / Gradle / PostgreSQL 16
- **AI Tools / Models Used (if changed from Phase 2):** Measured runs: Claude Code CLI v2.1.333 in GitHub Codespaces, model `claude-opus-5-5` (Opus 5.5), auto mode, effort medium. Planning, post-measured hardening and documentation: the same Claude agentic session as Phase 2 (`claude-opus-5-5`).
- **Telemetry Log Files / Links:** [`/PA3/.ai_logs/phase3_trackA.md`](phase3_trackA.md) | [`/PA3/.ai_logs/phase3_trackB.md`](phase3_trackB.md)

> **AI Deliverable Metadata Block:** Header and telemetry links filled by the Claude agent (factual). Sections 1 and 2 are written by the student (re-test evidence: `PA3/evidence/`). Conceptual AI contribution: **~10% AI** (header and telemetry links); the reflection text and test log are the student's.

---

## 1. Defensive Architecture & Crypto Verification (How the Fixes Work)

*Briefly explain how your AI agent implemented your new security controls (asymmetric JWT signature verification, row-level BOLA checks, and input sanitization/database locks). Confirm how you manually verified that no hardcoded keys or weak algorithms were left behind.*

The agent added Spring Security so the API only accepts RS256 tokens from the mock issuer with a known key ID, and it ignores any key the token tries to bring with it. Each route is limited to the right role, and TicketService compares the caller's sub to the ticket owner, so other users get a 404. Quantities and amounts must be above zero, and allocate() locks the rows before checking stock. License keys are encrypted with AES-256-GCM using a key from an environment variable. To confirm nothing weak was left, I checked that no keys or .env files are in git, that the keys in the database are ciphertext, and that alg=none and HS256 tokens are rejected.

## 2. Manual Security Verification & Negative Testing Log

*Log the manual exploit re-tests (e.g., forged JWTs, cross-user BOLA attempts) and SAST re-scans you ran by hand to prove your Phase 2 CWEs are closed.*

I re-ran the attacks myself against the running stack, instead of relying on the agent's report. All 9 checks passed, including the PA2 negative quantity attack, which now returns a 400. The CI re-scan came back clean apart from one SonarQube false positive.

| Date | Target Endpoint / CWE | Negative Test / Re-Scan Method | Verified Outcome |
|---|---|---|---|
| 2026-12-01 | All routes / CWE-306 | Request with no token | 401 |
| 2026-12-01 | All routes / CWE-347 | Forged alg=none token | 401 |
| 2026-12-01 | All routes / CWE-347 | HS256 key-confusion token | 401 |
| 2026-12-01 | All routes / CWE-613 | Expired token | 401 |
| 2026-12-01 | GET /tickets/{id} / CWE-639 | bob reads alice's ticket | 404 |
| 2026-12-01 | PUT /tickets/{id} / CWE-862 (M2) | alice approves her own ticket | 403 |
| 2026-12-01 | POST /tickets / CWE-1284 (M1) | PA2 attack with quantity -5 | 400 |
| 2026-12-01 | Database / CWE-311 (sensitive field) | Checked the license key column | Stored as v1: ciphertext |
| 2026-12-01 | Repository / CWE-798 (M8) | Checked git for .env, .pem and keys/ | None committed |
| 2026-12-01 | PA3/secure-codebase | CI re-scan (run 46583356581): Semgrep, SonarQube, Trivy | Semgrep 0, SonarQube 1 false positive (CSRF off on a token-only API), Trivy reduced after the Spring Boot upgrade |
