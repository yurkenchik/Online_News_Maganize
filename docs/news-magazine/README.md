# Online News Magazine — System Workspace

| Field | Value |
|---|---|
| **Status** | being built: Accounts done — 2026-12-30 |
| **Feature code** | `NEWS` |
| **Owning repo(s)** | `online-news-magazine` (this repo) |
| **Last updated at** | 2027-01-01 |

## What this capability is

A web application that works like a modern online newspaper: readers get news articles, analysis, topical sections and an archive, with a personalised feed, subscriptions, comments and notifications; an administrator manages the content and settings. Built as coursework variant 10 (`BUSINESS_ANALYSIS.md` §0.1), with simulated business intent.

This is the **system-scope** workspace: the module map, shared actors, cross-module rules and scope. Each business module — News feed, Content personalisation, User profile, Notifications, Subscription system — gets its own sibling workspace under `docs/` once its analysis starts (NEWS-DEC-06).

**→ New here?** Read in this order: `CONTEXT.md` → `BUSINESS_ANALYSIS.md` → `REQUIREMENTS.md` → `DECISIONS.md` → `BLOCKERS.md`.

## Files

| File | Purpose |
|------|---------|
| `README.md` | Entry point: status, this file map, History |
| `CONTEXT.md` | Glossary — terms used strictly across every fragment |
| `BUSINESS_ANALYSIS.md` | Source assignment, module split, actors, use cases, business rules, scope |
| `REQUIREMENTS.md` | System-scope requirements (`NEWS-BR-NN`, `NEWS-FR-NN`) and their re-validation ledger |
| `DECISIONS.md` | Decision log (`NEWS-DEC-NN`) and open questions (`NEWS-Q-NN`) |
| `BLOCKERS.md` | Blockers, risks (`NEWS-BTL-NN`) and open questions, each with its owner and next step |
| `system-design.md` | The owner's system design: components, boundaries, flows, cross-cutting conventions (Design room) |
| `core-design.md` | The design in one page: TL;DR, why this shape, key concepts, impact |
| `happy-path.md` | The end-to-end success scenarios of the first usable version, the E2E test skeletons |
| `ARCHITECTURE.md` | Context map, per-context design inventory, composition root, cross-cutting placement (Architecture room) |
| `implementation-plan.md` | The order in which the modules are built |
| `AS-BUILT.md` | How the shared parts behave today |

## History

- 2027-01-01: `AS-BUILT.md` reconciled with the code; every claim now points at a line.
- 2026-12-30: `implementation-plan.md` added: the order in which the modules are built.
- 2026-12-30: Accounts built (`feature/accounts`); `AS-BUILT.md` added for the shared parts.
- 2026-12-30: `ARCHITECTURE.md` and the `platform` skeleton cut to match (NEWS-DEC-75).
- 2026-12-30: shared technical parts reduced to basic logging and in-process events, no general scheduler (NEWS-DEC-75, NEWS-DEC-76).
- 2026-12-27: web pages, database access and the build order of `platform` decided (NEWS-DEC-72..74); `ARCHITECTURE.md` brought in line with Accounts.
- 2026-12-26: finishing by 2026-12-30 — every module thin, two combined runs after Accounts (NEWS-DEC-70).
- 2026-12-26: `accounts.deleted` added to the system design (NEWS-DEC-71).
- 2026-12-26: Accounts workspace opened (`docs/accounts/`, `feature/accounts`); NEWS-BR-13 and UC-02 reworded to creating staff accounts (NEWS-DEC-58), NEWS-BTL-03 accepted, decision index completed to NEWS-DEC-69.
- 2026-12-20: Architecture room opened (`infra/system-architecture`); per-request check at the edge, schema/collections per module, outbox and dispatcher, status history, a `platform` context for shared mechanisms (NEWS-DEC-62..66; settles PARK-012..014 from `analysis/system-scope`).
- 2026-12-19: Design gate passed with the owner's design-authorship attestation; core-design.md and happy-path.md added.
- 2026-12-19: common consistency rule — outbox, retries up to 24 hours, idempotent receivers, sagas with undo steps (NEWS-DEC-61); outbox storage carried forward (PARK-014).
- 2026-12-19: validation corrections accepted — Notifications alone sends staff alerts on Editorial's demand; email/push failure story; modules talk by queries and events, Accounts raises `accounts.created` (NEWS-DEC-60, revises Q-D7).
- 2026-12-19: each module owns its data in both stores; S3 bucket private, reached only through the server; the "article published" event's payload.
- 2026-12-19: seams under test (§6) and one flag per module with retained data while off (§2); Subscriptions and Advertising start off.
- 2026-12-19: a failed health check raises a CloudWatch alarm, locally a logged error (Q-D15).
- 2026-12-19: failure stories for PostgreSQL, MongoDB and S3; hourly health check per component and external service; Visitor reading during an outage left to database distribution (PARK-013).
- 2026-12-18: User profile invariants I-13..I-16 confirmed (Q-D14).
- 2026-12-18: §4 invariants I-1..I-12 recorded with their guardians; each content module guards I-8 itself; User profile invariants I-13..I-16 proposed (Q-D14).
- 2026-12-18: responsibilities of the seven remaining modules copied from the confirmed module map (Q-D13 resolved).
- 2026-12-18: module behaviours — Subscriptions state machine with scheduled plan end, Notifications scheduled digests, Personalisation recommendations computed ahead on a schedule.
- 2026-12-18: DDD modular monolith combined with request/response, events, async, state machines and scheduling as one picture (NEWS-DEC-59).
- 2026-12-18: events raised only after saving; a failing receiver leaves the action standing and is logged in full for replay (PARK-003 settled).
- 2026-12-18: a long-lived "blocked" mark in the browser keeps the block screen after the token is gone (PARK-008 settled).
- 2026-12-18: a failure inside a request stops the chain and is carried to the response (PARK-003, part); PARK-002 dropped as obsolete.
- 2026-12-18: Editor count dropping to 1 or 0 needs no design beyond BR-03 and BR-22, because the count is read at the moment of each decision (PARK-001 settled).
- 2026-12-18: System Administrators come from a seed script, never from the app (PARK-006 settled).
- 2026-12-18: an account is active or blocked, nothing else; the token lives 24 hours.
- 2026-12-18: status and roles read from Accounts on every request, never trusted from the token (Q-D10); where the check sits carried forward to Architecture (PARK-012).
- 2026-12-18: the JWT carries identity, account status and roles; email and password sign-in; every person has a User profile whatever their roles (PARK-011).
- 2026-12-18: signing in uses one JWT, no refresh token; per-request block and role check proposed (Q-D8).
- 2026-12-18: Accounts is a neutral provider that is only read, never announces changes (Q-D7); PARK-004 dropped.
- 2026-12-18: design answers — request ID and idempotency key both kept, CloudWatch-readable JSON logs, reviews in MongoDB, scheduled jobs for windows (no retention rules), no Reader-to-staff promotion in the first version.
- 2026-12-18: design answers — `/v{N}/{module}/` addressing with resource paths, plain header names, status codes by outcome, idempotency keys reused across retries and kept 24 hours, blocks in PostgreSQL.
- 2026-12-18: design answers — staff accounts created only by an Administrator (NEWS-DEC-58, PARK-010); rate limit per client; documents in AWS S3 with LocalStack locally; in-process events.
- 2026-12-18: Design room started — `system-design.md` drafted from the owner's answers: one HTTP(S) server, PostgreSQL + MongoDB, idempotency keys, global rate limit, JSON/camelCase contracts, `/{module}/v{N}/` addressing, schedulers, partial events, error messages, logging; Accounts design begun; open points Q-D1..D6.
- 2026-12-17: owner's risk review — NEWS-BTL-01 and NEWS-BTL-02 closed as not real risks, NEWS-BTL-03 to the Accounts run with sign-up (NEWS-DEC-57).
- 2026-12-17: Requirements gate passed; documentation pass fixes — `BLOCKERS.md` created (NEWS-BTL-01..03, NEWS-Q-15..18 with owners and next steps), a Given / When / Then per use case in `BUSINESS_ANALYSIS.md` §3, provenance on §2 sections.
- 2026-12-17: owner confirmed NEWS-DEC-56 and re-confirmed both rounds of every requirement; Re-validation lines recorded again.
- 2026-12-17: `REQUIREMENTS.md` reshaped for the gate's parser — Acceptance lines name their cases, §3 indexes the decisions, NEWS-BR-08 and NEWS-BR-10 cut (NEWS-DEC-56); every requirement's rounds to be recorded again.
- 2026-12-17: blocking refined — a blocked person sees only the reason, also signed out in the same browser (NEWS-DEC-55, NEWS-BR-11 re-confirmed); other browsers logged as NEWS-BTL-03; support form good-to-have (PARK-009).
- 2026-12-17: owner's narration checked against the requirements — Visitors see ads, staff never do (NEWS-DEC-51, BRU-17, NEWS-BR-21 re-confirmed); NEWS-Q-15 and NEWS-BR-10 deferred to a later run (NEWS-DEC-52); Administrator people page and violation system good-to-have (NEWS-DEC-53, PARK-007); option B, ratings and build order kept (NEWS-DEC-54).
- 2026-12-16: NEWS-Q-17 (sanctions) deferred to the Editorial run; NEWS-Q-16 and NEWS-Q-18 deferrals dated.
- 2026-12-16: Round 2 (Feasibility) passed on every requirement except NEWS-BR-10 — Administrator levels (NEWS-DEC-47, new NEWS-BR-23), total blocking (NEWS-DEC-48), staff-only review mark (NEWS-DEC-49), bottleneck register NEWS-BTL-01..02 (NEWS-DEC-50); managing System Administrators parked for Design (PARK-006).
- 2026-12-16: first usable version unchanged; after it, modules follow their dependencies, Subscriptions and Advertising last (NEWS-DEC-46); sign-in details stay with Accounts.
- 2026-12-16: User profile owns every per-Reader setting (NEWS-DEC-45, supersedes NEWS-DEC-20 and NEWS-DEC-28); Personalisation and Notifications read the Reader's choices from it.
- 2026-12-16: Round 2 (Feasibility) started — no gradation before Subscriptions (NEWS-DEC-42), 48-hour clock paused with no active Editor (NEWS-DEC-43), NEWS-FR-01 checked mechanically and by review (NEWS-DEC-44); NEWS-Q-18 deferred to Editorial; random Editor assignment parked (PARK-005).
- 2026-12-16: Round 1 (Value) passed on NEWS-BR-13..21 and NEWS-FR-01..05 — the profile's purpose set (NEWS-DEC-39), NEWS-FR-02 kept apart from NEWS-FR-03 (NEWS-DEC-40), no exclusive articles before Subscriptions (NEWS-DEC-41, BRU-13). Round 1 done except NEWS-BR-10 (NEWS-Q-15).
- 2026-12-16: with no active Editor, the Author is told as well as the Administrator (NEWS-DEC-38); NEWS-BR-03 Round 1 re-confirmed.
- 2026-12-16: Round 1 (Value) passed on NEWS-BR-01..07, 09, 11, 12 — outcomes measured over a demo-scenario run (NEWS-DEC-35), post-publication review within 48 hours (NEWS-DEC-36), new NEWS-BR-22: an Editor decides within 48 hours (NEWS-DEC-37, BRU-12). Opened NEWS-Q-16, NEWS-Q-17.
- 2026-12-16: Round 1 (Value) on NEWS-BR-01..12 started — NEWS-BR-08 merged into NEWS-BR-09 (NEWS-DEC-34), duplicate check trimmed from NEWS-BR-11, NEWS-BR-10 held for the next iteration (NEWS-Q-15).
- 2026-12-16: requirements reshaped as the project's backbone: NEWS-BR-06 outcome made a compliance check, one backbone requirement per module (NEWS-BR-13..21), system use cases listed, no system-scope NFRs.
- 2026-12-16: drafted system-scope requirements: NEWS-BR-01..12 from the cross-module rules and the first usable version, NEWS-FR-01..05 from the module map; re-validation not started.
- 2026-12-16: iteration round 6 closed — Accounts depends on nothing, M1/M7 boundary and dependency map confirmed, first usable version Accounts → Editorial → News feed (NEWS-DEC-31..33). Accounts-as-publisher parked for Design (PARK-004).
- 2026-12-16: iteration round 6 — Accounts is the foundation of every module; views belong to the News feed (NEWS-DEC-29..30); draft dependency map added.
- 2026-12-16: iteration round 5 — added Editorial, Accounts and Advertising modules; favourite authors owned by Personalisation (NEWS-DEC-25..28). Module communication parked for Design (PARK-003).
- 2026-12-16: iteration round 4 — no role switching, Authors are staff with no billing, ratings and likes are separate reactions in Engagement (NEWS-DEC-22..24, BRU-10..11). No open questions left.
- 2026-12-16: iteration round 3 — Authors act on others' articles as Readers (role combination, NEWS-DEC-21); opened NEWS-Q-13, NEWS-Q-14.
- 2026-12-16: iteration round 2 — module rule vs cross-module rule; M6 named Engagement; Notifications owns notification settings (NEWS-DEC-18..20); NEWS-Q-10 moved to round 3.
- 2026-12-16: iteration round 1 — comments and ratings become a sixth module; newsletter and push sign-up move to Notifications; web UI in this repo; cross-module rules deferred to module runs (NEWS-DEC-14..17).
- 2026-12-15: review of Editors' own articles decided by the number of active Editors (NEWS-DEC-13, BRU-09).
- 2026-12-15: Editor role confirmed; Administrator vs Editor split; role combinations, review with remarks and sections ownership decided (NEWS-DEC-09..12, BRU-06..08).
- 2026-12-15: people model agreed: actors, external systems, roles, access levels, subscription owner; cross-module business rules BRU-01..05 (NEWS-DEC-07, NEWS-DEC-08).
- 2026-12-15: glossary started — Actor vs Role.
- 2026-12-15: declared the system-scope workspace; module workspaces to be siblings (NEWS-DEC-06).
- 2026-12-15: workspace created — assignment captured, five-module split, monetisation deferred to last (Requirements room, `analysis/system-scope`).
