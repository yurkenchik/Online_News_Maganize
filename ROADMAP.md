# Roadmap

## Parked from `analysis/system-scope` · 2026-12-18

| ID | Raised in → belongs to | Item | Raised by | Date |
|----|------------------------|------|-----------|------|
| PARK-005 | Requirements → roadmap | Submitted articles are assigned at random to one concrete active Editor for review (owner's future requirement; also answers who is responsible for a missed 48-hour decision, NEWS-Q-17) — for the Editorial module run | agent | 2026-12-16 |
| PARK-007 | Requirements → roadmap | Administrator page for managing people and a violation system (good-to-have, NEWS-DEC-53): build only if the planned flow is finished with time to spare | agent | 2026-12-17 |
| PARK-009 | Requirements → roadmap | Support message form through which a blocked person writes to the Human Administrators (good-to-have, NEWS-DEC-55) | agent | 2026-12-17 |
| PARK-010 | Design → roadmap | Accounts run requirement: staff accounts (Author, Editor) are created only by an Administrator; Authors and Editors never sign up on their own (NEWS-DEC-58, refines NEWS-BR-13) | agent | 2026-12-18 |
| PARK-011 | Design → roadmap | User profile run requirement: every person has a User profile whatever their roles, staff included, for identity and personal settings such as light or dark mode. NEWS-BR-18 today frames the profile for Readers only | agent | 2026-12-18 |
| PARK-012 | Design → Architecture | Where the per-request account check sits and how it reads status and roles through the Accounts query without the presentation layer reaching a database directly, see system-design.md Q-D10 | agent | 2026-12-18 |
| PARK-013 | Design → Architecture | How the databases are distributed, and whether Visitors keep reading published articles while PostgreSQL is down, see system-design.md section 2 | agent | 2026-12-18 |
| PARK-014 | Design → Architecture | Outbox and dispatcher, where each module stores its outbox with its own data, how the in-process dispatcher reads it and schedules retries, where set-aside events are kept. See system-design.md section 3 consistency rule, NEWS-DEC-61 | agent | 2026-12-18 |

## Parked from `infra/system-architecture` · 2026-12-20

| ID | Raised in → belongs to | Item | Raised by | Date |
|----|------------------------|------|-----------|------|
| PARK-001 | Architecture → roadmap | feature/accounts: choose the password hashing algorithm and how the JWT is signed (algorithm, key storage, rotation), see ARCHITECTURE.md section 6 | agent | 2026-12-20 |
| PARK-002 | Architecture → roadmap | feature/accounts: the blocked browser mark, its form and lifetime (NEWS-BR-11, PARK-008), see ARCHITECTURE.md section 6 | agent | 2026-12-20 |
| PARK-003 | Architecture → roadmap | feature/accounts: unblocking and account deletion, not settled by analysis/system-scope, see ARCHITECTURE.md section 6 | agent | 2026-12-20 |
| PARK-004 | Architecture → roadmap | feature/accounts: email rules, normalisation, uniqueness and whether email is verified, see ARCHITECTURE.md section 6 | agent | 2026-12-20 |
| PARK-005 | Architecture → roadmap | feature/accounts: ArchUnit rules from ARCHITECTURE.md section 6 (ports placement, published contracts, platform depends on nothing, accounts depends on no business module, vendor folders) and removal of the empty-layer allowances | agent | 2026-12-20 |

## Parked from `feature/accounts` · 2027-01-01

| ID | Raised in → belongs to | Item | Raised by | Date |
|----|------------------------|------|-----------|------|
| PARK-002 | Requirements → roadmap | Editorial and Engagement runs - after an account is deleted, its articles show Former author and its comments show deleted user (ACC-DEC-12, ACC-FR-03) | agent | 2026-12-26 |
| PARK-004 | Design → roadmap | Production-grade shared parts: saved events with retries (outbox), idempotency keys, a rate limit per client, JSON logs with a request ID (NEWS-DEC-75) | agent | 2026-12-30 |
| PARK-005 | Testing → roadmap | Startup check that every event receiver handles a known event type (ARC-119), with the first module that receives events | agent | 2026-12-30 |
