# Static mock data

> **AI Usage Log / header:** JSON cannot hold comments, so the header for `academic-units.json` and `seed-assets.json` is recorded here.
> Tool: Claude (`claude-opus-5-5`) · Prompt: student prompt PA2-01 (`PA2/.ai_logs/pa2-session-log.md`) · AI Contribution: 100% AI generated / 0% human refactored · Human Modifications: none · Verification: loaded at startup in the docker compose smoke test · Human review: Azmeer Hussain, 2026-11-16 - reviewed, says the keys are fake demo strings, nothing wrong with it · Confidence: High
>
> **PA3 change (AI, `claude-opus-5-5`, student prompt PA3-01, `PA3/.ai_logs/pa3-session-log.md`):** `academic-units.json` gained `instructorSubs` on each course, `facultyAdvisorSubs` on each lab and a `sub` on the IT director. AI Contribution: 100% AI generated / 0% human refactored · Human Modifications: none · Verification: `AuthorizationTest`, `smoke-test.sh` · Human review: not reviewed line by line by the student (not a core auth/authorization/encryption file); verified by CI run 46583356581 (mvn -B verify 84/84, Compose smoke test 41/41) · Confidence: High

`academic-units.json` stands in for the external campus directory (departments, courses, labs, IT directors), as the course isolation rule requires. `seed-assets.json` is demo inventory that is loaded when `HELPDESK_SEED=true`. All license keys are fake demo strings.

### PA3: token subjects linked to courses and labs

The original file only had placeholder instructor names, which can't be matched to a token. PA3 adds the token `sub` of each linked faculty member, so the allocation visibility rule (a `faculty_instructor` only sees allocations for courses or labs they are linked to) can be enforced:

| sub | Role in the token | Courses | Labs |
|---|---|---|---|
| `alice` | `faculty_instructor` | CS763-F26 | LAB-SEC |
| `bob` | `faculty_instructor` | CS673-F26 | LAB-IOT |
| `carol` | `faculty_instructor` | none | LAB-SEC (co-advisor) |
| `it-director` | `admin` | all (admin sees everything) | all |

Roles always come from the token's `roles` claim. This file only links subs to courses and labs.

