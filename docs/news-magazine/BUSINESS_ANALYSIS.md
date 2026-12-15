> **Status:** draft · **Feature:** NEWS · **Fragment:** BUSINESS_ANALYSIS.
> **Created:** 2026-12-15 · **Last updated at:** 2026-12-15 · **Last updated by:** yurkenchik

# Online News Magazine — Business Analysis (system scope)

> Who uses the capability, what they do with it, and the rules it must obey (DOC-010). Produced in Milestone 1 — it feeds `REQUIREMENTS.md` (each use case becomes one or more `NEWS-BR-NN`) and the use-case model. Every claim carries a provenance mark.
>
> **System scope.** This is the umbrella analysis of the whole system: the module map, the actors and roles shared across modules, cross-module business rules and scope. Each business module (and later, any smaller feature split out of it) gets its own workspace and its own detailed analysis — see `DECISIONS.md` NEWS-DEC-06.
>
> **Draft state:** §0 (source) and §6 (scope) are filled. §1–§5 hold only system-level content, filled from the owner's answers to the sharp questions — the AI does not author the scenarios.

## 0. Source and framing

### 0.1 The assignment

VERIFIED 2026-12-15 — `~/Downloads/Telegram Desktop/kursova_DPZSP.pdf` (coursework instructions, «Документування програмного забезпечення та шаблони проектування», Lviv Polytechnic, 2025), variant **Проєкт 10 – Новинна онлайн газета**, p. 8. Translated:

> Build a web application that implements a modern online newspaper. Users have access to news articles, analysis, topical sections and an archive of publications. The feed is personalised; there are subscriptions and comments.

| # | Module | Functions stated by the assignment |
|---|--------|-------------------------------------|
| M1 | News feed | Home page with the latest publications · sections (politics, economy, culture, sport, technology, …) · search by keyword, author or date |
| M2 | Content personalisation | Favourite topics and sections · recommendations based on views and likes |
| M3 | User profile | Newsletter and push-notification sign-up · commenting on and rating articles · saved articles to read later |
| M4 | Subscription system | Free access with ads · paid subscription without ads and with exclusive articles · special packages (e.g. student, corporate) |
| M5 | Notifications | Breaking news · daily news digest · new articles from favourite authors |

General requirements for every variant (same PDF, p. 2), VERIFIED 2026-12-15: domain analysis + Use Case diagram · UML class diagram of the whole system · GoF patterns (GRASP / SOLID credited) · data stored in a database · a REST approach with a working web UI · an **admin part** to manage the main entities and settings · the project on GitHub with its own commit history · a README on how to run it.

### 0.2 What the project is

OWNER-STATED 2026-12-15 — a coursework task, not a commercial product. It is still to be built with **simulated business intent**: every feature must serve an actor and a reason, so the system is not a set of CRUD endpoints without meaning.

### 0.3 Working order

OWNER-STATED 2026-12-15 — establish the main functionality first; **monetisation (M4) comes last**, because a subscription system cannot be designed before what it gates is known.

ASSUMED ⏳ — order in which the module workspaces are analysed: M1 News feed → M2 Personalisation → M3 User profile → M5 Notifications → M4 Subscriptions. Rationale: each module consumes the one before it (personalisation ranks the feed; the profile holds the preferences; notifications deliver feed content to profiles; subscriptions gate all of them).

## 1. Actors, roles and access levels

> Terms as defined in `CONTEXT.md`: an **Actor** is a live person as the business sees them; a **Role** is a settled responsibility split; an **Access level** says what a Reader may read. Model agreed with the owner on 2026-12-15 (NEWS-DEC-07).

### 1.1 Actors (live people only)

| Actor | Goal | Holds role(s) | Source |
|-------|------|---------------|--------|
| Reader (person) | stay informed; follow topics and authors | Visitor (before sign-up) · Reader | VERIFIED (assignment p. 8) |
| Author | publish their writing under their name | Author | VERIFIED (assignment p. 8, "favourite authors") |
| Editor | decide what is published, when, and how it is presented | Editor | OWNER-STATED 2026-12-15 |
| Administrator | keep the magazine running as a business and a service | Administrator | VERIFIED (assignment p. 2) |
| Corporate client | give a group of people paid access | Reader (as the owner of a Corporate subscription) | VERIFIED (assignment p. 8, "corporate package") |
| Advertiser | show ads to free readers | **no role**: their ads are entered by the Administrator | OWNER-STATED 2026-12-15 |

Only live people are actors (OWNER-STATED 2026-12-15).

### 1.2 External systems (not actors, never hold a role)

| External system | Why it matters to the business |
|-----------------|--------------------------------|
| Payment provider | takes payment for subscriptions; its failures have business consequences (Subscription module) |
| Email / push delivery | carries newsletters, digests and alerts to readers (Notifications module) |

OWNER-STATED 2026-12-15.

### 1.3 Roles

| Role | Responsibility | May | May not |
|------|----------------|-----|---------|
| **Visitor** | none: the role of anyone without an account | read freely available content, browse sections and the archive, search; sees ads; sign up | comment, rate, save articles, set preferences, receive personal notifications |
| **Reader** | their own reading and their own contributions | everything a Visitor may · comment and rate articles · save articles for later · choose favourite topics, sections and authors · choose which notifications to receive · hold an access level (§1.4) | write or publish articles |
| **Author** | the content of their own articles | write and revise their own articles · submit them for review · revise after they are returned · see the status of their own articles | publish anything, including their own article (BRU-01) |
| **Editor** | what readers see, and when | see §1.3.1 | manage users, roles, sections, settings or ads |
| **Administrator** | the running of the magazine | manage people and their roles · manage the magazine's settings · enter and manage ads · manage access levels | create, change, approve, publish or moderate content (BRU-02) |

OWNER-STATED 2026-12-15, except where §1.3.1 says otherwise.

#### 1.3.1 Editor responsibilities (proposed — awaiting the owner's confirmation)

ASSUMED ⏳ — the owner keeps the Editor role on condition that these responsibilities are clear and accepted:

1. **Review:** approve an author's submitted article, or return it to the author with remarks.
2. **Publish:** publish an approved article immediately or at a chosen time; take a published article down.
3. **Corrections:** approve an author's correction to an already published article before readers see it.
4. **Breaking news:** mark a published article as breaking news, which alerts readers.
5. **Front page:** choose which stories lead the home page.
6. **Comments:** hide or remove comments that break the magazine's rules.

### 1.4 Access levels

Access levels apply **only to the Reader role** (OWNER-STATED 2026-12-15). Visitors have none; what they may do is fixed by their role. Staff roles (Author, Editor, Administrator) have none either: they see what their work needs. A person who is also a Reader has an access level through that Reader role.

| Access level | Meaning (at this stage) |
|--------------|-------------------------|
| **Free** | the default for every Reader: free access with ads — VERIFIED (assignment p. 8) |
| **Premium** | paid: no ads, exclusive articles — VERIFIED (assignment p. 8) |
| **Student** | a special package — VERIFIED (assignment p. 8) |
| **Corporate** | a special package for a group — VERIFIED (assignment p. 8) |

What each level contains, what it costs and who qualifies is decided in the Subscription module (NEWS-DEC-03).

### 1.5 Subscription owner

The **subscription owner** is a relation between one person and one subscription, not a role: it is the person who pays for that subscription. The owner of a Corporate subscription may invite and remove members, up to its member limit; every member is a Reader at the Corporate access level (OWNER-STATED 2026-12-15). Details are decided in the Subscription module.

## 2. Use cases

Pending — system level only: one line per module naming its primary use cases, each detailed in the module's own workspace.

## 3. Acceptance criteria (Given / When / Then)

Pending — only for use cases that cross modules; module-internal criteria live in the module workspace.

## 4. Business rules

Only rules that hold across modules.

| ID | Rule | Source |
|----|------|--------|
| BRU-01 | An author cannot publish their own article; publishing is an Editor's decision. | OWNER-STATED 2026-12-15 |
| BRU-02 | The Administrator does not touch content: they do not create, change, approve, publish or moderate it. | OWNER-STATED 2026-12-15 |
| BRU-03 | Access levels belong only to the Reader role; every new Reader starts at Free. | OWNER-STATED 2026-12-15 |
| BRU-04 | Only live people are actors; external systems never hold a role. | OWNER-STATED 2026-12-15 |
| BRU-05 | Only the owner of a Corporate subscription may add or remove its members, and never beyond its member limit. | OWNER-STATED 2026-12-15 |

## 5. Non-functional requirements

Pending.

## 6. Scope boundaries

- **In scope:** the five modules M1–M5 of §0.1 and the general requirements of §0.1 — VERIFIED (assignment).
- **Out of scope:** real payment processing — ASSUMED ⏳ (coursework; to be confirmed at M4) · a self-service area for advertisers: they are actors without a role, and their ads are entered by the Administrator — OWNER-STATED 2026-12-15.
- **Deferred:**
  - **Target audience / positioning** — OWNER-STATED 2026-12-15: the first hypothesis (former print-magazine readers who reject algorithmic feeds; professionals who research trends) was rejected by the owner. Comes back when the module walk shows whose value each feature serves.
  - **Subscription tiers** — sketch kept, not adopted (ASSUMED ⏳): Free with ads (news + a monthly allowance of analysis pieces) · Premium (no ads, analysis and exclusives, full archive) · Student (Premium at a discount, eligibility checked) · Corporate (team seats managed by the subscription owner, §1.5). Owner agreed with the direction. Trigger: M4, after M1–M3 and M5 are settled.
