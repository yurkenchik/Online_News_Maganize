> **Status:** agreed · **Created:** 2026-12-19 · **Last updated at:** 2026-12-30 · **Last updated by:** yurkenchik
> **Feature:** NEWS · **Fragment:** core-design.

# Online News Magazine — Core

## 1. TL;DR

An online news magazine built as **one server: a DDD modular monolith** of nine modules (bounded contexts). **Accounts** is the foundation every module reads, and it is built first. Modules talk by **queries** for current state and by **events** for what happened. One **consistency rule** covers failures: each change is saved whole, events are raised only after it, and a request that crosses modules undoes its steps when one fails. OWNER-STATED

## 2. Why?

OWNER-STATED 2026-12-18..19 (Design room; NEWS-DEC-59).

- **Problem:** a magazine needs a reviewed path from an Author's draft to a reader. The roles, blocking and the later modules (subscriptions, ads, personalisation) must not tangle together.
- **Why now:** the coursework's one-week build; the first usable version is the core chain Accounts → Editorial → News feed (`NEWS-BR-12`).
- **Why this shape:** DDD keeps each module's rules inside its boundary. A modular monolith avoids microservices that a one-week build does not need. Request/response, events, state machines and scheduling are combined as one picture (NEWS-DEC-59).

## 3. Key Concepts

### Module (bounded context)
One of the nine modules in `BUSINESS_ANALYSIS.md` §0.4. It owns its data and its invariants. No module reads another module's store; it asks that module instead (`system-design.md` §2). `OWNER-STATED`

### Guardian
The one module that holds an invariant on every path. A rule about content lives with the module that owns the content (`system-design.md` §4). `OWNER-STATED`

### Query and event
- **A query** reads the owning module's current state at the moment of a decision.
- **An event** says something happened, or demands work from the module that owns it. It is raised inside the server after the change is saved, and is not repeated if its receiver fails (NEWS-DEC-60, NEWS-DEC-75).

`OWNER-STATED`

### Per-request account check
- Every request reads the person's status (active or blocked) and roles from Accounts. The 24-hour JWT is only trusted for who the person is.
- A long-lived browser mark keeps a blocked person on the block screen once their token is gone (`NEWS-BR-11`), until the account is deleted 3 months after the block (ACC-DEC-16).

`OWNER-STATED`

## 4. Impact

OWNER-STATED 2026-12-19 (`system-design.md` §2, validation pass blast-radius).

| Touches | How | Blast radius |
|---------|-----|--------------|
| Accounts | added — the foundation, read on every request | hot path: every request; PostgreSQL down means requests that need a person fail explicitly |
| Editorial, News feed | added — the rest of the core chain | publishing: a notification failure never undoes a publication |
| User profile, Engagement, Notifications, Personalisation | added after the core chain | none on the core chain |
| Subscription system, Advertising | added last, behind flags that start off | none until switched on; their data is retained while off |

## 5. Document Set

VERIFIED (the files exist in this workspace).

- [README.md](README.md)
- [CONTEXT.md](CONTEXT.md)
- [BUSINESS_ANALYSIS.md](BUSINESS_ANALYSIS.md)
- [REQUIREMENTS.md](REQUIREMENTS.md)
- [DECISIONS.md](DECISIONS.md)
- [BLOCKERS.md](BLOCKERS.md)
- [system-design.md](system-design.md)
- [happy-path.md](happy-path.md)
