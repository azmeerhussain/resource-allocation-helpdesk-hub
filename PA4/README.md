# Project Assignment 4: DAST, penetration testing and synthesis

> **AI Usage Log:** index written by Claude (claude-opus-5-5), ~100% AI. See `.ai_logs/pa4-session-log.md`.

| Deliverable | Where |
|---|---|
| dast-scan-results/ (raw ZAP reports for both variants + Readme.md) | [`dast-scan-results/`](dast-scan-results/) |
| exploit-validation-log.md | [`exploit-validation-log.md`](exploit-validation-log.md) |
| Final-report.md | [`Final-report.md`](Final-report.md) |
| Live demonstration | recording (13:28): [Google Drive](https://drive.google.com/file/d/1YzH2mtM4RGl-dNP7IYXBpcOnr8ImmO5y/view?usp=drive_link); runbook [`demo/DEMO-RUNBOOK.md`](demo/DEMO-RUNBOOK.md); slides: Claude Slides deck (shared in the Blackboard submission) |
| Tooling | [`deploy/`](deploy/) (both stacks side by side), [`exploits/`](exploits/) (PoC script + raw results), [`dast/`](dast/) (OpenAPI + ZAP runner), `.github/workflows/pa4-dast.yml` |
| AI log | [`.ai_logs/pa4-session-log.md`](.ai_logs/pa4-session-log.md) |

Reproduce everything: `bash PA4/deploy/up-both.sh && bash PA4/exploits/pa4-exploits.sh`, or run the "PA4 DAST and exploit validation" workflow.
