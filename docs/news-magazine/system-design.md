> **Status:** draft · **Created:** 2026-12-18 · **Last updated at:** 2026-12-26 · **Last updated by:** yurkenchik
> **Feature:** NEWS · **Fragment:** system-design.

# Online News Magazine — System Design (system scope)

> The owner's design of the whole system, recorded from the owner's answers in the Design room. Everything here is **OWNER-STATED** unless marked otherwise; points still open are marked **open** and listed in §9. Module internals are designed in each module's own `feature/` run. Template: Milestone 2 `system-design.template.md`.

## 1. Component map — SD-01

The components are the nine modules of `BUSINESS_ANALYSIS.md` §0.4, served by **one server** (not serverless) that clients reach over HTTP. Accounts is designed first.

**Design approach — one picture, not a pick per module** (OWNER-STATED 2026-12-18, NEWS-DEC-59): the whole system is built with **DDD** — a modular monolith whose modules are the bounded contexts already drawn (Accounts, Editorial, Engagement, …), each isolating its layers. DDD alone is almost never enough, so it is **combined** with these behaviours, which together form one picture: **request/response** (every client call), **event-driven** and **asynchronous processing** (in-process events, §3), **state-machine-centric** behaviour (items that move through states) and **scheduling** (time windows, §7). Why DDD: no need for microservices; the boundaries are already split; the owner's long, proven experience with DDD and layer isolation; the owner's development framework is built on DDD principles.

The Approach column below names, for each module, which of these behaviours it uses as confirmed by the owner (Q-D13, 2026-12-18).

| Component | Responsibility (one sentence, no "and") | Design approach | New / changed / reused | Provenance |
|-----------|------------------------------------------|-----------------|------------------------|------------|
| Accounts | Holds the operational truth about each person — their account, roles, Administrator level and block | Layered / hexagonal (DDD) · request/response (read by every module) | new | OWNER-STATED 2026-12-18 |
| Editorial | Everything before readers see an article — drafts, submitting, review with remarks, approval, scheduling, corrections, taking an article down; owns every decision about *whether and when* an article is published (from `BUSINESS_ANALYSIS.md` §0.4) | Layered / hexagonal (DDD) · state machine (an article's way from draft to published) · scheduled (48-hour windows) · raises events (article published) | new | OWNER-STATED 2026-12-18 (§0.4, Q-D13) |
| News feed | What readers see of published articles — the home page and its lead stories, breaking-news marking, sections, search, the archive and views; owns *how* published articles are presented (from `BUSINESS_ANALYSIS.md` §0.4) | Layered / hexagonal (DDD) · request/response | new | OWNER-STATED 2026-12-18 (§0.4, Q-D13) |
| User profile | Presents a person to others — name, picture, quick recognition — with their own settings (favourites, notification choices, interface settings such as light or dark mode); **every person has one, whatever their roles**, staff included | Layered / hexagonal (DDD) · request/response | new | OWNER-STATED 2026-12-18 |
| Content personalisation | Recommendations, made from the Reader's favourites (kept in User profile) and from their views and likes (from `BUSINESS_ANALYSIS.md` §0.4) | Layered / hexagonal (DDD) · request/response (serving) · scheduled (recommendations **computed ahead of time** — certain for the first version); recommendations computed on request need heavy computation and are **not planned for the one-week version**, a possible later mode | new | OWNER-STATED 2026-12-18 (§0.4, Q-D13) |
| Engagement | Comments, ratings and likes on published articles (from `BUSINESS_ANALYSIS.md` §0.4) | Layered / hexagonal (DDD) · request/response | new | OWNER-STATED 2026-12-18 (§0.4, Q-D13) |
| Notifications | Sending breaking news, digests, new articles from favourite authors and alerts to staff, as each Reader chose in their profile; magazine-wide notification settings (from `BUSINESS_ANALYSIS.md` §0.4) | Layered / hexagonal (DDD) · event-driven, asynchronous (receives article published) · scheduled **digests**: a daily digest gathering the previous day across the whole platform, small topic digests a few times a day, weekly and topic-based digests — the exact set is open-ended and decided in the Notifications run | new | OWNER-STATED 2026-12-18 (§0.4, Q-D13) |
| Subscription system | Access levels, packages, paying, the subscription owner (from `BUSINESS_ANALYSIS.md` §0.4) | Layered / hexagonal (DDD) · request/response · state machine (a plan is **active** or **expired** — simple, but a state machine still: the number of states does not decide whether one is needed) · scheduled (a plan's end moves the Reader to Free, `NEWS-BR-09`) | new | OWNER-STATED 2026-12-18 (§0.4, Q-D13) |
| Advertising | Advertisers' ads entered by the Administrator, and showing them to readers whose access level includes ads (from `BUSINESS_ANALYSIS.md` §0.4) | Layered / hexagonal (DDD) · request/response | new | OWNER-STATED 2026-12-18 (§0.4, Q-D13) |

**Accounts — how an account comes to exist** (OWNER-STATED 2026-12-18): a Visitor **signs up** and becomes a Reader; a **staff account (Author, Editor) is created only by an Administrator** — Authors and Editors never sign up on their own (NEWS-DEC-58). Turning a signed-up Reader into staff is **not handled** in the first version. The detailed rule is required in the Accounts run (PARK-010).

**Accounts vs. User profile** (OWNER-STATED 2026-12-18): Accounts carries the **operational** responsibility — the person's roles, the Administrator levels, blocking — and is the module almost every other module depends on; **Subscriptions works with Accounts, not with User profile**. User profile is how a person **shows up** to other people and keeps their **personal settings**. Accounts depends on no module (`NEWS-FR-02`).

**The block screen outlives the token** (OWNER-STATED 2026-12-18, PARK-008): the first time a blocked person is shown the block reason, the browser receives a long-lived **"blocked" mark**. While the mark is there, the magazine shows only the block reason — with or without a token, so a blocked person never turns back into a Visitor once the token expires or they sign out (`NEWS-BR-11`). Clearing the browser's data removes the mark: the accepted limit of NEWS-BTL-03. The mark ends when the blocked account is deleted, 3 months after the block (ACC-DEC-16, OWNER-STATED 2026-12-26). A block always has a valid reason, so this is not softened.

**System Administrators** (OWNER-STATED 2026-12-18, PARK-006): they never come from the app — the first one is created by a **seed script** when an environment is set up; the app refuses to create, change, block or delete any System Administrator (`NEWS-BR-23`). The script's details are left to the build.

**Accounts is a neutral provider** (OWNER-STATED 2026-12-18): it holds all the data about a person that other modules may need and offers it in one general form, **without being shaped for any particular module** and without knowing who uses it. Each module that integrates with Accounts takes what it needs. A change in a consumer never requires a change in Accounts. **Signing in** (OWNER-STATED 2026-12-18): people sign in with **email and password** only (Q-D9); the client then holds **one JWT** and sends it with every request — no access/refresh token pair. The token answers first, beyond doubt, **who the person is**; it also carries the account's **status** — **active or blocked**, nothing else — and the person's **roles** (OWNER-STATED, Q-D8, Q-D10). A token lives **24 hours**; then the person signs in again. **The server never trusts the token's status and roles** (OWNER-STATED, Q-D10): on every request it reads them from Accounts, so a block or a role change takes effect on the next request (`NEWS-BR-11`); the token's copy only serves the client (e.g. which buttons to show). The check reads Accounts through Accounts' own neutral query, never its store directly — where that check sits is carried forward to Architecture (§8).

**How modules talk: queries and events** (OWNER-STATED 2026-12-19, NEWS-DEC-60, revises Q-D7): modules communicate in two ways, each for its own job.
- **Queries, for current state:** a module asks the owning module for the data as it is now, at the moment it decides. Example: when an Author submits, Editorial reads the number of active Editors from Accounts and, if there is none, a staff alert is demanded (`NEWS-BR-03`). Decisions are never made on a copy that may be stale.
- **Events, for something that happened that another module must act on:** the owning module raises the event after saving, and the receivers act in their own boundary. Example: an account was created in Accounts, so Accounts raises `accounts.created` and User profile creates that person's profile. Raising an event makes Accounts depend on no module (`NEWS-FR-02`): it does not know who receives it.
- **A demand is also an event:** a module that needs work outside its boundary asks the module that owns that work, which completes it. Editorial demands a staff alert; **only Notifications sends anything** (C-01). Mixing these responsibilities would erase the domain boundaries.

**Deleting an account** (OWNER-STATED 2026-12-26, NEWS-DEC-71): Accounts raises `accounts.deleted` with the account ID only, and answers "deleted" when a module asks about that ID. Each module then does its own part in its own run: User profile erases the profile, Editorial shows "Former author", Engagement shows "deleted user". The details are in [`../accounts/system-design.md`](../accounts/system-design.md).

## 2. Boundaries, dependencies and features — SD-01, SD-05

**Boundaries**

| Boundary | Between | Kind | Handled by | Provenance |
|----------|---------|------|------------|------------|
| Client ↔ server | web client ↔ the server | transport · trust | HTTP in local development, HTTPS in every other environment; JSON in and out; every input validated; each request carries an idempotency key where it changes state (§7) and is rate-limited (§7) | OWNER-STATED |
| Server ↔ relational store | modules holding people data ↔ PostgreSQL | ownership | each module owns its own data; no module reads or writes another module's tables or collections — it asks that module (the DDD boundary rule, `NEWS-FR-01..03`, applied to storage) | OWNER-STATED 2026-12-19 |
| Server ↔ document store | modules holding content and activity ↔ MongoDB | ownership | each module owns its own data; no module reads or writes another module's tables or collections — it asks that module (the DDD boundary rule, `NEWS-FR-01..03`, applied to storage) | OWNER-STATED 2026-12-19 |
| Server ↔ file storage | documents such as contracts and certificates ↔ an AWS S3 bucket (LocalStack in local development) | ownership · trust | the bucket is **private**: files are reached only through the server, which checks who may open each one, and nothing is linked publicly; the owning module keeps each file's S3 key, owner, original name and upload time in its own store, written only after the upload succeeded | OWNER-STATED 2026-12-19 |

**External dependencies**

| Dependency | Needed by (component) | Failure story | Provenance |
|------------|-----------------------|---------------|------------|
| PostgreSQL | Accounts, User profile (account, user and settings data, blocks — Q-D2) | Status and roles cannot be read, so every request that needs a person fails with an explicit error (503); nothing is half-saved. Whether Visitors keep reading published articles meanwhile depends on how the databases are distributed, decided later (PARK-013) | OWNER-STATED |
| MongoDB | Editorial, Engagement and others (articles, reviews, interactions, other actions) | Articles, comments, ratings and likes are unavailable and those requests fail with an explicit error (503); sign-in, profiles and account management keep working; a scheduled job that cannot reach it acts at its next run and records nothing in between | OWNER-STATED |
| AWS S3 (LocalStack locally) | the modules that keep documents (contracts, certificates) | Uploading or opening a document fails with an explicit error; everything else keeps working; no record points to a file that was never stored | OWNER-STATED |
| Email and push delivery | Notifications | A failed send is retried automatically with growing delays for up to 24 hours; a send that still fails is set aside, never dropped, and raises a CloudWatch alarm (locally, an error in the log); the action that caused it stands (consistency rule, §3) | OWNER-STATED 2026-12-19 |

OWNER-STATED 2026-12-19 — **common rule for an unavailable dependency:** no retries inside a request, no fallback copies, no half-done writes; the requester gets an explicit error and the failure is logged with the request ID. **Every component and external service has its own health check, run every hour** (§7).

**Features** (OWNER-STATED 2026-12-19): one flag per module, one module per flag. **Accounts has no flag** — it is the foundation and cannot be switched off. While a flag is off, the module's data is **retained** untouched and hidden, nothing is deleted, and switching it back on restores everything.

| Feature | Boundary (folder / module) | Flag (exactly one) | Disabled path for its data (ignore / migrate / retain) |
|---------|----------------------------|--------------------|--------------------------------------------------------|
| News feed | News feed module | `FEATURE_NEWS_FEED` | retain — kept untouched and hidden; its endpoints answer an explicit "not available" error; start: on |
| Content personalisation | Content personalisation module | `FEATURE_PERSONALISATION` | retain — kept untouched and hidden; its endpoints answer an explicit "not available" error; start: on |
| User profile | User profile module | `FEATURE_USER_PROFILE` | retain — kept untouched and hidden; its endpoints answer an explicit "not available" error; start: on |
| Subscription system | Subscription system module | `FEATURE_SUBSCRIPTIONS` | retain — kept untouched and hidden; its endpoints answer an explicit "not available" error; start: **off** until shipped (ships last) — meanwhile every Reader counts as Free and no article is exclusive (BRU-13) |
| Notifications | Notifications module | `FEATURE_NOTIFICATIONS` | retain — kept untouched and hidden; its endpoints answer an explicit "not available" error; start: on |
| Engagement | Engagement module | `FEATURE_ENGAGEMENT` | retain — kept untouched and hidden; its endpoints answer an explicit "not available" error; start: on |
| Editorial | Editorial module | `FEATURE_EDITORIAL` | retain — kept untouched and hidden; its endpoints answer an explicit "not available" error; start: on |
| Advertising | Advertising module | `FEATURE_ADVERTISING` | retain — kept untouched and hidden; its endpoints answer an explicit "not available" error; start: **off** until shipped (ships last) — meanwhile nobody sees ads |

## 3. Data & control flow — SD-01

| # | From | To | What | Sync / async | Provenance |
|---|------|----|------|--------------|------------|
| 1 | web client | server | every request and response, as JSON over HTTP(S) | sync | OWNER-STATED |
| 2 | Editorial | Notifications | an article was published, so readers who follow that kind of article are told | async (event) | OWNER-STATED |
| 3 | any module | Accounts | reads the current data about a person (roles, Administrator level, block, active Editor count) when it needs it | sync (read) | OWNER-STATED |
| 4 | Editorial | Notifications | demands a staff alert (an Editor's review window missed; no active Editor), which Notifications sends to the Administrators and the Author | async (event) | OWNER-STATED 2026-12-19 (C-01) |
| 5 | Accounts | User profile | `accounts.created`: an account was created, so User profile creates that person's profile | async (event) | OWNER-STATED 2026-12-19 (C-03) |
| 6 | Accounts | User profile | `accounts.deleted`: an account was deleted, so User profile erases that person's profile | async (event) | OWNER-STATED 2026-12-26 (NEWS-DEC-71) |

**Editor count drops to 1 or 0** (PARK-001, OWNER-STATED 2026-12-18 — no design beyond the requirements): Editorial reads the active Editor count from Accounts at the moment it decides (submit, approve, a scheduled 48-hour job), so no stored count can go stale; the outcomes are those of `NEWS-BR-03` and `NEWS-BR-22` (lone Editor publishes marked; no Editor: articles wait, Administrator and Author told, clock paused).

The system is **partly event-driven**: some modules learn of changes through in-process events, the rest through direct requests (OWNER-STATED).

**Failure inside a request** (PARK-003, OWNER-STATED 2026-12-18): when one request passes through several modules (A → B → C) and B fails, the chain stops there and **the error is carried to the end of the request**: nothing after B acts as if B had succeeded, and the requester gets B's error as an explicit message (see Errors, §7).

**Consistency rule** (OWNER-STATED 2026-12-19, NEWS-DEC-61 — no trade-offs: the system state stays consistent whatever happens to module A or B):
- **A passed, B failed (A tells B through an event):**
  - **Transactional outbox:** A saves its change and the event in its own store **in one transaction**, so an event is never lost after A succeeds and never exists if A failed.
  - **Reliable delivery:** an in-process dispatcher hands each stored event to its receivers and **retries a failing receiver automatically, with growing delays for up to 24 hours**, so B eventually completes.
  - **Idempotent receivers:** every event has an ID; a receiver that already handled it does nothing, so retries never duplicate (no second profile, no second email).
  - **Last resort:** an event still failing after 24 hours is set aside, never dropped, and raises a **CloudWatch alarm** (locally, an error in the log).
- **A failed, B passed:**
  - **Through an event:** impossible — B only reacts to an event that exists, and it exists only if A's transaction committed.
  - **Inside one request (saga with compensation):** every step that changes data across a module boundary has a matching **undo**. When a later step fails, the steps already done are undone in reverse order, then the error is carried to the requester.

In one sentence: a change and its announcement are saved together, deliveries are retried until they succeed, receivers ignore repeats, and a cross-module request either completes fully or undoes what it did. How the outbox is stored and how the dispatcher runs is carried forward to Architecture (§8, PARK-014).

## 4. Invariants and their guardians — SD-01

Each invariant has **one guardian**: the module that owns what the rule protects, and therefore the only place that checks it. A rule about content lives in the module that owns the content; the per-request account check (§1) only answers who the person is and whether they are blocked (OWNER-STATED 2026-12-18, I-8 option A).

| Invariant | Guardian (a component in §1) | Held on every path because | Source | Provenance |
|-----------|------------------------------|----------------------------|--------|------------|
| **I-1** An article reaches readers only after someone other than its author approves it; the one exception is a lone Editor's articles, which carry the staff-only mark | Editorial | only Editorial publishes, and it checks approver ≠ author and the active Editor count at that moment | `NEWS-BR-01`, `NEWS-BR-03` | OWNER-STATED 2026-12-18 |
| **I-2** Only Editorial changes an article's state (draft → submitted → returned / approved → scheduled / published → taken down) | Editorial | the article's state machine lives in Editorial alone; other modules only read the state | `NEWS-BR-14` | OWNER-STATED 2026-12-18 |
| **I-3** An Editor returns remarks and never changes an article's text | Editorial | the review action accepts remarks only, never a text change | `NEWS-BR-02` | OWNER-STATED 2026-12-18 |
| **I-4** A submitted article gets a decision within 48 hours, or the miss is recorded and the Administrators are warned | Editorial | a scheduled job fires when each window ends (§7 Scheduling) | `NEWS-BR-22` | OWNER-STATED 2026-12-18 |
| **I-5** The Administrator role is never combined with Editor or Author | Accounts | roles are granted only through Accounts, which refuses the combination | `NEWS-BR-05` | OWNER-STATED 2026-12-18 |
| **I-6** Only an Administrator makes someone staff; System Administrators never come from the app | Accounts | staff accounts are created only by an Administrator in Accounts; System Administrators come from a seed script | `NEWS-BR-13`, `NEWS-BR-23`, NEWS-DEC-58 | OWNER-STATED 2026-12-18 |
| **I-7** A blocked person can do nothing but see the block reason | Accounts | Accounts holds the status, read on every request by the per-request check; the browser mark covers a missing token (§1) | `NEWS-BR-11` | OWNER-STATED 2026-12-18 |
| **I-8a** The Administrator never touches content — an Administrator's action on an article is refused with an explicit error and changes nothing | Editorial | each content module guards itself on every content action, not a central route list (option A) | `NEWS-BR-04` | OWNER-STATED 2026-12-18 (option A) |
| **I-8b** The Administrator never touches content — an Administrator's action on a comment, rating or like is refused with an explicit error and changes nothing | Engagement | each content module guards itself on every content action, not a central route list (option A) | `NEWS-BR-04` | OWNER-STATED 2026-12-18 (option A) |
| **I-9** Access levels exist only for Readers; every new Reader starts at Free; an expired plan returns to Free | Subscription system | levels are held only by Subscriptions; a scheduled job ends each plan | `NEWS-BR-09`, `NEWS-BR-20` | OWNER-STATED 2026-12-18 |
| **I-10** Staff, and readers whose access level excludes ads, never see ads | Advertising | Advertising reads roles from Accounts and the level from Subscriptions before showing any ad | `NEWS-BR-21`, BRU-17 | OWNER-STATED 2026-12-18 |
| **I-11a** Only published, not taken-down articles are shown to readers | News feed | News feed reads the published state from Editorial for every listing | `NEWS-BR-15` | OWNER-STATED 2026-12-18 (confirmed) |
| **I-11b** Only published, not taken-down articles are commented on, rated or liked | Engagement | Engagement reads the published state from Editorial before accepting any interaction | `NEWS-BR-16` | OWNER-STATED 2026-12-18 (confirmed) |
| **I-12** A Reader gets only the notifications they chose | Notifications | Notifications reads each Reader's choices from User profile before sending | `NEWS-BR-19` | OWNER-STATED 2026-12-18 |
| **I-13** Every person has exactly one profile, whatever their roles | User profile | User profile creates the profile when it receives `accounts.created`; the profile is identified by the account ID, so a repeated event never makes a second one, and delivery is retried until it succeeds (C-03, consistency rule §3) | PARK-011 | OWNER-STATED 2026-12-18 (Q-D14) |
| **I-14** Only the person changes their own profile and settings (name, picture, favourites, notification choices, light / dark mode, saved articles) | User profile | every change is checked against the requester's identity | `NEWS-BR-18` | OWNER-STATED 2026-12-18 (Q-D14) |
| **I-15** A person's name and picture have one source: wherever shown (e.g. with a comment) they come from User profile, never copied and edited elsewhere | User profile | other modules read them from User profile when showing them | NEWS-DEC-39 | OWNER-STATED 2026-12-18 (Q-D14) |
| **I-16** A saved article that was taken down is no longer offered to the Reader as readable | User profile | User profile reads from News feed whether each saved article still exists | `NEWS-BR-18`, `BUSINESS_ANALYSIS.md` §0.5 | OWNER-STATED 2026-12-18 (Q-D14) |

## 5. Effects and events — SD-08

**Effect order**

| # | Use-case | Effect | Failure semantics if the next step crashes |
|---|----------|--------|--------------------------------------------|
| 1 | Publish an article | Save the publication | Nothing published and no event saved (one transaction with the event); the Editor gets the error |
| 2 | Publish an article | Raise "article published" (saved with the publication, outbox) | The publication stands; a failing receiver (e.g. Notifications) is retried for up to 24 hours, then set aside with a CloudWatch alarm (consistency rule, §3) |
| 1 | Create an account | Save the account (sign-up, or by an Administrator) | Nothing created and no event saved (one transaction with the event); the requester gets the error |
| 2 | Create an account | Raise `accounts.created` (saved with the account, outbox) | The account stands; User profile is retried for up to 24 hours, then the event is set aside with a CloudWatch alarm (consistency rule, §3) |
| 1 | Delete an account | Erase the account's personal data | Nothing erased and no event saved (one transaction with the event); the requester gets the error |
| 2 | Delete an account | Raise `accounts.deleted` (saved with the deletion, outbox) | The deletion stands; User profile is retried for up to 24 hours, then the event is set aside with a CloudWatch alarm (consistency rule, §3) |

**Events**

| Event | Carries | Contract version | Provenance |
|-------|---------|------------------|------------|
| Article published | article ID, author, section and topics, breaking-news mark, publication time — enough for Notifications to choose the readers who follow it without reading Editorial's data | v1 | OWNER-STATED 2026-12-19 |
| `accounts.created` | account ID, roles, creation time — the data User profile needs to create the profile | v1 | OWNER-STATED 2026-12-19 (C-03) |
| `accounts.deleted` | account ID, deletion time — no personal data | v1 | OWNER-STATED 2026-12-26 (NEWS-DEC-71) |
| Staff alert demanded | the reason (review window missed / no active Editor), article ID, who must be told (the Administrators, the Author), time | v1 | OWNER-STATED 2026-12-19 (C-01) |

**Scheduled actions** (OWNER-STATED): time windows are enforced by **system schedulers** that do an action at a set time — e.g. the Editor's 48-hour review window (`NEWS-BR-22`).

## 6. Seams under test — SD-06

OWNER-STATED 2026-12-19 — written down before any test exists.

| Seam | Between | Real or faked in tests | Why the test sits here |
|------|---------|------------------------|------------------------|
| Clock | scheduled jobs (48-hour windows, plan end, digests, idempotency-key expiry) ↔ real time | faked | a test can move time 48 hours instead of waiting |
| File storage | modules keeping documents ↔ S3 | faked, or LocalStack | no real bucket in tests |
| Outgoing messages | Notifications ↔ email / push delivery | faked | tests see what would be sent without sending it |
| PostgreSQL, MongoDB | modules ↔ their stores | real, in a throwaway test instance | faking a database hides real errors |
| Accounts' read | other modules ↔ Accounts' query | real inside the one server; faked only in a module's own unit tests | modules depend on Accounts' neutral data, not on its internals |

## 7. Patterns & components inventory — SD-01, SD-09

Nothing is built yet, so "Seen at" is empty for every row.

**Patterns** (cross-cutting conventions, OWNER-STATED 2026-12-18)

| Concern | The project's pattern | Seen at | Provenance |
|---------|-----------------------|---------|------------|
| Runtime | One long-running server, not serverless functions: the magazine's work is many small, split interactions (requests, reviews, comments), not heavy one-off computations | — | OWNER-STATED |
| Transport | HTTP locally, HTTPS in every other environment, for client ↔ server | — | OWNER-STATED |
| Persistence | Two stores by kind of data: **PostgreSQL** for people data (users, accounts, settings), where safety of personal and sensitive data matters more than speed; **MongoDB** for content and activity (articles, reviews, interactions, other actions; reviews confirmed 2026-12-18), where speed matters. **Blocks (bans) live in PostgreSQL** with Accounts: they are sensitive and change rarely, unlike comments | — | OWNER-STATED |
| Documents | Contracts, certificates and similar files in an **AWS S3 bucket**; **LocalStack** stands in for AWS in local development | — | OWNER-STATED |
| Idempotency | Every state-changing request carries an `Idempotency-Key` header. The client creates the key **once per request** and reuses it on every retry of that request until it succeeds, so the request stays traceable as one. The server keeps each key with its response for **24 hours** and replays that response to a repeat (e.g. a Reader taps "send comment" again after a freeze: the comment is posted once). The same key with a **different body** is refused while the key is kept | — | OWNER-STATED |
| Rate limiting | One limit **per client**, shared across every endpoint, in the first version | — | OWNER-STATED |
| Data contracts | JSON in and out; field names in camelCase on server and client; the status code follows the **outcome**, not the method (e.g. 201 created, 400/422 invalid input, 403 not allowed or blocked, 409 same idempotency key with a different body, 429 rate limit) | — | OWNER-STATED |
| API addressing | `{baseUrl}/v{N}/{module}/…` — the version first, then the module (e.g. `/v1/accounts/…`, `/v1/subscriptions/…`, `/v1/engagement/…`). Paths name **resources, never verbs**: the HTTP method is the verb (e.g. `PUT /v1/accounts/{accountId}/roles` sets roles; `POST /v1/accounts/{accountId}/blocks` blocks a person, the body carrying the reason; `POST /v1/editorial/articles/{articleId}/approvals` approves) | — | OWNER-STATED |
| Headers | Plain header names, no `X-` prefix required (e.g. `Idempotency-Key`); `X-Request-Id`, a widely used name, may keep its prefix. **Both are kept and do different jobs:** `X-Request-Id` traces one request through the logs; `Idempotency-Key` deduplicates repeats of a state-changing request | — | OWNER-STATED |
| Scheduling | Dynamic scheduling is a general facility: the system tracks which action must happen at which time — windows, expiries, TTLs (e.g. a plan's end, a kept idempotency key) — and acts then. Dynamically scheduled jobs act when a time window ends — e.g. when an Editor's 48 hours pass with no approval and no remarks, the miss is recorded and the Administrators are warned, so a sanction can follow (`NEWS-BR-22`; the sanctions themselves are NEWS-Q-17). No data-retention rules (how long data is kept) in the first version | — | OWNER-STATED |
| Events | Partly event-driven, **inside the one server** through the language's own event mechanism (an in-process event emitter) — no message broker; e.g. a published article triggers notifications to readers who follow its kind; a created account triggers its profile. Modules talk by queries (current state) and events (something happened, or work demanded from another module) — NEWS-DEC-60. Events are saved with the action (outbox), delivered with retries for up to 24 hours to idempotent receivers; cross-module requests use sagas with undo steps (consistency rule, §3, NEWS-DEC-61) | — | OWNER-STATED |
| Errors | Every failure — input validation, external services, and the rest — returns an explicit message the requester's kind of user understands | — | OWNER-STATED |
| Logging & tracing | Every part of the server is traceable through logs; status changes of records are traceable too; levels INFO, WARNING, ERROR and more, with outputs configured by the infrastructure; no sensitive data in logs; each entry has a short text title plus a JSON body; every entry carries the request ID (`X-Request-Id`). **Readability goal:** in CloudWatch every entry folds and unfolds as one whole JSON object, never cut into separate rows; locally it is printed as pretty JSON | — | OWNER-STATED |
| Health checks | Every system component and every external service (PostgreSQL, MongoDB, S3) has **its own health check, run every hour**. A failed check raises a **CloudWatch alarm**; locally, where there is no CloudWatch, it is written to the log as an error (Q-D15) | — | OWNER-STATED 2026-12-19 |
| Scaling | Not designed: out of scope for a one-week build | — | OWNER-STATED |

## 8. Carried forward to Architecture — SD-09

- **Corrections touching layering, ports, or the model boundary** (DSN-010): the per-request account check and the database distribution, below.
- **Per-request account check (Q-D10):** every request reads the person's status and roles from Accounts. Architecture decides where this check sits and how it calls Accounts without the presentation layer reaching a database directly (PARK-012).
- **Outbox and dispatcher (PARK-014):** where each module's outbox is stored (PostgreSQL or MongoDB, with its own data), how the in-process dispatcher reads it and schedules retries, and where set-aside events are kept.
- **Database distribution (PARK-013):** how PostgreSQL and MongoDB are distributed, and whether Visitors keep reading published articles while PostgreSQL is down.

## 9. Open points

| ID | Open point | Raised | Status |
|----|-----------|--------|--------|
| Q-D1 | An Administrator creating a staff member's account is not in `NEWS-BR-13` (it has the Administrator *appointing* an existing account). Requirement for the Accounts run, or an Escape to Requirements now? | 2026-12-18 | resolved 2026-12-18 — staff accounts are created only by an Administrator (NEWS-DEC-58); required in the Accounts run (PARK-010) |
| Q-D2 | Blocks are an Accounts concern (`NEWS-BR-11`, a person is an account), yet listed for MongoDB with activity data. Which store holds a block? | 2026-12-18 | resolved 2026-12-18 — PostgreSQL, with Accounts |
| Q-D3 | Header naming: the `X-` prefix vs. plain names such as `Idempotency-Key` | 2026-12-18 | resolved 2026-12-18 — plain names; `X-Request-Id` may keep its prefix |
| Q-D4 | "Global" rate limit: one limit per client applied to every endpoint, or one shared limit for all clients? | 2026-12-18 | resolved 2026-12-18 — one limit per client, shared across endpoints |
| Q-D5 | Contracts and certificates: PostgreSQL or a bucket? | 2026-12-18 | resolved 2026-12-18 — AWS S3, LocalStack locally |
| Q-D7 | Does Accounts also announce changes as events (account created, roles changed, person blocked, account deleted), or do modules only read from Accounts when they need to? | 2026-12-18 | resolved 2026-12-18 — read only; Accounts announces nothing (PARK-004 dropped). **Revised 2026-12-19** (NEWS-DEC-60): queries for current state, events for what happened — Accounts raises `accounts.created` |
| Q-D8 | With one JWT and no refresh token: is the block and role check read from Accounts on every request (proposed), and how long does a token live? | 2026-12-18 | resolved 2026-12-18 — the token carries identity first, then status and roles; it lives 24 hours |
| Q-D10 | Status and roles in the token go stale until it expires (a person blocked after signing in still holds "active"). Does the server trust the token for them, or check Accounts on each request? What does "inactive" mean, as distinct from blocked? | 2026-12-18 | resolved 2026-12-18 — Accounts checked on every request; an account is only active or blocked (no "inactive") |
| Q-D9 | How do people sign in: email and password only, or also through providers such as Google? | 2026-12-18 | resolved 2026-12-18 — email and password only |
| Q-D11 | When the receiver of an in-process event fails (e.g. Notifications fails after an article is published): does the action that raised the event fail with it, or does it stand while the failure is logged? | 2026-12-18 | resolved 2026-12-18 — events only after saving; the action stands and the failure is logged in full for a manual replay. **Revised 2026-12-19** (NEWS-DEC-61): automatic retries replace the manual replay |
| Q-D12 | PARK-008: once a blocked person signs out (or their 24-hour token expires), the browser holds no token. How does `NEWS-BR-11` ("still sees only the reason, cannot read any article") hold? | 2026-12-18 | resolved 2026-12-18 — a long-lived "blocked" mark in the browser |
| Q-D13 | Each module's behaviours in §1 are derived from decisions so far (e.g. Editorial: state machine, scheduled, raises events; Notifications: event-driven). Correct or complete them; module responsibilities beyond Accounts and User profile are still open | 2026-12-18 | resolved 2026-12-18 — behaviours confirmed by the owner; the seven remaining responsibilities copied from `BUSINESS_ANALYSIS.md` §0.4 at the owner's request; detail belongs to each module's run |
| Q-D14 | User profile invariants I-13..I-16 (§4) were proposed after the owner noted User profile guarded nothing: confirm or correct | 2026-12-18 | resolved 2026-12-18 — all four confirmed |
| Q-D15 | When an hourly health check fails, who is told (e.g. the Administrators, an alert in CloudWatch) and how? | 2026-12-19 | resolved 2026-12-19 — a CloudWatch alarm; locally, an error in the log |
| Q-D16 | Validation corrections C-01..C-03 (`pass-component-fit`, `pass-boundary-integrity`, `pass-invariant-safety`) | 2026-12-19 | resolved 2026-12-19 — all accepted; C-03 settled by an `accounts.created` event, revising Q-D7 (NEWS-DEC-60) |
| Q-D17 | A receiver that fails leaves another module's state behind (e.g. no profile until a manual replay). Accept the gap, add a backstop, or a common pattern? | 2026-12-19 | resolved 2026-12-19 — a common consistency rule: outbox, retries with growing delays for up to 24 hours, idempotent receivers, sagas with undo steps (NEWS-DEC-61) |
| Q-D6 | Events: carried inside the one server, or through a message broker; and what happens when the receiving module is down (PARK-003) | 2026-12-18 | resolved 2026-12-18 — in-process events; receiver failures settled under Q-D11 (PARK-003 closed) |
