> **Status:** draft · **Created:** 2026-12-27 · **Last updated at:** 2026-12-27 · **Last updated by:** yurkenchik
> **Feature:** ACC · **Fragment:** ARCHITECTURE.

# Accounts — Architecture

- **Vector:** java-spring-boot · **Base package / alias root:** `com.onlinenewsmagazine.accounts`, package-by-layer-within-context
- **Requirements:** [`REQUIREMENTS.md`](./REQUIREMENTS.md) · **System design:** [`system-design.md`](./system-design.md)
- **Status:** draft · **Last updated at:** 2026-12-27

> Approval is not a field here: the human runs `pipeline approve` (ARC-171). Any later edit needs a new approval.

**Scope.** This document is the full detail of `accounts`, and of the parts of `platform` this run builds or changes. The shape of the whole system stays in [`../news-magazine/ARCHITECTURE.md`](../news-magazine/ARCHITECTURE.md) and is not repeated.

**Provenance.** **OWNER-STATED** marks the owner's answers of 2026-12-27 and earlier decisions. Everything else is the agent's drafting from the approved design, **ASSUMED ⏳**; the owner's approval of this document accepts it.

---

## 1. Context map — AR-01, AR-02, AR-12

| Context | Purpose (one line) | Layers present | Depends on | Through (published contract) |
|---------|--------------------|----------------|------------|------------------------------|
| `accounts` | The operational truth about each person: account, roles, Administrator level, block | domain · application · infrastructure · presentation | platform | platform `OutboxWriter`, `ScheduledActions`, `EdgeCookies` · platform SPI `AccountStandingSource`, `ScheduledActionHandler` (implemented here) |
| `platform` | Shared operational mechanisms with no business rules; only the parts this run touches are listed | domain · application · infrastructure · presentation | — | — |

- **Shared kernel** (only pure, stable types with a second consumer — ARC-169): unchanged from the system architecture, except `StatusChange`: its `from` is empty for a first status, and its `actor` is empty when the system acted by itself (ACC-FR-01)
- **Shared modules consumed** (AR-10): n/a
- **What Accounts publishes** (`accounts.application.published`): the query `GetAccount`, which answers existing, deleted or unknown (ACC-FR-03), and the event contracts `AccountCreatedV1` and `AccountDeletedV1`. `CountActiveEditors` and `GetAccountStanding` of the system architecture are built in the run of the first module that asks for them.

---

## 2. Design inventory — one block per context

### 2.1 `accounts`

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Account` | A-3 active → blocked → deleted or active → deleted, never back · A-4 only the holder deletes an active account, and a System Administrator's is never deleted · A-5 only the holder changes the password · A-6 taking a role away changes that role only · A-7 every change adds one history record · I-5 Administrator never combined with Editor or Author · I-6 a signed-up account never becomes staff · I-7 a block always has a reason | — |

- **Its state:** ID, email, password hash, roles, Administrator level, status, block reason and time, how it was opened (signed up, created as staff, seeded), whether the first-password offer is still unanswered, sign-in number, version. A deletion empties the email and the password hash and keeps the rest of the row as "deleted" (ACC-DEC-21).
- **Value objects:** `EmailAddress` (well-formed, compared exactly as written — ACC-DEC-03) · `NewPassword` (can only be made by passing the rule of ACC-BR-03, so A-2 holds on every path) · `PasswordHash` · `BlockReason` (never empty) · `SignInNumber`.
- **A-1, one account per email, and A-9, one seeded System Administrator,** span accounts, so no aggregate can hold them. A unique index on the email and a unique index on the System Administrator hold them, also when two requests arrive together. The use-cases check first, only to give a clear answer.

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `SignUp` | write | `Account` | `Idempotency-Key` | HTTP `POST /v1/accounts` | n/a |
| `CreateStaffAccount` | write | `Account` | `Idempotency-Key` | HTTP `POST /v1/accounts/staff` | n/a |
| `SetRoles` | write | `Account` | `Idempotency-Key` | HTTP `PUT /v1/accounts/{accountId}/roles` | n/a |
| `BlockAccount` | write | `Account` | `Idempotency-Key` | HTTP `POST /v1/accounts/{accountId}/blocks` | n/a |
| `ChangePassword` | write | `Account` | `Idempotency-Key` | HTTP `PUT /v1/accounts/me/password` | n/a |
| `KeepFirstPassword` | write | `Account` | `Idempotency-Key` | HTTP `PUT /v1/accounts/me/first-password-offer` | n/a |
| `DeleteOwnAccount` | write | `Account` | `Idempotency-Key` | HTTP `DELETE /v1/accounts/me` | n/a |
| `DeleteDueAccount` | write | `Account` | scheduled action ID; an account already deleted is left as it is | schedule (the due day of a block) | n/a |
| `SeedSystemAdministrator` | write | `Account` | n/a — does nothing when one exists (A-9) | operator command | n/a |
| `SignIn` | read (issues a token, changes nothing) | — | n/a | HTTP `POST /v1/accounts/sessions` | n/a |
| `GetOwnAccount` | read | — | n/a | HTTP `GET /v1/accounts/me` | n/a |
| `FindAccountByEmail` | read | — | n/a | HTTP `GET /v1/accounts?email=…` (Administrators only) | n/a |
| `GetAccount` | read — published | — | n/a | in-process (any module) | n/a |

- **Signing out** is `DELETE /v1/accounts/sessions/current`: it only clears the browser's cookie, so it has no use-case.
- **`FindAccountByEmail`** exists because an Administrator knows a person by their email, while roles and blocks are set by account ID. The list of all people stays on the roadmap.
- **`BlockAccount` also saves the planned deletion** in the same transaction, although `ScheduledAction` is an aggregate of platform. Like the outbox, it is a record of work to do, not a second business decision, and without it a block could exist with no deletion (A-3). `DeleteDueAccount` later runs in a transaction of its own.
- **Changing the password also answers the first-password offer;** `KeepFirstPassword` is the other answer (ACC-BR-06).

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `AccountRepository` | DB (schema `accounts`, with the history) | `AccountRepositoryAdapter` | PostgreSQL |
| `AccountEventOutbox` | DB (outbox in schema `accounts`, same transaction) | `AccountEventOutboxAdapter` (uses platform `OutboxWriter`) | — |
| `AccountDeletionSchedule` | DB, through platform's scheduler (same transaction as the block) | `AccountDeletionScheduleAdapter` (uses platform `ScheduledActions`) | — |
| `PasswordHasher` | hashing (library) | `Argon2PasswordHasher` | BouncyCastle |
| `TokenIssuer` | signing (library) | `JwtTokenIssuer` | Nimbus |
| `Clock` | clock | `java.time.Clock` bean from the composition root | — |
| `IdGenerator` | ID generator | shared `IdGenerator` bean from the composition root | — |

Accounts also implements two interfaces of platform in its infrastructure: `AccountsStandingAdapter` (`AccountStandingSource`) and `DueAccountDeletionHandler` (`ScheduledActionHandler`).

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `AccountRepository` | `Account` | n/a — single tenant; who may act on which account is checked in the use-case (ARC-155) |

**Domain events — AR-07, AR-14**

| Event (past tense) | Raised by aggregate | Dispatched after commit by | Consumers |
|--------------------|---------------------|----------------------------|-----------|
| `AccountCreated` (`accounts.created` v1) | `Account` | `SignUp` | userprofile (its own run) |
| `AccountCreated` (`accounts.created` v1) | `Account` | `CreateStaffAccount` | userprofile (its own run) |
| `AccountCreated` (`accounts.created` v1) | `Account` | `SeedSystemAdministrator` | userprofile (its own run) |
| `AccountDeleted` (`accounts.deleted` v1) | `Account` | `DeleteOwnAccount` | userprofile (its own run) |
| `AccountDeleted` (`accounts.deleted` v1) | `Account` | `DeleteDueAccount` | userprofile (its own run) |

**Presentation:** one REST controller per resource (accounts, sessions, own account), the operator's seeder command, and the web pages (§4).

### 2.2 `platform` — what this run builds or changes

The full block is `../news-magazine/ARCHITECTURE.md` §2.1. This run builds its PostgreSQL side only; the MongoDB side comes with Editorial, its first user. It also builds three parts that keep no aggregate: the request ID and JSON logging, the per-client rate limit (its counters in memory, NEWS-DEC-68), and the one error mapper. For the rate limit and the idempotency key, a client is the signed-in account, or the network address for a Visitor.

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `EventDelivery` | one delivery per event and receiver, retried for up to 24 hours, then set aside | event ID, receiver name |
| `IdempotencyRecord` | a key is kept for 24 hours; a repeat gets the first answer, a different body gets 409 | — |
| `ScheduledAction` | fires at or after its due time, and is marked done only after its handler commits | — |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `AuthenticateRequest` | read | — | n/a | HTTP (edge filter, every API request) | n/a |
| `RecordIdempotentResponse` | write | `IdempotencyRecord` | the request's `Idempotency-Key` | HTTP (filter on state-changing requests) | n/a |
| `RunDueScheduledActions` | write | `ScheduledAction` | scheduled action ID | schedule (poll) | n/a |
| `DispatchDueDeliveries` | write | `EventDelivery` | event ID + receiver | schedule (poll) | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `EventDeliveryRepository` | DB (each publishing module's own schema) | `PostgresEventDeliveryRepository` | PostgreSQL |
| `IdempotencyRecordRepository` | DB (schema `platform`) | `IdempotencyRecordRepositoryAdapter` | PostgreSQL |
| `ScheduledActionRepository` | DB (schema `platform`) | `ScheduledActionRepositoryAdapter` | PostgreSQL |
| `AccountStandingSource` | in-process module API | `AccountsStandingAdapter` in `accounts.infrastructure` | — |
| `TokenVerifier` | signature check (library) | `JwtTokenVerifier` | Nimbus |
| `BlockMarkSeal` | signing and signature check (library) | `JwtBlockMarkSeal` | Nimbus |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `EventDeliveryRepository` | `EventDelivery` | n/a — single tenant |
| `IdempotencyRecordRepository` | `IdempotencyRecord` | n/a — single tenant; keyed by client and key |
| `ScheduledActionRepository` | `ScheduledAction` | n/a |

**Domain events — AR-07, AR-14**

None.

---

## 3. Composition root — AR-08

| Deployable | Composition root | Live / mock switch | Singletons (stateless only) |
|------------|------------------|--------------------|-----------------------------|
| online-news-magazine server | `CompositionRoot` | the `adapters` setting of the system architecture (`live` · `local` · `test`); in tests only the clock is faked, PostgreSQL is a real throwaway instance | every adapter and use-case bean; nothing in Accounts keeps state in memory |

The seeder is the same application started by the operator with a `seed` setting: no web server, one use-case, then it ends. It is not reachable over HTTP, so the running magazine has no way to create a System Administrator (ACC-FR-02).

---

## 4. Cross-cutting placement — AR-09, AR-17

- **Authentication / coarse authorization at the edge:** platform's filter runs `AuthenticateRequest` before every API request, in the order below, reading Accounts fresh each time (NEWS-DEC-62). Each use-case then checks the actor's roles and ownership itself (ARC-155).

  | The browser sends | Accounts says | What happens |
  |-------------------|---------------|--------------|
  | a block mark | still blocked | 403 with the reason, whatever else was sent |
  | a block mark | deleted | the mark is cleared, and the request goes on |
  | a token | active, same sign-in number | the request goes on as that person |
  | a token | blocked | 403 with the reason, and the mark is set |
  | a token | deleted, or a newer sign-in number | 401, and the cookie is cleared; the page continues as a Visitor |
  | neither | not asked | the request goes on as a Visitor |

- **The sign-in token** (OWNER-STATED, ACC-DEC-28): a JWT signed with one secret key (HS256), living 24 hours, in a cookie that page scripts can't read (`HttpOnly`) and other sites can't use (`SameSite=Strict`), sent only over HTTPS outside local development. It is never in an answer's body.
- **The block mark:** a second cookie with the same protection and no useful end date, holding the account ID signed with the same key. Token and mark each say what they are, so neither is accepted as the other.
- **Requests forged by other sites:** `SameSite=Strict` stops them, and every state-changing request also needs the `Idempotency-Key` header, which another site can't add.
- **Passwords** (OWNER-STATED, ACC-DEC-27): Argon2id with a random salt for each password. The settings are the current OWASP minimum (19 MiB of memory, 2 passes, 1 lane) and are saved inside each hash, so they can be raised later. Signing in with an unknown email also does one hash check, so the time taken doesn't reveal whether the email has an account.
- **Kept idempotency answers hold no secret:** only the status and body are kept, never a cookie. The request body is kept as a keyed fingerprint, because it may contain a password. Signing in and out change nothing in Accounts and need no key.
- **Error contract** (domain errors → transport): the system's rules, plus **401** for "not signed in" and for a wrong email or password, which share one answer. Accounts' errors carry codes such as `accounts.email-taken`; a password refusal names each broken part of the rule. While PostgreSQL is down, requests with a token or a mark get 503, never the content.
- **Database access** (NEWS-DEC-73): explicit SQL through Spring's JDBC client, in the vendor folder. The tables are created by versioned Flyway scripts, one folder per module. `@Transactional` sits on the use-case, which is where a transaction opens and ends.
- **Web pages** (OWNER-STATED, NEWS-DEC-72): plain HTML, CSS and JavaScript in `src/main/resources/static`, calling the REST API. The files themselves hold no data about anyone. All data comes from the API, so the edge check covers every page: on a 403 for a block, the page's shared script replaces everything with the reason. Pages of this run: sign up, sign in, my account (password, first-password offer, deletion), Administrator (find a person by email, create staff, roles, block).
- **Configuration & boot validation:** the signing key (at least 32 bytes) and the database settings come only from the environment; the server refuses to start without them. The seeder reads the first email and password from the environment too, never from the command line, where other programs could see them.

---

## 5. Architecture decisions

| ID | Date | Decision | Chosen | Rejected | One-way? |
|----|------|----------|--------|----------|:--------:|
| ACC-DEC-27 | 2026-12-27 | How passwords are stored | Argon2id | bcrypt | no |
| ACC-DEC-28 | 2026-12-27 | How the sign-in token is protected | protected cookie, one signing key | a key pair; the browser's storage | no |
| ACC-DEC-29 | 2026-12-27 | Where the edge check compares sign-in numbers and marks | in platform's one filter, through `AccountStandingSource` | a second check inside Accounts | no |
| NEWS-DEC-72 | 2026-12-27 | How web pages are built | plain HTML and JavaScript calling the REST API | Thymeleaf; React | no |
| NEWS-DEC-73 | 2026-12-27 | How PostgreSQL is accessed | explicit SQL with Spring's JDBC client, Flyway scripts | JPA / Hibernate | no |
| NEWS-DEC-74 | 2026-12-27 | How much of `platform` this run builds | only what Accounts uses | all of it before Accounts | no |

**GoF patterns used** (coursework): Adapter (every port), State (the account's status), Observer (events and their receivers), Chain of Responsibility (the edge filters), Command (use-cases and scheduled actions), Strategy (password hashing behind `PasswordHasher`).

---

## 6. Obligations carried forward

- **From Milestone 2** (DSN-010, `system-design.md` §8): the mark needs Accounts without a token (§4) · "deleted" is a third answer (§1 `GetAccount`, §4) · the sign-in number travels in the token (§4) · the new use-cases and `accounts.deleted` (§2.1).
- **To Milestone 5** (what code and tests must prove):
  - every obligation of the system architecture §6 for `feature/accounts`: the ArchUnit rules and removing the two empty-skeleton allowances, the outbox tests, the history tests. One change: `accounts.presentation` may also use `platform.application.published`, for the cookies;
  - two sign-ups with the same email at the same moment give one account; two seeder runs at the same moment give one System Administrator;
  - a token is refused as a mark, and a mark as a token; a changed or foreign one is refused;
  - no log entry, history record or kept answer holds a password, token or hash;
  - the libraries are added to the build with the first slice that needs them: Spring JDBC, Spring Security, Nimbus JOSE, BouncyCastle, Flyway, the PostgreSQL driver, Testcontainers.
- **To the Editorial and News feed run** (NEWS-DEC-74): the MongoDB outbox, the feature gate, the hourly health checks, `CountActiveEditors`.
