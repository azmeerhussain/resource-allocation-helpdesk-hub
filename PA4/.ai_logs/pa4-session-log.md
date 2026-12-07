# PA4 session log (manual log, AI planning and tooling session)

AI Usage Log: Claude (Anthropic), model claude-opus-5-5, Claude Code-based agentic session in a cloud workspace,
with the student's project folder attached. This file is the PA4 prompt history with a summary of each output,
kept by the agent as the work happens (the PA2/PA3 manual-log format). Student prompts are quoted verbatim.

| ID | Date | Student prompt (verbatim) | What the AI did (summary) |
|---|---|---|---|
| PA4-00 | 2026-12-07 | "Time for the final deliverable. take a look in the folder for any updated instructions and lets get started." | Read the updated CS763_ProjectDescription.docx (PA4 section) and ReadMe.txt from the student's folder. No PA4 templates were present. Listed the PA4 deliverables (dast-scan-results/ with Readme.md, exploit-validation-log.md, Final-report.md, 10-minute live demo) and proposed a technical-first plan: side-by-side deployment, exploit PoC script, ZAP scans in CI, demo runbook, then write-ups. |
| PA4-01 | 2026-12-07 | (same prompt; plan sent to the student) | Wrote PA4/deploy (compose overrides moving naive to :8081 and secure to :8082, up/down scripts; no change to either codebase), PA4/exploits/pa4-exploits.sh (12 PoC groups E1-E12 run against both targets), PA4/dast/openapi.yaml (hand-written from the controllers, neither variant ships springdoc), PA4/dast/run-zap.sh, PA4/dast/dast.override.yml (rate limit raised for the ZAP scan of the secure target only) and .github/workflows/pa4-dast.yml (runs everything in GitHub Actions, because the agent sandbox cannot pull container images and the student's PC cannot run Docker). |
