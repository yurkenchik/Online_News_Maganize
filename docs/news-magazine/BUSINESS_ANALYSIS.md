> **Status:** draft · **Feature:** NEWS · **Fragment:** BUSINESS_ANALYSIS.
> **Created:** 2026-12-15 · **Last updated at:** 2026-12-26 · **Last updated by:** yurkenchik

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

Superseded by the build order in §0.6 (NEWS-DEC-33), after the module map grew to nine modules.

### 0.4 Module map (system scope)

The assignment's grouping (§0.1) is the starting point. The owner moved functions between modules and added modules for work that had no owner (NEWS-DEC-14, -15, -25..28).

| # | Module | Owns | Source |
|---|--------|------|--------|
| M1 | News feed | what readers see of published articles: the home page and its lead stories, breaking-news marking, sections, search, the archive, and **views** (which articles a reader opened) | VERIFIED (assignment p. 8) |
| M2 | Content personalisation | recommendations, made from the Reader's favourites (kept in User profile, NEWS-DEC-45) and from their views and likes | VERIFIED (assignment p. 8) · narrowed (OWNER-STATED 2026-12-16) |
| M3 | User profile | the reader's profile: their public identity (name and picture shown with their comments); **every per-Reader setting** — favourite topics, sections and authors, newsletter and push sign-up and which notifications they receive — and the one page where the Reader sees them all; saved articles. Sign-in details stay with Accounts (NEWS-DEC-31) | VERIFIED (assignment p. 8) · OWNER-STATED 2026-12-16 (NEWS-DEC-39, NEWS-DEC-45) |
| M4 | Subscription system | access levels, packages, paying, the subscription owner | VERIFIED (assignment p. 8) |
| M5 | Notifications | sending breaking news, the daily digest, new articles from favourite authors and alerts to staff (BRU-09), as each Reader chose in their profile; magazine-wide notification settings (e.g. when the digest is sent) | VERIFIED (assignment p. 8) · OWNER-STATED 2026-12-16 (NEWS-DEC-45) |
| M6 | Engagement | comments, ratings and likes on published articles | OWNER-STATED 2026-12-16 |
| M7 | Editorial | everything before readers see an article: drafts, submitting, review with remarks, approval, scheduling, corrections, taking an article down | OWNER-STATED 2026-12-16 |
| M8 | Accounts | signing up, holding and combining roles, appointing staff, blocking, deleting an account | OWNER-STATED 2026-12-16 |
| M9 | Advertising | advertisers' ads entered by the Administrator, and showing them to readers whose access level includes ads | OWNER-STATED 2026-12-16 |

OWNER-STATED 2026-12-16 — the M1 / M7 boundary: Editorial owns every decision about *whether and when* an article is published (including corrections and taking it down); News feed owns *how* published articles are presented (lead stories, breaking news, sections).

How the modules communicate is a Design question (PARK-003); what one module must know from another is listed in §0.5.

### 0.5 Module dependencies (what a module must know, not how)

**Accounts is the foundation:** every module depends on it, because no module can work without knowing who a person is and which roles they hold — OWNER-STATED 2026-12-16. Accounts itself depends on no other module: it only tells the others what changed — OWNER-STATED 2026-12-16.

OWNER-STATED 2026-12-16 — the other dependencies:

| Module | Needs to know | From |
|--------|---------------|------|
| News feed | which articles are published, and which were taken down | Editorial |
| News feed | whether a reader may open an exclusive article — only once Subscriptions exists; until then no article is exclusive (BRU-13) | Subscriptions |
| Personalisation | published articles; what a reader viewed | News feed |
| Personalisation | a reader's likes and ratings | Engagement |
| Engagement | that an article is published; whether the person wrote it | Editorial |
| Notifications | new and breaking articles | Editorial, News feed |
| Notifications | which notifications a Reader chose; their favourite authors and topics (NEWS-DEC-45) | User profile |
| Notifications | how many active Editors there are | Accounts |
| Advertising | whether a reader's access level includes ads | Subscriptions |
| User profile | that a saved article still exists | News feed |
| Personalisation | a Reader's favourite topics, sections and authors (NEWS-DEC-45) | User profile |
| Engagement | a Reader's name and picture, shown with their comments (NEWS-DEC-39) | User profile |

How the modules communicate is a Design question (PARK-003, PARK-004). Each module's own run describes its responsibilities in more detail.

### 0.6 First usable version and build order

**Anchor — the first usable version: Accounts → Editorial → News feed** (OWNER-STATED 2026-12-16). With these three the core chain works end to end: an Author writes, an Editor approves, a reader finds and reads the article. Every later module is built on this anchor.

After the anchor, each module is built only after the modules it depends on (§0.5); Subscriptions and Advertising come last, together (ads only make sense next to what removes them; money comes last, NEWS-DEC-03). The exact order is chosen when the next module run starts — OWNER-STATED 2026-12-16 (NEWS-DEC-46).

**Deadline 2026-12-30** — OWNER-STATED 2026-12-26 (NEWS-DEC-70): every module is built in a thin form. After Accounts come two combined runs: Editorial with News feed, then the other modules in their simplest form (payment simulated, notifications shown inside the application).

## 1. Actors, roles and access levels

> Terms as defined in `CONTEXT.md`: an **Actor** is a live person as the business sees them; a **Role** is a settled responsibility split; an **Access level** says what a Reader may read. Model agreed with the owner on 2026-12-15 (NEWS-DEC-07).

### 1.1 Actors (live people only)

| Actor | Goal | Holds role(s) | Source |
|-------|------|---------------|--------|
| Reader (person) | stay informed; follow topics and authors | Visitor (before sign-up) · Reader | VERIFIED (assignment p. 8) |
| Author | publish their writing under their name | Author · may also hold Reader | VERIFIED (assignment p. 8, "favourite authors") · the magazine's own staff, appointed by the Administrator (OWNER-STATED 2026-12-16) |
| Editor | decide what is published, when, and how it is presented | Editor · may also hold Author | OWNER-STATED 2026-12-15 |
| Administrator | keep the magazine running as a business and a service | Human Administrator or System Administrator | VERIFIED (assignment p. 2) · two levels OWNER-STATED 2026-12-16 (NEWS-DEC-47) |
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
| **Author** | the content of their own articles | write and revise their own articles · submit them for review · revise them against the Editor's remarks and resubmit · see the status of their own articles | publish anything, including their own article (BRU-01) |
| **Editor** | what readers see, and when | see §1.3.1 | manage people, roles, settings, access levels or ads · change an author's text (BRU-07) · approve their own article (BRU-01) |
| **Human Administrator** | the running of the magazine | manage people and their roles (except Administrators) · block a person who keeps breaking the rules · manage the magazine's settings · enter and manage ads · manage access levels | create, change, approve, publish or moderate content, sections included (BRU-02) · appoint, remove or block any Administrator (BRU-14) |
| **System Administrator** | the Administrators | everything a Human Administrator may · appoint, remove and block Human Administrators | the same content limits (BRU-02) · be created, changed, removed or blocked through the application: that is done outside it (BRU-14) |

OWNER-STATED 2026-12-15, except where §1.3.1 says otherwise.

#### 1.3.1 Editor responsibilities

OWNER-STATED 2026-12-15 — confirmed (NEWS-DEC-09):

1. **Publication:** approve an author's article for publication, now or at a chosen time, or return it to the author with a list of remarks · take a published article down · approve an author's correction to a published article before readers see it.
2. **Presentation:** decide which sections the magazine has · choose which stories lead the home page · mark a published article as breaking news, which alerts readers.
3. **Comment moderation:** hide comments that break the magazine's rules. Blocking the reader who wrote them is the Administrator's (BRU-08).

An Editor may also write: one person may hold Editor and Author, so the magazine does not need separate accounts for editors who write. Their own articles go through another Editor (BRU-01), except in a magazine with exactly one active Editor (BRU-09).

#### 1.3.2 Administrator vs Editor

OWNER-STATED 2026-12-15 — the split of responsibility domains between the two roles:

| | Administrator | Editor |
|---|---|---|
| Acts on | people, money, settings | articles, sections and comments |
| Question they answer | *Who may do what, and how does the magazine run?* | *What do readers see, and when?* |
| People | create accounts, give and take away roles, block a rule-breaking reader | — |
| Business | manage access levels, enter advertisers' ads, magazine settings | — |
| Publication | — | approve (now or at a chosen time) or return with remarks; take down; approve corrections |
| Presentation | — | sections, front page leads, breaking news |
| Reader contributions | block the *person* | hide the *comment* |

Why two roles: the Administrator hands out roles. If they could also publish, one person could create an author account and publish with no one checking. Keeping the two apart means the person who controls access never controls content, and the reverse.

### 1.4 Access levels

Access levels apply **only to the Reader role** (OWNER-STATED 2026-12-15). Visitors have none; what they may do is fixed by their role. Staff roles (Author, Editor, Administrator) have none either: they see what their work needs. A person who is also a Reader has an access level through that Reader role, but staff never see ads, whatever that level (BRU-17). Subscriptions deals only with Readers' access levels, never with staff roles (NEWS-DEC-51).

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

System level only: the backbone use case of each module and the use cases that cross modules. Each module's run details its own. OWNER-STATED 2026-12-16 (the module walk and Round 1).

| ID | Use case | Primary actor | Trigger | Outcome | Requirement(s) |
|----|----------|---------------|---------|---------|----------------|
| UC-01 | Publish an article | Author, Editor | an Author submits an article | readers can find and read it after an Editor approves it | NEWS-BR-01, NEWS-BR-02, NEWS-BR-03, NEWS-BR-12, NEWS-BR-14, NEWS-BR-22 |
| UC-02 | Staff the magazine | Administrator | a person joins or leaves the staff | they can or can no longer act as Author, Editor or Human Administrator | NEWS-BR-04, NEWS-BR-05, NEWS-BR-13, NEWS-BR-23 |
| UC-03 | Sign up | Visitor | a Visitor wants to take part | they become a Reader at Free | NEWS-BR-06, NEWS-BR-09, NEWS-BR-13 |
| UC-04 | Find and read articles | Visitor, Reader | a reader opens the magazine | they read published articles | NEWS-BR-12, NEWS-BR-15 |
| UC-05 | Take part in a discussion | Reader | a Reader reacts to an article | their comment, rating or like is recorded | NEWS-BR-07, NEWS-BR-16 |
| UC-06 | Moderate | Editor, Administrator | a comment or a person breaks the rules | the comment is hidden, or the person blocked | NEWS-BR-11 |
| UC-07 | Personalise the magazine | Reader | a Reader chooses favourites | they get recommendations | NEWS-BR-17 |
| UC-08 | Save an article for later | Reader | a Reader saves an article | it is in their saved articles | NEWS-BR-18 |
| UC-09 | Get notified | Reader | something the Reader chose happens | they get the notification | NEWS-BR-19 |
| UC-10 | Upgrade access | Reader | a Reader takes a paid access level | no ads, exclusive articles | NEWS-BR-09, NEWS-BR-20 |
| UC-11 | Give a group access | Corporate client | the owner manages members | members read at the Corporate level | NEWS-BR-10 (deferred, NEWS-DEC-52) |
| UC-12 | Show ads | Administrator | an advertiser's ad is entered | readers whose level includes ads see it | NEWS-BR-21 |

## 3. Acceptance criteria (Given / When / Then)

OWNER-STATED 2026-12-16..17 — each use case's main scenario, taken from the requirements it lists in §2. The full criteria, edge cases included, are written once in `REQUIREMENTS.md`; module-internal criteria live in each module's workspace.

### UC-01 Publish an article
Given an Author submits an article, When an Editor approves it within 48 hours, Then readers can find and read it at its publication time (NEWS-BR-01, NEWS-BR-22).

### UC-02 Staff the magazine
Given a person joining the staff, When the Administrator creates their account as Author or Editor, or a System Administrator creates it as Human Administrator (NEWS-DEC-58, ACC-BR-05), Then they can act in that role, and never as Administrator together with Editor or Author (NEWS-BR-05, NEWS-BR-13, NEWS-BR-23).

### UC-03 Sign up
Given a Visitor, When they sign up, Then they have an account and are a Reader at Free, without paying (NEWS-BR-09, NEWS-BR-13).

### UC-04 Find and read articles
Given published articles, When a reader opens the home page, a section, the archive or a search, Then they find and read the matching articles (NEWS-BR-15).

### UC-05 Take part in a discussion
Given a Reader and a published article by someone else, When they comment, rate or like it, Then the comment is shown and the rating and like are counted (NEWS-BR-07, NEWS-BR-16).

### UC-06 Moderate
Given a comment or a person breaking the rules, When an Editor hides the comment, or an allowed Administrator blocks the person with a reason, Then readers no longer see the comment, or the person sees only the reason for the block (NEWS-BR-11).

### UC-07 Personalise the magazine
Given a Reader who chose favourites in their profile, When they ask for recommendations, Then they get published articles related to their favourites, views and likes (NEWS-BR-17).

### UC-08 Save an article for later
Given a Reader, When they save a published article, Then they find it among their saved articles in their profile (NEWS-BR-18).

### UC-09 Get notified
Given a Reader who chose notifications in their profile, When something they chose happens, Then they receive it, and nothing they did not choose (NEWS-BR-19).

### UC-10 Upgrade access
Given a Reader at Free, When they take a paid access level, Then they see no ads and can open exclusive articles while it lasts (NEWS-BR-20).

### UC-11 Give a group access (deferred, NEWS-DEC-52)
Given the owner of a Corporate subscription below its member limit, When they add a member, Then that person reads at the Corporate access level — draft only, settled in a later run (NEWS-Q-15).

### UC-12 Show ads
Given an ad entered by the Administrator, When a Visitor or a Reader at Free reads the magazine, Then they can see it, while staff and paid Readers never do (NEWS-BR-21).

## 4. Business rules

Only rules that are not a single module's (see `CONTEXT.md`: Module rule vs Cross-module rule).

| ID | Rule | Source |
|----|------|--------|
| BRU-01 | No one approves their own article: an author's article is approved by an Editor, and an Editor's own article by another Editor. The only exception is a magazine with exactly one active Editor (BRU-09). | OWNER-STATED 2026-12-15 |
| BRU-02 | The Administrator does not touch content: they do not create, change, approve, publish or moderate it. | OWNER-STATED 2026-12-15 |
| BRU-03 | Access levels belong only to the Reader role; every new Reader starts at Free. | OWNER-STATED 2026-12-15 |
| BRU-04 | Only live people are actors; external systems never hold a role. | OWNER-STATED 2026-12-15 |
| BRU-05 | Only the owner of a Corporate subscription may add or remove its members, and never beyond its member limit. | OWNER-STATED 2026-12-15 |
| BRU-06 | The Administrator role is never held together with Editor or Author by one person. Editor + Author, and any role + Reader, are allowed. | OWNER-STATED 2026-12-15 |
| BRU-07 | An Editor never changes an author's text. They return it with a list of remarks; the author revises and resubmits, as in a common review. | OWNER-STATED 2026-12-15 |
| BRU-08 | Hiding a comment is the Editor's decision; blocking the reader who wrote it is the Administrator's. | OWNER-STATED 2026-12-15 |
| BRU-09 | How an Editor's own article is reviewed depends on how many **active Editors** the magazine has. **Two or more:** Editors review each other's articles. **Exactly one:** that Editor's own articles are published without review, marked as such, and reviewed after publication, within 48 hours, once a second Editor exists (OWNER-STATED 2026-12-16; what happens when that is missed is NEWS-Q-16). **None:** articles wait in review, and the Administrator and the Author are told that the magazine has no active Editor (Authors are staff and should know why their article waits; NEWS-DEC-38). Why: a magazine with one Editor is at launch and must still be able to publish, but nothing may escape review for good. | OWNER-STATED 2026-12-15 |
| BRU-10 | A person holding several roles never switches between them: all their roles apply at once, and the article decides which one counts. On their own article a person acts as its Author; on anyone else's, as a Reader. An Author may comment on their own article but may not rate it. | OWNER-STATED 2026-12-16 |
| BRU-11 | Authors are the magazine's own staff, appointed by the Administrator. They never pay to write; plans and access levels exist only for Readers. | OWNER-STATED 2026-12-16 |
| BRU-12 | An Editor decides on a submitted article — approves it or returns it with remarks — within 48 hours of its submission. A missed deadline is recorded, and the Editor faces sanctions or an individual review (details: NEWS-Q-17). The 48 hours are paused while the magazine has no active Editor. Why: the Author should not wait long, and readers should get news while it is fresh. | OWNER-STATED 2026-12-16 |
| BRU-13 | Until the Subscription module exists, no article is exclusive and there is no gradation: Readers have no access levels, and every published article is open to everyone. Why: the first usable version (Accounts → Editorial → News feed) has no Subscriptions, so nothing can decide who may open an exclusive article. | OWNER-STATED 2026-12-16 |
| BRU-14 | The Administrator role has two levels. A **System Administrator** may do everything a **Human Administrator** may, and also appoint, remove and block Human Administrators; a Human Administrator never acts on any Administrator. No System Administrator is created, changed, removed or blocked through the application in the first version. Every rule about "the Administrator" (BRU-02, BRU-06) holds for both levels. | OWNER-STATED 2026-12-16 |
| BRU-15 | Blocking is total, with no exceptions: a blocked person has no access to the platform, whatever roles they hold — Reader, Author, Editor or Administrator. Every block carries a reason, and the blocked person sees only that reason, also after signing out in the same browser; another browser or device cannot be stopped (NEWS-BTL-03). | OWNER-STATED 2026-12-16 · 2026-12-17 (NEWS-DEC-55) |
| BRU-16 | The "published without review" mark (BRU-09) is visible to staff only, never to Visitors or Readers: readers are not told about the magazine's internal processes. | OWNER-STATED 2026-12-16 |
| BRU-17 | Visitors see ads, like Readers at Free. Anyone holding a staff role (Author, Editor or Administrator) never sees ads, even if they are also a Reader at Free. | OWNER-STATED 2026-12-17 (narration; NEWS-DEC-51) |

## 5. Non-functional requirements

None at system scope — OWNER-STATED 2026-12-16. This run establishes the backbone (modules, responsibilities, how they depend on each other, the anchor); each module sets its own quality targets in its own run. The system's resilience when the Editor count drops is parked for Design (PARK-001).

## 6. Scope boundaries

- **In scope:** the nine modules of §0.4 (the assignment's five, regrouped, plus Engagement, Editorial, Accounts and Advertising) and the general requirements of §0.1 — VERIFIED (assignment) · OWNER-STATED 2026-12-16.
- **Minimum slice:** Accounts → Editorial → News feed (§0.6).
- **Out of scope:** real payment processing — ASSUMED ⏳ (coursework; to be confirmed at M4) · a self-service area for advertisers: they are actors without a role, and their ads are entered by the Administrator — OWNER-STATED 2026-12-15.
- **Good-to-have** — OWNER-STATED 2026-12-17 (NEWS-DEC-53): an **Administrator page for managing people** and a **violation system** (recording rule violations, acting on them). Not required; built only if the planned flow is finished with time to spare. Parked for the roadmap (PARK-007).
- **Good-to-have** — OWNER-STATED 2026-12-17 (NEWS-DEC-55): a **support message form** through which a blocked person writes to the Human Administrators. Built only if the planned flow is finished with time to spare; until then the block screen shows only the reason. Parked for the roadmap (PARK-009).
- **Deferred:**
  - **NEWS-BR-10, the Corporate owner's work** — OWNER-STATED 2026-12-17 (NEWS-DEC-52, NEWS-Q-15): deferred to a later run because it reaches beyond Subscriptions. Draft kept for that run: *only a Corporate subscription's owner adds or removes its members, within its member limit; every member is a Reader at the Corporate access level; a non-owner's change and an addition beyond the limit are refused.*
  - **Cross-module rules** (see `CONTEXT.md`) — OWNER-STATED 2026-12-16: shaped when the module runs start, not here. Topics known so far, so the module runs agree on them: *a reader deletes their account* (touches M3, M4, M5, M6) · *an article is taken down* (touches M1, M2, M3 saved articles, M5, M6).
  - **Target audience / positioning** — OWNER-STATED 2026-12-15: the first hypothesis (former print-magazine readers who reject algorithmic feeds; professionals who research trends) was rejected by the owner. Comes back when the module walk shows whose value each feature serves.
  - **Subscription tiers** — sketch kept, not adopted (ASSUMED ⏳): Free with ads (news + a monthly allowance of analysis pieces) · Premium (no ads, analysis and exclusives, full archive) · Student (Premium at a discount, eligibility checked) · Corporate (team seats managed by the subscription owner, §1.5). Owner agreed with the direction. Trigger: M4, after M1–M3 and M5 are settled.
