# PA4 DAST scan results (OWASP ZAP API scan)

> **AI Usage Log:** AI contribution ~100% (Claude, claude-opus-5-5, PA4 planning session, see `../.ai_logs/pa4-session-log.md`). The AI wrote the scan tooling (`../dast/`, `.github/workflows/pa4-dast.yml`), ran the scans in GitHub Actions, and drafted the triage below. Student review: pending.

## What was scanned

| Folder | Target | Credentials | URLs |
|---|---|---|---|
| `zap-naive/` | PA2 naive (`PA2/functional-codebase`), http://localhost:8081 | none (the service has no authentication) | 55 |
| `zap-secure-unauthenticated/` | PA3 secure (`PA3/secure-codebase`), http://localhost:8082 | none | 56 |
| `zap-secure-admin/` | PA3 secure | RS256 token from the mock issuer, role `admin` | 56 |
| `zap-secure-faculty/` | PA3 secure | RS256 token from the mock issuer, role `faculty_instructor` | 56 |

- **Run:** GitHub Actions run [47910985291](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/actions/runs/47910985291), commit `fab5d44`, 2026-12-07. The first run (47909671159, commit `8e71e06`) gave the same alerts for the three scans it had.
- **Scanner:** ZAP 2.17.1, `zap-api-scan.py` (passive and active rules for APIs). Image digest: `zap-*/zap-image-digest.txt`.
- **API definition:** `../dast/openapi.yaml`. Neither app ships springdoc, so the agent wrote it from the two controllers. Real asset and ticket IDs were filled in before each scan (`openapi-used.yaml` in each folder).
- **Deployment:** both variants ran side by side from the repository code with Docker Compose (`../deploy/`). `runtime/docker-ps.txt` shows the containers. `runtime/*.log` hold the application logs from the scans.
- **Files per scan:** `zap-report.html` (open in a browser), `.json`, `.md`, `.xml`, plus `zap-console.log`. Bearer tokens are masked in the CI log, and a check confirmed no token is in any file.

**One deviation, stated on purpose:** for the secure scans only, the per-caller rate limit (120 requests/minute, threat T1) was raised with `../dast/dast.override.yml`. Otherwise almost every active-scan request would get 429 and never reach the code being tested. The limiter itself is tested at its normal setting in the exploit run (E12: 83 of 200 burst requests got 429).

## Results

Counts are alert instances in `zap-report.json`. The console log counts some alerts more than once. Secure columns are unauthenticated / admin / faculty.

| Alert (ZAP rule) | Risk | Naive | Secure (any token) | Triage |
|---|---|---|---|---|
| Server Error response, 500 (100000) | Low | 4 | 0 | **True positive.** A null byte (`%00`) in a query filter, or an over-long field, reaches PostgreSQL and fails as an unhandled 500. Missing input validation, CWE-20 (with CWE-209 risk). Secure rejects these with 400 (`@Pattern`/`@Size` on every field). |
| Buffer Overflow (30001) | Medium | 11 | 0 | **False positive as stated.** Java is memory-safe, so there is no buffer overflow. ZAP flags it because a 60+ character value caused a 500 (the column is too short and the length is not checked). The real issue is the same missing length validation as above. |
| Format String Error (30002) | Medium | 6 | 0 | **False positive.** Payloads such as `ZAP%x%x...` are stored as data and never used as a format string. The flag comes from the same 500 and 201 responses. |
| X-Content-Type-Options missing (10021) | Low | 5 | 0 | **True positive, low.** Naive sends no security headers. Secure gets `nosniff` and the other default headers from Spring Security. |
| Cross-Origin-Resource-Policy missing (90004) | Low | 5 | 1 / 5 / 5 | **True positive, low, still open in secure.** Neither variant sets CORP. The API returns JSON to non-browser clients, so the impact is small. Fix: add `Cross-Origin-Resource-Policy: same-origin` in the security headers config. Recorded as residual risk. |
| Client Error response, 4xx (100000) | Info | 47 | 53 / 55 / 52 | **Expected.** Secure without a token: every request got 401. With tokens: mostly 403 from the role table and deny-by-default (e.g. admin cannot submit tickets, cloud-metadata paths), 400 from validation, 404 from row-level checks. |
| Storable / Non-storable content (10049) | Info | 10 | 5 each | Informational, no action needed. |

**Totals:** naive has 0 FAIL and 5 WARN alert types (116 rules passed). Each secure scan has 0 FAIL and 1 WARN alert type (119 rules passed).

## What the scans did not find

ZAP found none of the authorization flaws, logic flaws or the race condition that the manual tests exploited on the naive app:
- no authentication
- BOLA
- self-approval
- negative quantity
- lost-update race
- license key exposure
- default database password

It checks responses for known patterns, but it has no idea which user should be allowed to do what. Those were confirmed by the manual PoCs in `../exploit-validation-log.md` (12 attack groups, all exploited on naive and all blocked on secure).

## API boundary fuzzer (`fuzzer/`)

- **Tool:** `../dast/fuzz.py`, written by the AI using only the Python standard library.
- **Run:** GitHub Actions run [47938723963](https://github.com/azmeerhussain/resource-allocation-helpdesk-hub/actions/runs/47938723963), commit `64553a0`, against fresh copies of both builds after the ZAP scans.
- **ZAP in that run:** naive and two of the secure scans gave the same alerts as above. The secure admin-token scan did not start (ZAP daemon timeout), so the ZAP reports in this folder stay from run 47910985291.
- **What it sends:** 658 requests per build. For every JSON field of every write endpoint and every query filter, it sends:
  - negative, overflowing and zero numbers
  - wrong JSON types
  - 10,000-character strings
  - NUL bytes
  - SQL, path, format-string, CR/LF and HTML payloads
  - malformed, deeply nested and 1 MB bodies

| Build | Requests | Status codes | Unhandled 5xx |
|---|---|---|---|
| naive | 658 | 200 ×162, 201 ×164, 400 ×286, 404 ×2, 409 ×1, **500 ×43** | **43** |
| secure (admin + faculty tokens) | 658 | 200 ×94, 201 ×107, 400 ×451, 403 ×2, 404 ×2, 409 ×2 | **0** |

**Naive crash classes** (`fuzzer/fuzz-naive/fuzz-results.json` has each request):

| Crash class | Count | Status |
|---|---|---|
| NUL byte | 21 | true positive |
| 10,000-character strings | 15 | true positive |
| out-of-range decimals in voucher fields | 6 | true positive |
| 1 MB body | 1 | true positive |

None of the 500 responses included a stack trace.
