# Peer measured run: scan results (run by the student in a GitHub Codespace on the fork)

> AI Usage Log: summary transcribed by the Claude planning agent (`claude-opus-5-5`) from the student's terminal screenshots. The scans were run by the student, using the same `scripts/sast-scan.sh` and rulesets (p/java, p/secrets, p/dockerfile, p/security-audit, p/owasp-top-ten) as the own-repo scans.

Fork: https://github.com/azmeerhussain/projectportal · branch `pa3-peer` · peer PA2 tag `a2-release` (`dd86c14`) · `pa3-measured` → `fce11ca`

| When | Target | Files | Rules run | Findings |
|---|---|---|---|---|
| Before (a2-release) | `functional-codebase/` | 43 | 163 | **0** |
| Before (a2-release) | whole repo | 100 | 164 | **0** (2 parse errors) |
| After (pa3-measured) | `secure-codebase/` | 74 | 164 | **0** |
| After (pa3-measured) | whole repo | 174 | 164 | **0** (2 parse errors) |

Docker build check on `a2-release` (before the run): `functional-codebase` compose stack up, database `healthy`, app serving on 8080.

Notes:
- The fork had inherited a `pa3-measured` tag from the peer's own repository (peer's PA3 work, `f1368a8`). It was deleted **on the fork only** and recreated on `fce11ca`.
- `/export` saved the transcript inside `secure-codebase/`, so it was included in the agent-output commit. It was checked for secrets (none) and removed in a separate commit after the tag (`d40a562`, `HUMAN:`). The transcript is kept here as `transcript.txt`.
