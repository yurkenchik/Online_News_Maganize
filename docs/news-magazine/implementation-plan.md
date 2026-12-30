> **Status:** in-progress · **Created:** 2026-12-30 · **Last updated at:** 2026-12-30 · **Last updated by:** yurkenchik
> **Feature:** NEWS · **Fragment:** implementation-plan.

# Online News Magazine — Implementation Plan

> The order in which the modules are built. Each module's own slices are in its workspace, such as `docs/accounts/implementation-plan.md`.

## 1. Seams under test

OWNER-STATED 2026-12-19 (`system-design.md` §6): HTTP and the databases are real, the clock and the outside world are faked.

| Seam | Why it is the right boundary |
|------|------------------------------|
| HTTP (`/v1/<module>/…`) | each requirement is proved the way a person meets it |
| The published contracts and events of a module | the only things other modules see |

## 2. Slices

One row is one run. Rows 2 and 3 are OWNER-STATED 2026-12-26 (NEWS-DEC-70); which requirement goes to which row is the agent's reading of the module map (ASSUMED ⏳).

| # | Slice (vertical) | Requirement(s) | Test wrapper(s) first | Done when |
|---|------------------|----------------|-----------------------|-----------|
| 1 | Accounts, with the parts of `platform` it uses | NEWS-BR-13; the Accounts part of NEWS-BR-05, NEWS-BR-11, NEWS-BR-23, NEWS-FR-02, NEWS-FR-04 | `docs/accounts/implementation-plan.md` | ✅ built 2026-12-30 |
| 2 | Editorial and News feed: from a draft to a published article | NEWS-BR-01..04, NEWS-BR-06, NEWS-BR-07, NEWS-BR-12, NEWS-BR-14, NEWS-BR-15, NEWS-BR-22, the publication part of NEWS-FR-04, NEWS-FR-05 | set when the run starts | an article an Editor approved is read by a Visitor |
| 3 | User profile, Engagement, Personalisation, Notifications, Subscriptions and Advertising, in their simplest form | NEWS-BR-09, NEWS-BR-11, NEWS-BR-16..21, NEWS-FR-01, NEWS-FR-03 | set when the run starts | each requirement's acceptance is proved by a passing test |

## 3. Ordering rationale

- **Accounts first** (OWNER-STATED, NEWS-DEC-31..33): every module depends on it, and it depends on none.
- **Editorial with News feed** (OWNER-STATED, NEWS-DEC-70): together they are the first usable version.
- **Subscriptions and Advertising last** (OWNER-STATED, NEWS-DEC-46): nothing else needs them.

## 4. Architecture alignment notes

- Each run builds only the parts of `platform` its modules use (NEWS-DEC-74); MongoDB starts in row 2.
- OWNER-STATED 2026-12-30: every module follows the names and data contracts of Accounts: `…Request` → `…Command` or `…Query` → `…UseCase` → `…View` → `…Response`. `ArchitectureRulesTest` fails the build when a use case, a command, or what a controller receives or answers breaks this.
- OWNER-STATED 2026-12-30: use cases are plain classes in `application.usecase`, named `…UseCase`; `CompositionRoot` finds them by that, and `@InOneTransaction` marks what is saved as a whole. The first module that receives events brings the startup check of receivers (ARC-119); the first that needs AWS brings the `adapters` switch.
