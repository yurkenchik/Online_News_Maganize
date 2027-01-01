> **Status:** in-progress · **Created:** 2026-12-27 · **Last updated at:** 2026-12-30 · **Last updated by:** yurkenchik
> **Feature:** ACC · **Fragment:** implementation-plan.

# Accounts — Implementation Plan

> One slice is one requirement: failing tests, then the least code that passes, then the next. The order is the agent's proposal (ASSUMED ⏳).

## 1. Seams under test

OWNER-STATED 2026-12-19 (`system-design.md` §6): HTTP and PostgreSQL are real, the clock and the event receivers are faked.

| Seam | Why it is the right boundary |
|------|------------------------------|
| HTTP (`/v1/accounts/…`) | each requirement is proved the way a person meets it |
| The seeder command | the operator meets it there |
| `GetAccount` | the only thing other modules see |
| The tables of `accounts` (ASSUMED ⏳) | only for what no person or module can see: the history and the erased email and password |

## 2. Slices

VERIFIED 2026-12-27 for the finished rows (`pipeline test` runs); the rest is the plan.

| # | Slice (vertical) | Requirement(s) | Test wrapper(s) first | Done when |
|---|------------------|----------------|-----------------------|-----------|
| 1 | Sign up, sign in, see one's own account | ACC-BR-01 | ACC-BR-01-E2E-TST-01..03 | ✅ done 2026-12-27 |
| 2 | One account per email | ACC-BR-02 | ACC-BR-02-E2E-TST-01..03 | ✅ done 2026-12-30 |
| 3 | The password rule | ACC-BR-03 | ACC-BR-03-E2E-TST-01..03 | ✅ done 2026-12-30 |
| 4 | Refused sign-ins, the protected cookie | ACC-BR-04 | ACC-BR-04-E2E-TST-01..03 | ✅ done 2026-12-30 |
| 5 | The seeder | ACC-FR-02 | ACC-FR-02-INT-TST-01..03 | ✅ done 2026-12-30 |
| 6 | Staff accounts | ACC-BR-05 | ACC-BR-05-E2E-TST-01..04 | ✅ done 2026-12-30 |
| 7 | Taking roles away | ACC-BR-11 | ACC-BR-11-E2E-TST-01..03 | ✅ done 2026-12-30 |
| 8 | Changing a password, signing out other devices | ACC-BR-12 | ACC-BR-12-E2E-TST-01..03 | ✅ done 2026-12-30 |
| 9 | The first-password offer | ACC-BR-06 | ACC-BR-06-E2E-TST-01..04 | ✅ done 2026-12-30 |
| 10 | Blocking and the deletion 3 months later | ACC-BR-10 | ACC-BR-10-E2E-TST-01..04 | ✅ done 2026-12-30 |
| 11 | The block screen | ACC-BR-08 | ACC-BR-08-E2E-TST-01..02 | ✅ done 2026-12-30 |
| 12 | Deleting one's own account | ACC-BR-09 | ACC-BR-09-E2E-TST-01..04 | ✅ done 2026-12-30 |
| 13 | Deletion made known to other modules | ACC-FR-03 | ACC-FR-03-INT-TST-01..02 | ✅ done 2026-12-30 |
| 14 | The history of every change | ACC-FR-01 | ACC-FR-01-INT-TST-01..03 | ✅ done 2026-12-30 |
| 15 | Accounts as the system asks for them | NEWS-BR-13 | NEWS-BR-13-E2E-TST-01..02 | ✅ done 2026-12-30 |

The web pages came with row 15; the start script and the architecture rules follow in alignment passes. Idempotency keys, the rate limit and request IDs are no longer built (NEWS-DEC-75).

## 3. Ordering rationale

- **Signing up first** (ASSUMED ⏳): it proves the riskiest seams at once: HTTP, the edge check, the token and PostgreSQL.
- **The seeder before staff** (ASSUMED ⏳): only a System Administrator can create the first Human Administrator.
- **Blocking before the block screen** (ASSUMED ⏳): the screen needs a blocked account.

## 4. Architecture alignment notes

- ASSUMED ⏳: domain errors now carry their kind (not valid, not allowed, conflict, …), so platform can choose the status code without knowing any module.
- OWNER-STATED 2026-12-30: every use-case class ends with `UseCase`. `ARCHITECTURE.md` lists them without the suffix: its `SignUp` is `SignUpUseCase` in the code.
- OWNER-STATED 2026-12-30: presentation has data contracts of its own: a `…Request` comes in and a `…Response` goes out. Between them the use case takes a `…Command` (a read takes a `…Query`) and answers a `…View` (ARC-076, ARC-153, ARC-156).
- ASSUMED ⏳: platform alone writes and reads the sign-in token; Accounts' `TokenIssuer` has it signed through the published `SignInTokenSigner`. The token says the same as before (ACC-DEC-28).
- OWNER-STATED 2026-12-30: a collaborator is named for its role, `idGenerator` and not `ids` (FMT-093); `ArchitectureRulesTest` fails the build otherwise.
- OWNER-STATED 2026-12-30: the application layer knows no framework (ARC-010). Where `ARCHITECTURE.md` §4 puts `@Transactional` on the use case, the code has our own `@InOneTransaction`, and `platform` opens the transaction; `CompositionRoot` registers the use cases.
