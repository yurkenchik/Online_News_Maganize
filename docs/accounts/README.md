# Accounts — Workspace

| Field | Value |
|---|---|
| **Status** | built — 2026-12-30 |
| **Feature code** | `ACC` |
| **Owning repo(s)** | `online-news-magazine` (this repo) |
| **Last updated at** | 2027-01-01 |

## What this capability is

The module that knows who a person is: signing up and in, staff accounts and roles, blocking, deleting an account. Every other module depends on it. The system-wide rules, glossary and module map are in [`../news-magazine/`](../news-magazine/README.md).

## Files

| File | Purpose |
|------|---------|
| `README.md` | Entry point: status, this file map, History |
| `CONTEXT.md` | Glossary of the Accounts terms |
| `BUSINESS_ANALYSIS.md` | Actors, use cases, business rules, scope |
| `REQUIREMENTS.md` | Accounts requirements (`ACC-BR-NN`, `ACC-FR-NN`), risks and re-validation ledger |
| `DECISIONS.md` | Decision log (`ACC-DEC-NN`) and open questions (`ACC-Q-NN`) |
| `BLOCKERS.md` | Blockers and accepted risks (`ACC-BTL-NN`) with owner and next step |
| `system-design.md` | How Accounts behaves: components, invariants, effects, events |
| `core-design.md` | The one-page version: the few concepts to know first |
| `happy-path.md` | The success scenarios, step by step |
| `ARCHITECTURE.md` | The code shape: aggregate, use-cases, ports, edge check, web pages |
| `implementation-plan.md` | The build order: one slice per requirement, with its state |
| `AS-BUILT.md` | How Accounts behaves today, with code citations |

## History

- 2027-01-01: `AS-BUILT.md` reconciled with the code again after the architecture corrections; framework upgraded to v0.3.1.
- 2026-12-30: all 15 slices built with their web pages; `AS-BUILT.md` added.
- 2026-12-30: architecture cut to what was agreed with the owner: no outbox, idempotency keys, rate limit or scheduler (NEWS-DEC-75, ACC-DEC-30).
- 2026-12-30: back to the Design room — architecture reviewed with the owner; daily deletion task, start script for the seeder (ACC-DEC-30, ACC-DEC-31).
- 2026-12-27: Testing room — architecture approved by the owner; build plan written, signing up (ACC-BR-01) built.
- 2026-12-27: Architecture room — password storage, sign-in token and edge check decided (ACC-DEC-27..29); design approved by the owner.
- 2026-12-26: Design room — system design, core and success scenarios drafted; month end, special characters, other devices and the deletion event decided (ACC-DEC-23..26).
- 2026-12-26: both review rounds passed by the owner on every requirement; Requirements gate passed.
- 2026-12-26: glossary, business analysis and risk register added.
- 2026-12-26: owner's review of the draft — no current password on a change, a person without roles, erasure on deletion, seeder re-run (ACC-DEC-19..22); ACC-BTL-03 accepted, ACC-BTL-04 logged.
- 2026-12-26: ACC-Q-01..03 answered — no unblocking (ACC-BR-07 retired), roles kept as they are when one is taken away (ACC-BR-11), password change at any time (ACC-BR-12).
- 2026-12-25: workspace created as a sibling of the system workspace (NEWS-DEC-06); requirements drafted from the owner's answers, ACC-Q-01..03 opened.
