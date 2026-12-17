> **Status:** living register · **Feature:** NEWS · **Fragment:** BLOCKERS.
> **Created:** 2026-12-17 · **Last updated at:** 2026-12-17 · **Last updated by:** yurkenchik

# Online News Magazine — Blockers, Risks, Open Questions

> Living register. Every item has an owner and either a mitigation or an explicit **PARKED** marker with the trigger that un-parks it. IDs are never reused, and an entry is resolved in place, never deleted (NEWS-DEC-50). The bottleneck IDs are the ones `REQUIREMENTS.md` §4 lists against the requirements, and the open questions are the ones `DECISIONS.md` §2 records with their full text; this file adds who owns each one and what happens next.

## 1. Blockers (gate design, build, or go-live)

None open on 2026-12-17: nothing stops the Design room from starting. OWNER-STATED 2026-12-17 (Requirements gate passed).

## 2. Risks

OWNER-STATED 2026-12-16..17 — logged during the Feasibility round and the narration check; reviewed by the owner 2026-12-17 (NEWS-DEC-57).

| ID | Risk | Likelihood · impact | Mitigation / next step | Owner | Status | Provenance |
|----|------|---------------------|------------------------|-------|--------|------------|
| NEWS-BTL-01 | **Editor capacity:** the 48-hour decision (NEWS-BR-22), the lone-Editor and no-Editor cases (NEWS-BR-03) and review after publication all depend on how many Editors are active; with few Editors, missed deadlines pile up | high · medium | The clock pauses with no active Editor (NEWS-DEC-43); a lone Editor can still publish (NEWS-BR-03); keeping work moving when the Editor count drops is designed in the Design room (PARK-001), random assignment to one Editor later (PARK-005); sanctions in the Editorial run (NEWS-Q-17) | yurkenchik | closed 2026-12-17 — the owner judged it not a real risk (NEWS-DEC-57); row kept | OWNER-STATED |
| NEWS-BTL-02 | **User profile is a hub:** Engagement, Personalisation and Notifications depend on it (NEWS-DEC-45); a change there reaches three modules | medium · medium | The dependency map is checked on every build (NEWS-FR-03); how modules communicate is settled in the Design room (PARK-003) | yurkenchik | closed 2026-12-17 — the owner judged it not a real risk (NEWS-DEC-57); row kept | OWNER-STATED |
| NEWS-BTL-03 | **A blocked person can still read from another browser or device:** once signed out, a person is recognised only by their browser | medium · low | Accepted limit (NEWS-DEC-55); the owner resolves it in the Accounts run, when sign-up is analysed; how the browser is recognised is designed in the Design room (PARK-008) | yurkenchik | open — to be resolved in the Accounts run, with sign-up (NEWS-DEC-57) | OWNER-STATED |

## 3. Open questions

OWNER-STATED — each deferred by the owner, with the run where it returns.

| ID | Question | Asked of | Recommendation | Owner | Status |
|----|----------|----------|----------------|-------|--------|
| NEWS-Q-15 | Is the Corporate owner's work (members within a limit) a Subscriptions rule, or does it span modules? | owner | Decide it in the later run that takes the Corporate client; the draft rule is kept in `BUSINESS_ANALYSIS.md` §6 | yurkenchik | deferred (yurkenchik, 2026-12-17) — to a later run |
| NEWS-Q-16 | What happens when an article published without review is not reviewed within 48 hours of a second Editor existing? | owner | Set a policy before the Editorial run closes; the miss is already recorded (NEWS-FR-04) | yurkenchik | deferred (yurkenchik, 2026-12-16) — set later |
| NEWS-Q-17 | What are the sanctions for an Editor who misses the 48-hour decision, and who is responsible? | owner | The narration suggests a sanction limit, after which an Administrator decides whether the Editor stays; settle it in the Editorial run | yurkenchik | deferred (yurkenchik, 2026-12-16) — to the Editorial run |
| NEWS-Q-18 | Do the 48 hours restart when a returned article is resubmitted? | owner | Settle it in the Editorial run | yurkenchik | deferred (yurkenchik, 2026-12-16) — to the Editorial run |
