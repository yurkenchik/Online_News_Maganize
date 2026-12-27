> **Status:** draft — Architecture room, `infra/system-architecture`.
> **Created:** 2026-12-20 · **Last updated at:** 2026-12-27 · **Last updated by:** yurkenchik · **Feature:** NEWS · **Fragment:** ARCHITECTURE.

# Online News Magazine — Architecture

- **Vector:** java-spring-boot · **Base package / alias root:** `com.onlinenewsmagazine.<context>`, package-by-layer-within-context (`domain / application / infrastructure / presentation`)
- **Requirements:** [`REQUIREMENTS.md`](./REQUIREMENTS.md) · **System design:** [`system-design.md`](./system-design.md)
- **Status:** draft · **Last updated at:** 2026-12-27

> Approval is not a field here. The human attests in `.pipeline/attestations/infra--system-architecture/architecture/architecture-approval.md` after this doc's last change (ARC-171); any later edit makes that attestation stale.

**Inputs and scope** (OWNER-STATED 2026-12-20). This architecture continues `analysis/system-scope` (PR #4): its design (`system-design.md`, NEWS-DEC-59..61) and the items it carried forward. These are PARK-012, PARK-013 and PARK-014 in `ROADMAP.md`, plus the Traceability section of the design-authorship attestation. They are settled here as NEWS-DEC-62..66. The first implementation is the **architecture backbone** for all ten contexts. **Accounts** and **platform** carry the full detail: Accounts is the pivot module and the template the other modules copy. The other eight modules carry only what the system design already fixes; everything else in them is decided in their own `feature/<module>` run. Accounts itself gets only what `analysis/system-scope` settled. What it leaves open goes to `feature/accounts` (§6).

**Updated in `feature/accounts` (2026-12-27).** The full detail of `accounts` is now in [`../accounts/ARCHITECTURE.md`](../accounts/ARCHITECTURE.md). This document keeps what other modules rely on. Rows added or changed on that day are drafted by the agent (ASSUMED ⏳) unless they name an owner's decision; the owner's approval accepts them.

**Provenance.** Every other row restates the owner's decisions and design, or the agent's drafting that the owner confirmed on 2026-12-20 (OWNER-STATED).

---

## 1. Context map — AR-01, AR-02, AR-12

The nine modules of the module map (`BUSINESS_ANALYSIS.md` §0.4, `system-design.md` §1) plus `platform` (NEWS-DEC-66). Every context has the four layers. A context reaches another only through the callee's **published contract**, which lives in the callee's `application.published` package: query use-cases, their result records and the event contracts (`v1` records). The caller names it in exactly one adapter of its own `infrastructure` (ARC-009, ARC-168). `platform` depends on no context. Modules plug into it by implementing the SPI interfaces it publishes. `platform` is a shared DDD module: it carries what every domain boundary is wired to, much of it from the system design's own conventions (idempotency, traceability, logging, inputs and outputs, events) (OWNER-STATED 2026-12-20, NEWS-DEC-67).

| Context | Purpose (one line) | Layers present | Depends on | Through (published contract) |
|---------|--------------------|----------------|------------|------------------------------|
| `platform` | Shared operational mechanisms with no business rules: edge security, idempotency, rate limit, request ID and logging, outbox dispatch, scheduling, health checks, feature gate | domain · application · infrastructure · presentation | — | — |
| `accounts` | The operational truth about each person: account, roles, Administrator level, block | domain · application · infrastructure · presentation | platform | platform SPI: `OutboxWriter`, `ScheduledActions`, `EdgeCookies`, `AccountStandingSource` (implemented here) |
| `editorial` | Everything before readers see an article; decides whether and when an article is published | domain · application · infrastructure · presentation | accounts · platform | accounts `CountActiveEditors` query · platform SPI: `OutboxWriter`, `ScheduledActions` |
| `newsfeed` | What readers see of published articles: home page, leads, breaking news, sections, search, archive | domain · application · infrastructure · presentation | editorial · platform | editorial `GetPublishedArticles` query · platform feature gate |
| `userprofile` | How a person shows up to others and their own settings; one profile per person | domain · application · infrastructure · presentation | accounts · newsfeed · platform | accounts `AccountCreatedV1`, `AccountDeletedV1` event contracts · newsfeed `GetArticleAvailability` query · platform SPI: `DomainEventReceiver` |
| `personalisation` | Recommendations computed ahead of time from favourites, views and likes | domain · application · infrastructure · presentation | userprofile · engagement · platform | userprofile `GetFavourites` query · engagement `GetReaderInteractions` query · platform SPI: `ScheduledActions` |
| `engagement` | Comments, ratings and likes on published articles | domain · application · infrastructure · presentation | editorial · platform | editorial `GetPublicationState` query · platform SPI: `OutboxWriter` |
| `notifications` | Sends breaking news, digests, favourite-author news and staff alerts as each Reader chose; the only module that sends | domain · application · infrastructure · presentation | editorial · userprofile · platform | editorial `ArticlePublishedV1`, `StaffAlertDemandedV1` event contracts · userprofile `GetNotificationChoices` query · platform SPI: `DomainEventReceiver`, `ScheduledActions` |
| `subscriptions` | Access levels, packages, paying, the subscription owner | domain · application · infrastructure · presentation | accounts · platform | accounts `GetAccount` query · platform SPI: `ScheduledActions` |
| `advertising` | Advertisers' ads and showing them to readers whose level includes ads | domain · application · infrastructure · presentation | accounts · subscriptions · platform | accounts `GetAccountStanding` query · subscriptions `GetAccessLevel` query · platform feature gate |

- **Shared kernel** (only pure, stable types with a second consumer — ARC-169): `AccountId`, `Role` (Reader, Author, Editor, Administrator), `AdministratorLevel` (Human, System), `Actor` (account ID, roles, level), `RequestId`, `IdempotencyKey`, `StatusChange<S>` (from, to, at, actor, reason, request ID — NEWS-DEC-65), `DomainException` (stable code, retryable flag — ARC-109, ARC-110), `OperationLog` (the logging port — ARC-012), `IdGenerator` (ARC-124). In `com.onlinenewsmagazine.shared`, framework-free; each type has at least two consumers (accounts and platform) from the first slice. This is the basic kernel; it grows over time as new shared terms earn a second consumer (OWNER-STATED 2026-12-20)
- **Shared modules consumed** (AR-10): n/a — no external shared module; `platform` is an in-repo context (NEWS-DEC-66)
- **Accounts depends on no other module** (`NEWS-FR-02`): "module" means the business domains negotiated in the Requirements and Design rooms (the module map). `platform` exists only in the architecture: it serves DDD and has no business counterpart, so Accounts → platform does not break `NEWS-FR-02` (OWNER-STATED 2026-12-20, NEWS-DEC-67)

---

## 2. Design inventory — one block per context

Storage follows NEWS-DEC-63: PostgreSQL schema per module, MongoDB collections with a module prefix. Every write use-case appends its aggregate's events to its own outbox in the same transaction (NEWS-DEC-64). Every state machine appends a `StatusChange` to its own history in the same transaction (NEWS-DEC-65). Every aggregate carries a version for optimistic concurrency (ARC-070). Write use-cases called over HTTP use the request's `Idempotency-Key` (`system-design.md` §7). Message-driven ones use the event ID and are acknowledged only after their transaction commits (ARC-083, ARC-105).

### 2.1 `platform` — full detail

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `EventDelivery` | One delivery per event and receiver; marked delivered only after the receiver's transaction commits; retried with growing delays for up to 24 hours, then set aside — never dropped; each status change kept (NEWS-DEC-64, NEWS-DEC-65) | event ID, receiver name |
| `IdempotencyRecord` | A key kept for 24 hours replays its stored response; the same key with a different body is refused (409) while kept | — |
| `ScheduledAction` | Fires once at or after its due time; its handler is resolved by kind; done, failed and set-aside states are kept with their history | — |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `DispatchDueDeliveries` | write | `EventDelivery` | event ID + receiver | schedule (poll of every module's outbox) | n/a — the dispatcher is the sender; it marks a delivery done only after the receiver commits |
| `RecordIdempotentResponse` | write | `IdempotencyRecord` | the request's `Idempotency-Key` | HTTP (filter on every state-changing request) | n/a |
| `RunDueScheduledActions` | write | `ScheduledAction` | scheduled action ID | schedule (poll) | n/a |
| `AuthenticateRequest` | read | — | n/a | HTTP (edge filter, every request) | n/a |
| `RunHealthChecks` | read | — | n/a | schedule (every hour) | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `EventDeliveryRepository` | DB — the outbox and deliveries in each publishing module's own store | `PostgresEventDeliveryRepository`, `MongoEventDeliveryRepository` (one per store kind, given the module's schema or prefix as data) | PostgreSQL, MongoDB |
| `IdempotencyRecordRepository` | DB | `IdempotencyRecordRepositoryAdapter` (schema `platform`) | PostgreSQL |
| `ScheduledActionRepository` | DB | `ScheduledActionRepositoryAdapter` (schema `platform`) | PostgreSQL |
| `AccountStandingSource` | in-process module API — SPI implemented by the module that owns accounts | `AccountsStandingAdapter` in `accounts.infrastructure` | — |
| `DomainEventReceiver` | in-process module API — SPI, each receiver declares the event types it handles (registry, ARC-106) | one adapter per receiving use-case, in the receiving module | — |
| `ScheduledActionHandler` | in-process module API — SPI, each handler declares the action kinds it handles | one adapter per scheduled use-case, in the owning module | — |
| `HealthProbe` | external API / DB reachability | one probe per component and external service | — |
| `AlarmSignal` | logging → CloudWatch alarm (locally an ERROR log) | `LogMetricAlarmSignal` | — |
| `TokenVerifier` | signature check (library) | `JwtTokenVerifier` | Nimbus |
| `BlockMarkSeal` | signing and signature check (library) | `JwtBlockMarkSeal` | Nimbus |
| `Clock` | clock | `java.time.Clock` bean from the composition root | — |
| `IdGenerator` | ID generator | shared `IdGenerator` bean from the composition root | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `EventDeliveryRepository` | `EventDelivery` | n/a — single tenant; scoped by the publishing module's store |
| `IdempotencyRecordRepository` | `IdempotencyRecord` | n/a — single tenant; keyed by client and key |
| `ScheduledActionRepository` | `ScheduledAction` | n/a |

**Domain events — AR-07, AR-14**

None: `platform` raises no business events; it carries other contexts' events.

**Presentation** (OWNER-STATED 2026-12-20): servlet filters in this order — request ID (`X-Request-Id`, created if absent, put in the log context), rate limit (one limit per client), authentication (`AuthenticateRequest`), feature gate (a disabled module's paths answer an explicit "not available"), idempotency (`RecordIdempotentResponse`) — plus the one `@ControllerAdvice` error mapper (§4).

### 2.2 `accounts` — the template module; full detail in `../accounts/ARCHITECTURE.md` §2.1

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Account` | I-5 Administrator never combined with Editor or Author · I-6 only an Administrator makes someone staff; a System Administrator is never created, changed, blocked or deleted from the app · I-7 a blocked account is blocked whatever its roles, and carries its block reason · an existing account is active or blocked only, and a deleted one keeps only its ID · every status and role change is recorded with who, when and why (`NEWS-FR-04`, NEWS-DEC-65) | — |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `SignUp` | write | `Account` | `Idempotency-Key` | HTTP `POST /v1/accounts` (a Visitor becomes a Reader) | n/a |
| `CreateStaffAccount` | write | `Account` | `Idempotency-Key` | HTTP (Administrator only — NEWS-DEC-58) | n/a |
| `SetRoles` | write | `Account` | `Idempotency-Key` | HTTP `PUT /v1/accounts/{accountId}/roles` | n/a |
| `BlockAccount` | write | `Account` | `Idempotency-Key` | HTTP `POST /v1/accounts/{accountId}/blocks` (the body carries the reason) | n/a |
| `ChangePassword` | write | `Account` | `Idempotency-Key` | HTTP `PUT /v1/accounts/me/password` | n/a |
| `DeleteOwnAccount` | write | `Account` | `Idempotency-Key` | HTTP `DELETE /v1/accounts/me` | n/a |
| `DeleteDueAccount` | write | `Account` | scheduled action ID | schedule (3 months after a block) | n/a |
| `SignIn` | read (issues a token, changes nothing) | — | n/a | HTTP (email and password → one JWT living 24 hours) | n/a |
| `GetAccountStanding` | read — published | — | n/a | in-process (the edge check, every signed-in request) | n/a |
| `CountActiveEditors` | read — published | — | n/a | in-process (Editorial) | n/a |
| `GetAccount` | read — published | — | n/a | in-process (any module; the neutral provider form: existing, deleted or unknown) | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `AccountRepository` | DB (schema `accounts`, with the status and role history) | `AccountRepositoryAdapter` | PostgreSQL |
| `AccountEventOutbox` | DB (outbox in schema `accounts`, same transaction) | `AccountEventOutboxAdapter` (uses platform `OutboxWriter`) | — |
| `AccountDeletionSchedule` | DB, through platform's scheduler | `AccountDeletionScheduleAdapter` (uses platform `ScheduledActions`) | — |
| `PasswordHasher` | hashing (library) | `Argon2PasswordHasher` | BouncyCastle |
| `TokenIssuer` | signing (library) | `JwtTokenIssuer` | Nimbus |
| `Clock` | clock | `java.time.Clock` bean from the composition root | — |
| `IdGenerator` | ID generator | shared `IdGenerator` bean from the composition root | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `AccountRepository` | `Account` | n/a — single tenant; who may act on which account is checked in the use-case (ARC-155) |

**Domain events — AR-07, AR-14**

| Event (past tense) | Raised by aggregate | Dispatched after commit by | Consumers |
|--------------------|---------------------|----------------------------|-----------|
| `AccountCreated` (`accounts.created` v1: account ID, roles, creation time) | `Account` | `SignUp` | userprofile `CreateProfile` |
| `AccountCreated` (`accounts.created` v1) | `Account` | `CreateStaffAccount` | userprofile `CreateProfile` |
| `AccountDeleted` (`accounts.deleted` v1: account ID, deletion time) | `Account` | `DeleteOwnAccount` | userprofile (NEWS-DEC-71) |
| `AccountDeleted` (`accounts.deleted` v1) | `Account` | `DeleteDueAccount` | userprofile (NEWS-DEC-71) |

**One account per email** spans accounts, so no single aggregate can hold it: the unique email constraint of `AccountRepository` holds it, and `SignUp` and `CreateStaffAccount` check it before saving (ARC-061, ARC-063). Emails are compared exactly as written, letter case included (ACC-DEC-03).

**Accounts also owns** (OWNER-STATED, `system-design.md` §1):
- **The block reason:** the browser mark itself is made and read by platform's edge (`EdgeCookies`, `BlockMarkSeal`); Accounts only asks for it when a blocked person signs in (ACC-DEC-29).
- **The published `AccountStandingSource` adapter** that platform's edge check calls.
- **The seeder** (outside the running magazine): the same application started by the operator, without a web server (ACC-DEC-13).

### 2.3 `editorial` — fixed by the design; the rest in `feature/editorial`

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Article` | I-1 published only after approval by someone other than its author (lone-Editor exception, marked) · I-2 only Editorial changes its state (draft → submitted → returned / approved → scheduled / published → taken down) · I-3 an Editor returns remarks, never edits text · I-4 a decision within 48 hours, or the miss is recorded · I-8a an Administrator's action on an article is refused | author `AccountId`, approver `AccountId` |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `SubmitArticle` | write | `Article` | `Idempotency-Key` | HTTP | n/a |
| `PublishArticle` | write | `Article` | `Idempotency-Key`, or the scheduled action ID | HTTP, or schedule (a scheduled publication) | n/a |
| `CloseReviewWindow` | write | `Article` | scheduled action ID | schedule (48-hour window ends) | n/a |
| `GetPublishedArticles` | read — published | — | n/a | in-process (newsfeed) | n/a |
| `GetPublicationState` | read — published | — | n/a | in-process (engagement) | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `ArticleRepository` | DB (`editorial_` collections, with the status history) | `ArticleRepositoryAdapter` | MongoDB |
| `ArticleEventOutbox` | DB (outbox collection, same transaction) | `ArticleEventOutboxAdapter` | — |
| `ActiveEditorCount` | in-process module API (accounts `CountActiveEditors`) | `AccountsActiveEditorCount` (ACL) | — |
| `ReviewWindowSchedule` | scheduling (platform `ScheduledActions`) | `PlatformReviewWindowSchedule` | — |
| `Clock` | clock | `java.time.Clock` bean from the composition root | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `ArticleRepository` | `Article` | n/a — single tenant; author and Editor rights checked in the use-case |

**Domain events — AR-07, AR-14**

| Event (past tense) | Raised by aggregate | Dispatched after commit by | Consumers |
|--------------------|---------------------|----------------------------|-----------|
| `ArticlePublished` (v1: article ID, author, section and topics, breaking-news mark, publication time) | `Article` | `PublishArticle` | notifications |
| `StaffAlertDemanded` (v1: reason, article ID, who must be told, time) | `Article` | `SubmitArticle` | notifications |
| `StaffAlertDemanded` (v1) | `Article` | `CloseReviewWindow` | notifications |

### 2.4 `newsfeed` — fixed by the design; the rest in `feature/news-feed`

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Section` | I-11a only published, not taken-down articles are shown — read from Editorial for every listing | article IDs |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `ListSectionArticles` | read | — | n/a | HTTP (Visitors included, no token needed) | n/a |
| `GetArticleAvailability` | read — published | — | n/a | in-process (userprofile) | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `SectionRepository` | DB (`newsfeed_` collections) | `SectionRepositoryAdapter` | MongoDB |
| `PublishedArticles` | in-process module API (editorial `GetPublishedArticles`) | `EditorialPublishedArticles` (ACL) | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `SectionRepository` | `Section` | n/a |

**Domain events — AR-07, AR-14**

None fixed by the design.

### 2.5 `userprofile` — fixed by the design; the rest in `feature/user-profile`

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Profile` | I-13 exactly one profile per person, identified by the account ID · I-14 only the person changes their own profile and settings · I-15 the one source of a person's name and picture · I-16 a taken-down saved article is not offered as readable | `AccountId`, saved article IDs |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `CreateProfile` | write | `Profile` | event ID (and the account ID as the profile ID) | message — event `accounts.created` | acknowledged only after its transaction commits; repeats ignored by event ID |
| `ChangeProfileSettings` | write | `Profile` | `Idempotency-Key` | HTTP | n/a |
| `GetFavourites` | read — published | — | n/a | in-process (personalisation) | n/a |
| `GetNotificationChoices` | read — published | — | n/a | in-process (notifications) | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `ProfileRepository` | DB (schema `user_profile`, with processed event IDs) | `ProfileRepositoryAdapter` | PostgreSQL |
| `AccountCreatedReceiver` | in-process module API (platform `DomainEventReceiver`, accounts `AccountCreatedV1`) | `AccountsCreatedReceiver` (ACL) | — |
| `ArticleAvailability` | in-process module API (newsfeed `GetArticleAvailability`) | `NewsfeedArticleAvailability` (ACL) | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `ProfileRepository` | `Profile` | the requester's account ID on every change (I-14) |

**Domain events — AR-07, AR-14**

None fixed by the design.

### 2.6 `personalisation` — fixed by the design; the rest in `feature/personalisation`

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Recommendations` | made only from the Reader's favourites, views and likes (`NEWS-BR-17`); computed ahead of time on a schedule | `AccountId`, article IDs |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `ComputeRecommendations` | write | `Recommendations` | scheduled action ID | schedule | n/a |
| `GetRecommendations` | read | — | n/a | HTTP | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `RecommendationsRepository` | DB (`personalisation_` collections) | `RecommendationsRepositoryAdapter` | MongoDB |
| `ReaderFavourites` | in-process module API (userprofile `GetFavourites`) | `UserprofileReaderFavourites` (ACL) | — |
| `ReaderInteractions` | in-process module API (engagement `GetReaderInteractions`) | `EngagementReaderInteractions` (ACL) | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `RecommendationsRepository` | `Recommendations` | the Reader's account ID |

**Domain events — AR-07, AR-14**

None fixed by the design.

### 2.7 `engagement` — fixed by the design; the rest in `feature/engagement`

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Comment` | I-8b an Administrator's action is refused · I-11b only on published, not taken-down articles · hiding is an Editor's moderation action, recorded with who and when (`NEWS-FR-04`) | article ID, author `AccountId` |
| `Reaction` | I-8b · I-11b · one rating and one like per Reader and article | article ID, `AccountId` |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `PostComment` | write | `Comment` | `Idempotency-Key` | HTTP | n/a |
| `HideComment` | write | `Comment` | `Idempotency-Key` | HTTP | n/a |
| `ReactToArticle` | write | `Reaction` | `Idempotency-Key` | HTTP | n/a |
| `GetReaderInteractions` | read — published | — | n/a | in-process (personalisation) | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `CommentRepository` | DB (`engagement_` collections, with the moderation history) | `CommentRepositoryAdapter` | MongoDB |
| `ReactionRepository` | DB (`engagement_` collections) | `ReactionRepositoryAdapter` | MongoDB |
| `PublicationState` | in-process module API (editorial `GetPublicationState`) | `EditorialPublicationState` (ACL) | — |
| `Clock` | clock | `java.time.Clock` bean from the composition root | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `CommentRepository` | `Comment` | n/a — single tenant; author and Editor rights checked in the use-case |
| `ReactionRepository` | `Reaction` | the Reader's account ID |

**Domain events — AR-07, AR-14**

None fixed by the design.

### 2.8 `notifications` — fixed by the design; the rest in `feature/notifications`

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Notification` | I-12 a Reader gets only what they chose · only Notifications sends · a failed send is retried with growing delays for up to 24 hours, then set aside with an alarm, never dropped | recipient `AccountId`, article ID |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `NotifyArticlePublished` | write | `Notification` | event ID | message — event `ArticlePublished` | acknowledged only after its transaction commits; repeats ignored by event ID |
| `SendStaffAlert` | write | `Notification` | event ID | message — event `StaffAlertDemanded` | acknowledged only after its transaction commits; repeats ignored by event ID |
| `SendDigest` | write | `Notification` | scheduled action ID | schedule (daily, per-subject and weekly digests) | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `NotificationRepository` | DB (`notifications_` collections, with processed event IDs) | `NotificationRepositoryAdapter` | MongoDB |
| `MessageDelivery` | external API (email and push) | `EmailPushMessageDelivery` | decided in `feature/notifications` |
| `NotificationChoices` | in-process module API (userprofile `GetNotificationChoices`) | `UserprofileNotificationChoices` (ACL) | — |
| `EditorialEventReceiver` | in-process module API (platform `DomainEventReceiver`, editorial event contracts) | `EditorialEventsReceiver` (ACL) | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `NotificationRepository` | `Notification` | the recipient's account ID |

**Domain events — AR-07, AR-14**

None fixed by the design.

### 2.9 `subscriptions` — fixed by the design; the rest in `feature/subscriptions` (flag starts off)

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Subscription` | I-9 levels exist only for Readers; every new Reader starts at Free; a plan is active or expired, and an expired plan returns to Free (status history kept) | owner `AccountId` |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `ChangeAccessLevel` | write | `Subscription` | `Idempotency-Key` (monetary effect) | HTTP | n/a |
| `ExpirePlan` | write | `Subscription` | scheduled action ID | schedule (the plan's end) | n/a |
| `GetAccessLevel` | read — published | — | n/a | in-process (advertising) | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `SubscriptionRepository` | DB (store decided in `feature/subscriptions`) | `SubscriptionRepositoryAdapter` | — |
| `PaymentProvider` | external API | `PaymentProviderAdapter` | decided in `feature/subscriptions` |
| `AccountLookup` | in-process module API (accounts `GetAccount`) | `AccountsAccountLookup` (ACL) | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `SubscriptionRepository` | `Subscription` | the owner's account ID |

**Domain events — AR-07, AR-14**

None fixed by the design.

### 2.10 `advertising` — fixed by the design; the rest in `feature/advertising` (flag starts off)

**Aggregates — AR-06, AR-15, AR-19**

| Aggregate root | Invariants it protects | References other aggregates by id |
|----------------|------------------------|-----------------------------------|
| `Ad` | I-10 staff, and readers whose level excludes ads, never see ads · entered only by an Administrator | — |

**Use-cases — AR-06, AR-07, AR-16**

| Use-case | Write / read | Aggregate whose transaction it opens | Idempotency key (external / monetary effect) | Trigger (HTTP / message / schedule) | Ack strategy (message-driven only) |
|----------|--------------|--------------------------------------|----------------------------------------------|-------------------------------------|------------------------------------|
| `EnterAd` | write | `Ad` | `Idempotency-Key` | HTTP (Administrator) | n/a |
| `PickAdForReader` | read | — | n/a | HTTP | n/a |

**Ports → adapters — AR-03, AR-04, AR-11, AR-13**

| Port (domain interface) | Capability (DB / queue / cache / external API / clock / ID generator) | Adapter (infrastructure) | Vendor (named only here) |
|-------------------------|---------------------------------------------------------------------------|--------------------------|--------------------------|
| `AdRepository` | DB (`advertising_` collections) | `AdRepositoryAdapter` | MongoDB |
| `ReaderStanding` | in-process module API (accounts `GetAccountStanding`) | `AccountsReaderStanding` (ACL) | — |
| `ReaderAccessLevel` | in-process module API (subscriptions `GetAccessLevel`) | `SubscriptionsReaderAccessLevel` (ACL) | — |

**Repositories — AR-09, AR-15**

| Repository port | Aggregate root | Owner / tenant predicate (multi-tenant only) |
|-----------------|----------------|-----------------------------------------------|
| `AdRepository` | `Ad` | n/a |

**Domain events — AR-07, AR-14**

None fixed by the design.

---

## 3. Composition root — AR-08

| Deployable | Composition root | Live / mock switch | Singletons (stateless only) |
|------------|------------------|--------------------|-----------------------------|
| online-news-magazine server (one long-running Spring Boot process) | `CompositionRoot` (`@Configuration` in the root package `com.onlinenewsmagazine`, next to `OnlineNewsMagazineApplication`) | the `adapters` setting: `live` (AWS, real delivery) · `local` (LocalStack, logged delivery) · `test` (fakes for clock, file storage, outgoing messages; real throwaway databases — `system-design.md` §6) | every adapter and use-case bean (stateless), the `java.time.Clock` and `IdGenerator` beans; the rate limiter's per-client counters are the one stateful exception (§4, NEWS-DEC-68) |

The composition root is also the **only feature-aware code** (ISO-005, ISO-015). It reads the eight `FEATURE_*` flags once and hands platform data only: the disabled modules' path segments for the feature gate, and which receivers and scheduled handlers to register (ISO-037). Accounts has no flag. While a flag is off, data is retained (`system-design.md` §2). At startup it asserts that every port has exactly one adapter and every receiver kind exactly one handler (ARC-119) (OWNER-STATED 2026-12-20).

---

## 4. Cross-cutting placement — AR-09, AR-17

- **Authentication / coarse authorization at the edge:** platform's authentication filter (presentation) verifies the JWT, then reads status and roles fresh through `AccountStandingSource` on every signed-in request, with no cache (NEWS-DEC-62). A blocked account gets 403 with its block reason, and the browser mark is set. A request with neither a token nor a mark passes as a Visitor and never calls Accounts; one with a mark asks Accounts whether that account is still blocked. The full table is in `../accounts/ARCHITECTURE.md` §4 (ACC-DEC-29). The result is an `Actor` that controllers put on every command (ARC-077); nothing reads a global security context below presentation. Each module checks its own roles in its use-cases, and ownership again in the use-case or repository (ARC-155). A resource the caller may not see answers 404 (ARC-114) (OWNER-STATED 2026-12-20).
- **Error contract** (domain errors → transport): every context throws `DomainException` subclasses carrying a stable code and a retryable flag; invariant errors are kept apart from workflow errors (ARC-108). Platform's single `@ControllerAdvice` maps codes to the statuses of `system-design.md` §7 (201, 400/422, 403, 404, 409, 429, 503) with a message the requester's kind of user understands and no internals (ARC-113). An unavailable dependency gives 503 with no retry inside the request; a failure deep in a chain is carried to the requester (`system-design.md` §2, §3) (OWNER-STATED 2026-12-20).
- **Configuration & boot validation:** typed `@ConfigurationProperties` per context, validated at startup; secrets and connection strings only from the environment, never from committed files (FMT-049, FMT-050); the composition root fails startup on missing wiring (ARC-119) (OWNER-STATED 2026-12-20).
- **Logging and tracing:** the domain and application log through the shared `OperationLog` port (ARC-012). Platform's adapter writes one JSON object per entry (short title plus body), carrying the request ID and no sensitive data; it is pretty-printed locally (`system-design.md` §7) (OWNER-STATED 2026-12-20).
- **Web pages:** plain HTML, CSS and JavaScript in `src/main/resources/static`, calling the REST API; the files hold no data, so the edge check covers every page (OWNER-STATED 2026-12-27, NEWS-DEC-72).
- **Relational database access:** explicit SQL through Spring's JDBC client in the vendor folder, tables created by Flyway scripts, one folder per module (NEWS-DEC-73).
- **Rate limiting:** one limit per client in a platform filter, with the per-client counters in memory in the one server. It is the only stateful singleton (ARC-121), kept on purpose: spreading the counts out would lose the single entry point (OWNER-STATED 2026-12-20, NEWS-DEC-68).
- **Health checks and alarms:** platform runs every `HealthProbe` hourly. A failed probe, a set-aside delivery and a failed scheduled action each write one ERROR entry with a fixed title, which CloudWatch turns into an alarm (locally, the log entry is the signal) (`system-design.md` §7) (OWNER-STATED 2026-12-20).
- **Vendor code:** a class that names a vendor (MongoDB, PostgreSQL drivers, AWS SDK, the JWT library) lives under `<context>/infrastructure/vendors/<vendor>/` (AR-11). Connection settings come only from the environment, so no committed file outside that folder names a vendor (OWNER-STATED 2026-12-20, NEWS-DEC-69).

---

## 5. Architecture decisions

| ID | Date | Decision | Chosen | Rejected | One-way? |
|----|------|----------|--------|----------|:--------:|
| NEWS-DEC-59 | 2026-12-18 | Overall shape (from Design) | DDD modular monolith, one server | serverless; a service per module | yes |
| NEWS-DEC-60 | 2026-12-19 | How modules talk (from Design) | queries for current state, in-process events for facts and demands | shared tables; only synchronous calls | yes |
| NEWS-DEC-61 | 2026-12-19 | Consistency rule (from Design) | outbox, retries for up to 24 hours, idempotent receivers, sagas | manual replay | yes |
| NEWS-DEC-62 | 2026-12-20 | Per-request account check (PARK-012) | edge filter, `AccountStandingSource` port, fresh read, no cache | trusting the token; a cache; each module calling Accounts | yes |
| NEWS-DEC-63 | 2026-12-20 | Database distribution (PARK-013) | PostgreSQL schema per module, MongoDB collections per module | a server or database per module; shared tables | yes |
| NEWS-DEC-64 | 2026-12-20 | Outbox and dispatcher (PARK-014) | outbox in the module's store, one dispatcher, delivery per event and receiver, MongoDB replica set | dispatch after commit without an outbox; repository-written events; a broker | yes |
| NEWS-DEC-65 | 2026-12-20 | Status history (attestation) | append-only `StatusChange` history per aggregate, same transaction | one audit module; logs only | yes |
| NEWS-DEC-66 | 2026-12-20 | Shared mechanisms | a `platform` context with four layers, mechanisms only | copies in every module; `shared/` | yes |
| NEWS-DEC-67 | 2026-12-20 | What `platform` is | an architecture-only shared module outside the business module map; modules plug into its SPI, it depends on no context | a business module; platform calling modules | yes |
| NEWS-DEC-68 | 2026-12-20 | Rate-limit counters | in memory in the one server | a shared store | no |
| NEWS-DEC-69 | 2026-12-20 | Vendor placement | vendor-naming classes under `infrastructure/vendors/<vendor>/`, connection settings from the environment | vendor names anywhere in production code | no |
| NEWS-DEC-72 | 2026-12-27 | How web pages are built | plain HTML and JavaScript calling the REST API | Thymeleaf; React | no |
| NEWS-DEC-73 | 2026-12-27 | How PostgreSQL is accessed | explicit SQL with Spring's JDBC client, Flyway scripts | JPA / Hibernate | no |
| NEWS-DEC-74 | 2026-12-27 | How much of `platform` each run builds | only what its modules use | all of it before Accounts | no |

---

## 6. Obligations carried forward

- **From Milestone 2** (design corrections that touch layering, ports, or the model boundary — DSN-010):
  - **The per-request account check:** honoured in §4 and in §2.1 (`AccountStandingSource`).
  - **Database distribution:** honoured in §2 (storage per context) and NEWS-DEC-63.
- **To Milestone 5** (what code and tests must prove), starting in `feature/accounts`:
  - **ArchUnit rules to add** (the Architecture room may not write test paths):
    - ports are interfaces under `domain` and adapters sit under `infrastructure` (AR-03);
    - a context reaches another only through the callee's `application.published` package, and only from the caller's `infrastructure` (AR-02); a caller's `presentation` may also use `platform.application.published`;
    - `platform` depends on no context;
    - `accounts` depends on no business module (`NEWS-FR-02`);
    - vendor classes sit only under `infrastructure/vendors/<vendor>/` (AR-11).
  - **ArchUnit allowances to remove:** `withOptionalLayers(true)` and `failOnEmptyShould=false`, once Accounts has real classes.
  - **One `FeatureRemovalTest` per flagged module** (TS-18, ISO-024).
  - **Tests for the outbox:** a delivery is marked done only after the receiver commits, a repeated event changes nothing, and a delivery is set aside after 24 hours (with the faked clock).
  - **Tests for status history:** every transition writes exactly one `StatusChange` in the same transaction.
- **To `feature/accounts`** (left open by `analysis/system-scope`) — all settled on 2026-12-27 in [`../accounts/ARCHITECTURE.md`](../accounts/ARCHITECTURE.md) and ACC-DEC-01..29:
  - the password hashing algorithm, and how the JWT is signed (algorithm, key storage, rotation);
  - the System Administrator seed script (PARK-006);
  - the staff-account rules (PARK-010);
  - the blocked browser mark (its form and lifetime);
  - unblocking and account deletion, which `analysis/system-scope` did not settle;
  - email rules (normalisation, uniqueness, whether email is verified).
- **To the Editorial and News feed run** (NEWS-DEC-74): the MongoDB outbox, the feature gate, the hourly health checks, `CountActiveEditors`.
- **To each other `feature/<module>` run:** the use-cases, aggregates and events beyond those fixed in §2, and the store of `subscriptions`.
