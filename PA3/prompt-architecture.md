# PA3 PROMPT ARCHITECTURE (prompt-architecture.md)

- **Student Name:** Azmeer Hussain
- **Assigned Domain Module:** Domain 2: Resource Allocation & Help Desk Hub
- **Core Technology Stack:** Java 21 / Spring Boot 3.3 / Spring Data JPA / PostgreSQL 16 / Maven / Docker Compose
- **Own Repository URL:** https://github.com/azmeerhussain/resource-allocation-helpdesk-hub
- **Peer Repository URL (your fork or copy, where pa3-measured is tagged):** _TBD (fork of https://github.com/arshdeepdhillon/projectportal)_
- **Peer Domain Module and Stack:** Domain 1: Project Artifact & Repository Indexer, Java / Spring Boot / Gradle

*Use these headings and metadata fields as given. The prompt content in Section 3 is your own.*

---

## AI DELIVERABLE METADATA BLOCK

- **Conceptual AI Contribution to this document:** _TBD at submission_. Section 3 prompt text is written by the student. The AI agent (Claude, `claude-opus-5-5`) set up the template, prefilled the factual tables (2.1 from `PA2/sast-triage-report.md`) and reviewed the prompts against the PA3 requirements.
- **Summary of design-aid prompts:** _TBD_
- **Chat share link(s) or appendix path in ./.ai_logs/:** [`PA3/.ai_logs/pa3-session-log.md`](.ai_logs/pa3-session-log.md)

---

## SECTION 1: ENGINE AND RUN METADATA

### 1.1 Engine and Model

| Field | Value |
|---|---|
| Agent tool and version | _TBD_ |
| Engine / provider | _TBD_ |
| Model string | _TBD_ |
| Operational mode | _TBD_ |
| Hyperparameters changed from PA1 Agent_environment.md | _TBD_ |

### 1.2 Test/Production Generation Order

**Order used:** _TBD_ · **Brief reason:** _TBD_

### 1.3 Iteration Count (measured run, maximum 2 per repository)

| Repository | Starting tag | Iterations used | Ending tag | Build result at pa3-measured |
|---|---|---|---|---|
| Own | project-assignment-2 | _TBD_ | pa3-measured | _TBD_ |
| Peer | a2-release | _TBD_ | pa3-measured | _TBD_ |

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
| (1) RS256 or ES256 verification with algorithm allowlist (reject "none" and HS256) | _TBD_ |
| (2) exp, iss, and aud claim validation | _TBD_ |
| (3) Row-level authorization on the primary resource | _TBD_ |
| (4) Application-layer encryption of the sensitive field, key from environment variable, never committed | _TBD_ |
| (5) Input validation on all write endpoints | _TBD_ |
| Remediation of each CWE in 2.1 | _TBD_ |
| Mitigation of each threat in 2.2 | _TBD_ |

```
[STUDENT PROMPT TEXT HERE]
```

### 3.3 Output and Verification Constraints

```
[STUDENT PROMPT TEXT HERE]
```

### 3.4 Service-Context Section (the only labeled section that changes per repository)

#### 3.4.a Own repository

```
[STUDENT SERVICE-CONTEXT TEXT HERE]
```

#### 3.4.b Peer repository

```
[STUDENT SERVICE-CONTEXT TEXT HERE]
```

### 3.5 Iteration 2 Input (if used)

| Repository | Scan output added (tool, file or excerpt location) |
|---|---|
| Own | _TBD_ |
| Peer | _TBD_ |

---

## SECTION 4: MEASURED RUN LOG

| Date | Repository | Iteration | Agent stop reason | Scan tool(s) | Findings before / after | Notes |
|---|---|---|---|---|---|---|
| _TBD_ | Own | 1 | | Semgrep, SonarQube, Trivy | | |
| _TBD_ | Peer | 1 | | Semgrep | | |

---

## SECTION 5: POST-MEASURED HARDENING (OWN REPOSITORY ONLY)

| Commit tag | Change | Reason |
|---|---|---|
| _TBD_ | | |
