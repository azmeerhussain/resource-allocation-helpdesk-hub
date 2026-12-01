# Manual verification evidence (student-run)

> **AI Usage Log:** The tests were run **by the student by hand** in a GitHub Codespace (`bash PA3/secure-codebase/manual-retest.sh`; the script was written by the Claude agent). The screenshot is the student's own capture. This README was written by the agent (100% AI).

| Date | File | Result |
|---|---|---|
| 2026-12-01 05:41Z | [`2026-12-01_manual-negative-retests.png`](2026-12-01_manual-negative-retests.png) | All 9 checks as expected: no token / forged `alg=none` / HS256 key confusion / expired token → **401**; bob reads alice's ticket → **404**; alice approves her own ticket → **403**; **PA2 attack** (quantity −5) → **400**; license keys stored as `v1:` ciphertext; no `.env`/`.pem`/`keys/` tracked by git |
