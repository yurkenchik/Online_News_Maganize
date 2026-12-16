> **Status:** draft · **Feature:** NEWS · **Fragment:** REQUIREMENTS.
> **Created:** 2026-12-16 · **Last updated at:** 2026-12-16 · **Last updated by:** yurkenchik

# Online News Magazine — Requirements (system scope)

- **Feature Code:** `NEWS` (system scope; each module will declare its own code in its own workspace)
- **Author / owner:** yurkenchik
- **Status:** draft
- **Last updated at:** 2026-12-16

---

## 0. Summary

The online news magazine (coursework variant 10) is built as nine modules (`BUSINESS_ANALYSIS.md` §0.4), with Accounts as the foundation and **Accounts → Editorial → News feed** as the first usable version. This document holds only the **system-scope** requirements: the rules that no single module owns (who may do what across the magazine, how an article reaches readers) and the structural properties the module map implies. Everything inside one module is required in that module's own workspace.

**About the predicted outcomes.** This is coursework with simulated business intent (NEWS-DEC-04). There is no live magazine, so there is no baseline yet: every outcome below is ASSUMED ⏳, measured over the demo data of the first usable version, and each one names the result that would prove it failed.

---

## 1. Business Requirements (`NEWS-BR-NN`)

### NEWS-BR-01: An article reaches readers only after someone other than its author approves it
Readers can rely on every published article having been checked by a second person. An Author's article is approved by an Editor; an Editor's own article by another Editor (BRU-01). The single exception is NEWS-BR-03.
- **Owner:** yurkenchik
- **Beneficiary:** Reader (trust in what they read); the magazine (no unchecked publication)
- **Invariant:** for every published article, the approver is not its author, unless it is marked as published without review (NEWS-BR-03).
- **Acceptance:**
  - Given an Author submits an article, When no Editor has approved it, Then neither a Visitor nor a Reader can find or open it.
  - Given an Editor approves an Author's article, When its publication time comes, Then readers can find and open it.
  - Given a magazine with two or more active Editors, When an Editor tries to approve their own article, Then the approval is refused and the article stays in review.
- **Predicted outcome:** metric: share of published articles approved by someone other than their author, not counting those marked as published without review · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: the first 30 days of the first usable version, over its demo data · attribution: every publication is counted, none sampled · instrument: NEWS-FR-04 · falsifier: one published article approved by its own author without the NEWS-BR-03 mark.
- **Tests:** `NEWS-BR-01-E2E-TST-01` (unapproved article invisible), `NEWS-BR-01-E2E-TST-02` (approved article visible at its publication time), `NEWS-BR-01-E2E-TST-03` (self-approval refused)
- **Linked to:** `NEWS-DEC-08`, `NEWS-DEC-10`, `NEWS-DEC-13`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-02: An Editor returns an article with a list of remarks and never changes its text
The author stays accountable for every word published under their name (BRU-07). Review works like a common review: remarks go back, the author revises and resubmits.
- **Owner:** yurkenchik
- **Beneficiary:** Author (keeps authorship); Reader (the byline is true)
- **Invariant:** the published text of an article is only ever written by its author.
- **Acceptance:**
  - Given an article in review, When the Editor returns it, Then the author receives it with one or more remarks and can revise and resubmit it.
  - Given an article in review, When an Editor tries to change its text, Then the change is refused.
  - Given an article returned with remarks, When the author resubmits it, Then it is back in review with the previous remarks still visible to the author and the Editor.
- **Predicted outcome:** metric: share of published articles whose text was changed by anyone but their author · baseline: none, new system (ASSUMED ⏳) · target: 0% · window: the first 30 days of the first usable version · attribution: every published article is counted · instrument: NEWS-FR-04 · falsifier: one published article with a text change made by someone other than its author.
- **Tests:** `NEWS-BR-02-E2E-TST-01` (return with remarks), `NEWS-BR-02-E2E-TST-02` (Editor text change refused), `NEWS-BR-02-E2E-TST-03` (resubmission keeps remarks)
- **Linked to:** `NEWS-DEC-11`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-03: A magazine with one active Editor can still publish that Editor's articles, but never unchecked for good
A magazine at launch may have a single Editor; it must still be able to publish (BRU-09). An active Editor holds the role and is not blocked.
- **Owner:** yurkenchik
- **Beneficiary:** the magazine at launch (can publish); Reader (nothing stays unreviewed for good)
- **Invariant:** every article published without review carries that mark until a second active Editor has reviewed it.
- **Acceptance:**
  - Given exactly one active Editor, When that Editor publishes their own article, Then it is published and marked as published without review.
  - Given articles marked as published without review, When a second active Editor exists, Then those articles go to the second Editor for review after publication.
  - Given no active Editor, When an Author submits an article, Then it waits in review, and the Administrator is told that the magazine has no Editor.
  - Given a blocked Editor, When active Editors are counted, Then the blocked Editor does not count.
- **Predicted outcome:** metric: share of articles marked as published without review that are reviewed within 7 days of a second active Editor existing · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: the first 30 days after a second Editor is appointed in the demo data · attribution: every marked article is counted · instrument: NEWS-FR-04 · falsifier: one marked article still unreviewed 7 days after a second active Editor exists.
- **Tests:** `NEWS-BR-03-E2E-TST-01` (lone Editor publishes, marked), `NEWS-BR-03-E2E-TST-02` (review after publication once a second Editor exists), `NEWS-BR-03-E2E-TST-03` (no Editor: article waits, Administrator told), `NEWS-BR-03-E2E-TST-04` (blocked Editor not counted)
- **Linked to:** `NEWS-DEC-13`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-04: The Administrator never touches content
The person who controls access never controls content (BRU-02): the Administrator does not create, change, approve, publish or moderate articles, sections or comments.
- **Owner:** yurkenchik
- **Beneficiary:** the magazine (no single all-powerful account)
- **Invariant:** no content action is ever recorded with the Administrator as its actor.
- **Acceptance:**
  - Given the Administrator, When they try to create, change, approve, publish or take down an article, Then the action is refused.
  - Given the Administrator, When they try to create or remove a section, or hide a comment, Then the action is refused.
- **Predicted outcome:** metric: number of content actions performed by an Administrator · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: the first 30 days of the first usable version · attribution: every content action is counted · instrument: NEWS-FR-04 · falsifier: one content action recorded with the Administrator as actor.
- **Tests:** `NEWS-BR-04-E2E-TST-01` (article actions refused), `NEWS-BR-04-E2E-TST-02` (section and comment actions refused)
- **Linked to:** `NEWS-DEC-09`, `NEWS-DEC-12`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-05: The Administrator role is never combined with Editor or Author
One person cannot both hand out roles and produce or approve content (BRU-06). Editor + Author is allowed, and any role may be combined with Reader.
- **Owner:** yurkenchik
- **Beneficiary:** the magazine (BRU-02 cannot be bypassed by one person)
- **Invariant:** no person holds Administrator together with Editor or Author.
- **Acceptance:**
  - Given a person who holds Administrator, When they are given Editor or Author, Then the assignment is refused.
  - Given a person who holds Editor or Author, When they are given Administrator, Then the assignment is refused.
  - Given an Editor, When they are given Author, or any staff member is given Reader, Then the assignment succeeds.
- **Predicted outcome:** metric: number of people holding Administrator together with Editor or Author · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: the first 30 days of the first usable version · attribution: every role assignment is counted · instrument: NEWS-FR-04 · falsifier: one such person at any time.
- **Tests:** `NEWS-BR-05-E2E-TST-01` (Administrator + content role refused, both directions), `NEWS-BR-05-E2E-TST-02` (allowed combinations succeed)
- **Linked to:** `NEWS-DEC-10`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-06: A Visitor reads freely; taking part needs an account
Anyone can read freely available content, browse sections and the archive, and search, without signing up. Commenting, rating, liking, saving articles, setting preferences and receiving personal notifications need an account (Reader).
- **Owner:** yurkenchik
- **Beneficiary:** Visitor (reads without friction); the magazine (a reason to sign up)
- **Invariant:** every comment, rating, like, saved article, preference and notification subscription belongs to a Reader account.
- **Acceptance:**
  - Given a Visitor, When they open freely available content, browse a section or the archive, or search, Then it works without signing up.
  - Given a Visitor, When they try to comment, rate, like, save an article, set a preference or sign up for notifications, Then they are asked to sign up or sign in, and nothing is recorded.
- **Predicted outcome:** metric: share of Visitors who sign up after being asked to, when trying to take part · baseline: none, new system (ASSUMED ⏳) · target: at least 20% · window: the first 30 days of the first usable version with Engagement, over demo sessions · attribution: sign-ups that directly follow a refused action · instrument: NEWS-FR-04 · falsifier: under 5%, meaning the line between Visitor and Reader does not motivate signing up.
- **Tests:** `NEWS-BR-06-E2E-TST-01` (Visitor reading works), `NEWS-BR-06-E2E-TST-02` (Visitor participation asks to sign up, records nothing)
- **Linked to:** `NEWS-DEC-07`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-07: A person's roles all apply at once, and the article decides which one counts
Nobody switches between roles (BRU-10). On their own article a person acts as its Author; on anyone else's, as a Reader. An Author may comment on their own article but may not rate it.
- **Owner:** yurkenchik
- **Beneficiary:** staff who also read (one account, no modes); Reader (ratings are not inflated by authors)
- **Invariant:** no article carries a rating from its own author.
- **Acceptance:**
  - Given an Author who is also a Reader, When they open another author's article, Then they can comment, rate and like it as any Reader at their own access level.
  - Given an Author, When they comment on their own article, Then the comment is posted.
  - Given an Author, When they try to rate their own article, Then the rating is refused.
- **Predicted outcome:** metric: number of ratings given by an article's own author · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: the first 30 days with Engagement · attribution: every rating is counted · instrument: NEWS-FR-04 · falsifier: one self-rating recorded.
- **Tests:** `NEWS-BR-07-E2E-TST-01` (Author acts as Reader on others' articles), `NEWS-BR-07-E2E-TST-02` (comment on own article allowed), `NEWS-BR-07-E2E-TST-03` (rating own article refused)
- **Linked to:** `NEWS-DEC-21`, `NEWS-DEC-22`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-08: Access levels and plans exist only for Readers
What someone may read and whether they see ads is decided by an access level, which only the Reader role has (BRU-03, BRU-11). Staff see what their work needs; Authors never pay to write.
- **Owner:** yurkenchik
- **Beneficiary:** Reader (a clear offer); staff (never billed)
- **Invariant:** every access level and every plan belongs to a Reader role.
- **Acceptance:**
  - Given a person with only staff roles, When their access is checked, Then they have no access level and are never offered a plan.
  - Given a staff member who is also a Reader, When they read another author's article, Then their Reader access level applies.
- **Predicted outcome:** metric: number of access levels or plans held by a role other than Reader · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: the first 30 days with Subscriptions · attribution: every access level is counted · instrument: NEWS-FR-04 · falsifier: one access level or plan attached to a staff role.
- **Tests:** `NEWS-BR-08-E2E-TST-01` (staff without access level), `NEWS-BR-08-E2E-TST-02` (staff reading as Reader)
- **Linked to:** `NEWS-DEC-07`, `NEWS-DEC-23`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-09: Every new Reader starts at the Free access level
Signing up never requires paying (BRU-03): a new Reader gets free access with ads.
- **Owner:** yurkenchik
- **Beneficiary:** Visitor becoming a Reader (no payment barrier)
- **Invariant:** a Reader without an active paid plan is at Free.
- **Acceptance:**
  - Given a Visitor, When they sign up, Then they are a Reader at the Free access level, without paying.
  - Given a Reader whose paid plan ends, When their access is checked, Then they are at Free.
- **Predicted outcome:** metric: share of new Readers at Free right after signing up · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: the first 30 days of the first usable version · attribution: every sign-up is counted · instrument: NEWS-FR-04 · falsifier: one new Reader without an access level, or asked to pay at sign-up.
- **Tests:** `NEWS-BR-09-E2E-TST-01` (sign-up gives Free), `NEWS-BR-09-E2E-TST-02` (ended plan falls back to Free)
- **Linked to:** `NEWS-DEC-07`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-10: Only a Corporate subscription's owner adds or removes its members, within its member limit
The person who pays for a Corporate subscription decides who gets access through it (BRU-05). Every member is a Reader at the Corporate access level.
- **Owner:** yurkenchik
- **Beneficiary:** Corporate client (controls who their payment covers)
- **Invariant:** the number of members never exceeds the subscription's member limit.
- **Acceptance:**
  - Given the owner of a Corporate subscription below its limit, When they add a member, Then that person becomes a Reader at the Corporate access level.
  - Given a Corporate subscription at its limit, When the owner adds another member, Then the addition is refused.
  - Given a member who is not the owner, When they try to add or remove members, Then the action is refused.
- **Predicted outcome:** metric: number of Corporate subscriptions above their member limit, and member changes made by non-owners · baseline: none, new system (ASSUMED ⏳) · target: 0 and 0 · window: the first 30 days with Subscriptions · attribution: every member change is counted · instrument: NEWS-FR-04 · falsifier: either count above 0.
- **Tests:** `NEWS-BR-10-E2E-TST-01` (owner adds within limit), `NEWS-BR-10-E2E-TST-02` (limit enforced), `NEWS-BR-10-E2E-TST-03` (non-owner refused)
- **Linked to:** `NEWS-DEC-07`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-11: The Editor hides a comment; the Administrator blocks the person
A comment is content and a person is an account (BRU-08): each decision belongs to the role that acts on it.
- **Owner:** yurkenchik
- **Beneficiary:** Reader (a readable discussion); the magazine (clear accountability)
- **Invariant:** every hidden comment was hidden by an Editor; every blocked person was blocked by the Administrator.
- **Acceptance:**
  - Given a comment that breaks the magazine's rules, When an Editor hides it, Then readers no longer see it.
  - Given a Reader who keeps breaking the rules, When the Administrator blocks them, Then they can no longer comment, rate or like.
  - Given an Editor, When they try to block a person, Then the action is refused; Given the Administrator, When they try to hide a comment, Then the action is refused.
- **Predicted outcome:** metric: number of comment hides not done by an Editor, and blocks not done by the Administrator · baseline: none, new system (ASSUMED ⏳) · target: 0 and 0 · window: the first 30 days with Engagement · attribution: every moderation action is counted · instrument: NEWS-FR-04 · falsifier: either count above 0.
- **Tests:** `NEWS-BR-11-E2E-TST-01` (Editor hides a comment), `NEWS-BR-11-E2E-TST-02` (Administrator blocks a person), `NEWS-BR-11-E2E-TST-03` (each refused the other's action)
- **Linked to:** `NEWS-DEC-09`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-BR-12: The first usable version delivers the core chain end to end
With only Accounts, Editorial and News feed, an Author writes an article, an Editor approves it, and a reader finds and reads it.
- **Owner:** yurkenchik
- **Beneficiary:** every actor: this is the magazine's core value, and the anchor every later module builds on
- **Invariant:** the core chain never depends on a module outside the anchor.
- **Acceptance:**
  - Given only Accounts, Editorial and News feed exist, When an Author writes and submits an article and an Editor approves it, Then a Visitor finds it on the home page, in its section and by search, and can read it.
- **Predicted outcome:** metric: share of approved articles that readers can find and open at their publication time · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: the first 30 days of the first usable version · attribution: every approved article is counted · instrument: NEWS-FR-04 · falsifier: one approved article that readers cannot find after its publication time.
- **Tests:** `NEWS-BR-12-E2E-TST-01` (the core chain with only the anchor modules)
- **Linked to:** `NEWS-DEC-33`
- **Re-validation:** R1 ⏳ · R2 ⏳

---

## 2. Technical / Functional Requirements (`NEWS-FR-NN`)

### NEWS-FR-01: Every function lives in the one module the module map assigns it to
The responsibilities in `BUSINESS_ANALYSIS.md` §0.4 are a property of the system: each function is implemented in exactly one module, the one that owns it.
- **Owner:** yurkenchik
- **Acceptance:** an automated architecture check finds no function implemented outside its owning module and none implemented in two modules.
- **Predicted property:** 0 ownership violations reported by the architecture check on every build · falsifier: one violation.
- **Tests:** `NEWS-FR-01-UNIT-TST-01`
- **Linked to:** `NEWS-DEC-25`, `NEWS-DEC-26`, `NEWS-DEC-27`, `NEWS-DEC-32`, `NEWS-BR-12`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-FR-02: Accounts depends on no other module
Accounts is the foundation every module depends on, and depends on nothing itself.
- **Owner:** yurkenchik
- **Acceptance:** an automated architecture check finds no dependency from Accounts on any other module.
- **Predicted property:** 0 outgoing module dependencies from Accounts on every build · falsifier: one such dependency.
- **Tests:** `NEWS-FR-02-UNIT-TST-01`
- **Linked to:** `NEWS-DEC-29`, `NEWS-DEC-31`, `NEWS-BR-12`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-FR-03: Modules depend on each other only as the dependency map allows
A module uses another only where `BUSINESS_ANALYSIS.md` §0.5 says it needs to know something from it.
- **Owner:** yurkenchik
- **Acceptance:** an automated architecture check finds no module dependency that is absent from the dependency map.
- **Predicted property:** 0 undeclared module dependencies on every build · falsifier: one undeclared dependency.
- **Tests:** `NEWS-FR-03-UNIT-TST-01`
- **Linked to:** `NEWS-DEC-32`, `NEWS-BR-12`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-FR-04: Every publication, role change and moderation action is recorded with who did it and when
The predicted outcomes of NEWS-BR-01…11 can only be measured if each of these actions leaves a record of its actor and time.
- **Owner:** yurkenchik
- **Acceptance:** for every approval, publication, publication without review, return with remarks, text change, role assignment, block, comment hide, rating and member change, a record exists naming the actor, the action, its subject and the time.
- **Predicted property:** 100% of these actions have a record; 0 records without an actor · falsifier: one action without a record, or one record without an actor.
- **Tests:** `NEWS-FR-04-INT-TST-01`
- **Linked to:** `NEWS-BR-01`, `NEWS-BR-02`, `NEWS-BR-03`, `NEWS-BR-04`, `NEWS-BR-05`, `NEWS-BR-06`, `NEWS-BR-07`, `NEWS-BR-08`, `NEWS-BR-09`, `NEWS-BR-10`, `NEWS-BR-11`
- **Re-validation:** R1 ⏳ · R2 ⏳

### NEWS-FR-05: The anchor modules work without any later module
Accounts, Editorial and News feed run and pass their tests while Engagement, User profile, Personalisation, Notifications, Subscriptions and Advertising are absent.
- **Owner:** yurkenchik
- **Acceptance:** the anchor modules' full test suite passes in a build that contains only Accounts, Editorial and News feed.
- **Predicted property:** that build passes 100% of the anchor tests · falsifier: one anchor test fails only because a later module is missing.
- **Tests:** `NEWS-FR-05-INT-TST-01`
- **Linked to:** `NEWS-DEC-33`, `NEWS-BR-12`
- **Re-validation:** R1 ⏳ · R2 ⏳

---

## 3. Decisions (`NEWS-DEC-NN`)

The decision log lives in [`DECISIONS.md`](./DECISIONS.md) (`NEWS-DEC-01`…`NEWS-DEC-33`); it is not repeated here, so there is one source of truth.

---

## 4. Bottlenecks & risks (`NEWS-BTL-NN`)

None logged at system scope. Items for later rooms are parked: PARK-001 (keep working when the Editor count drops), PARK-002 (where readers see notification settings), PARK-003 (how modules communicate), PARK-004 (Accounts announces changes).

---

## 5. Re-validation ledger

| Requirement | R1 Value | R2 Feasibility | R3 Adversarial | State |
|-------------|:--------:|:--------------:|:--------------:|-------|
| `NEWS-BR-01` | ⏳ | — | — | Drafted |
| `NEWS-BR-02` | ⏳ | — | — | Drafted |
| `NEWS-BR-03` | ⏳ | — | — | Drafted |
| `NEWS-BR-04` | ⏳ | — | — | Drafted |
| `NEWS-BR-05` | ⏳ | — | — | Drafted |
| `NEWS-BR-06` | ⏳ | — | — | Drafted |
| `NEWS-BR-07` | ⏳ | — | — | Drafted |
| `NEWS-BR-08` | ⏳ | — | — | Drafted |
| `NEWS-BR-09` | ⏳ | — | — | Drafted |
| `NEWS-BR-10` | ⏳ | — | — | Drafted |
| `NEWS-BR-11` | ⏳ | — | — | Drafted |
| `NEWS-BR-12` | ⏳ | — | — | Drafted |
| `NEWS-FR-01` | ⏳ | — | — | Drafted |
| `NEWS-FR-02` | ⏳ | — | — | Drafted |
| `NEWS-FR-03` | ⏳ | — | — | Drafted |
| `NEWS-FR-04` | ⏳ | — | — | Drafted |
| `NEWS-FR-05` | ⏳ | — | — | Drafted |

Legend: ✅ passed · ⏳ in progress · ❌ failed · — not yet / N/A.

---

## 6. Production-ready gate

Not measured on this run: `analysis/system-scope` produces documents only. Each module's run measures these axes for the system-scope requirements it implements.

| Axis | Score | ≥95%? |
|------|:-----:|:-----:|
| Requirement→Test | — | — |
| Requirement→Impl | — | — |
| Test→Requirement | — | — |
| Failure-mode coverage | — | — |

**Verdict:** NOT-READY (no implementation on an analysis run)
