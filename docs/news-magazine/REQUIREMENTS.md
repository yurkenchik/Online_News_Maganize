> **Status:** draft · **Feature:** NEWS · **Fragment:** REQUIREMENTS.
> **Created:** 2026-12-16 · **Last updated at:** 2026-12-26 · **Last updated by:** yurkenchik

# Online News Magazine — Requirements (system scope)

- **Feature Code:** `NEWS` (system scope; each module will declare its own code in its own workspace)
- **Author / owner:** yurkenchik
- **Status:** draft
- **Last updated at:** 2026-12-26

---

## 0. Summary

The online news magazine (coursework variant 10) is built as nine modules (`BUSINESS_ANALYSIS.md` §0.4), with Accounts as the foundation and **Accounts → Editorial → News feed** as the first usable version. This document is the **backbone** of the project: the rules that no single module owns (who may do what across the magazine, how an article reaches readers), one small requirement per module stating only what that module gives its actor (§1.2), and the structural properties the module map implies. Every detail inside a module is required in that module's own workspace.

**About the predicted outcomes.** This is coursework with simulated business intent (NEWS-DEC-04). There is no live magazine, so there is no baseline yet: every outcome below is ASSUMED ⏳, measured over one run of the demo scenarios on artificially populated data (NEWS-DEC-35), and each one names the result that would prove it failed.

---

## 1. Business Requirements (`NEWS-BR-NN`)

Two groups, in this order: **cross-module rules** (NEWS-BR-01…07, 09, 11, 12, 22, 23) — rules no single module owns; then the **module backbone** (NEWS-BR-13…21) — one requirement per module, stating only what the module gives its actor; each is detailed in the module's own run, and its outcome is a compliance check: every function listed for the module is available to its actor when the module's run ends.

### NEWS-BR-01: An article reaches readers only after someone other than its author approves it
Readers can rely on every published article having been checked by a second person. An Author's article is approved by an Editor; an Editor's own article by another Editor (BRU-01). The single exception is NEWS-BR-03.
- **Owner:** yurkenchik
- **Beneficiary:** Reader (trust in what they read); the magazine (no unchecked publication)
- **Invariant:** for every published article, the approver is not its author, unless it is marked as published without review (NEWS-BR-03).
- **Acceptance:** each case below, as Given / When / Then:
  - Given an Author submits an article, When no Editor has approved it, Then neither a Visitor nor a Reader can find or open it.
  - Given an Editor approves an Author's article, When its publication time comes, Then readers can find and open it.
  - Given a magazine with two or more active Editors, When an Editor tries to approve their own article, Then the approval is refused and the article stays in review.
- **Predicted outcome:** metric: share of published articles approved by someone other than their author, not counting those marked as published without review · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: one run of the demo scenarios on the first usable version · attribution: every publication is counted, none sampled · instrument: NEWS-FR-04 · falsifier: one published article approved by its own author without the NEWS-BR-03 mark.
- **Tests:** `NEWS-BR-01-E2E-TST-01` (unapproved article invisible), `NEWS-BR-01-E2E-TST-02` (approved article visible at its publication time), `NEWS-BR-01-E2E-TST-03` (self-approval refused)
- **Linked to:** `NEWS-DEC-08`, `NEWS-DEC-10`, `NEWS-DEC-13`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-02: An Editor returns an article with a list of remarks and never changes its text
The author stays accountable for every word published under their name (BRU-07). Review works like a common review: remarks go back, the author revises and resubmits.
- **Owner:** yurkenchik
- **Beneficiary:** Author (keeps authorship); Reader (the byline is true)
- **Invariant:** the published text of an article is only ever written by its author.
- **Acceptance:** each case below, as Given / When / Then:
  - Given an article in review, When the Editor returns it, Then the author receives it with one or more remarks and can revise and resubmit it.
  - Given an article in review, When an Editor tries to change its text, Then the change is refused.
  - Given an article returned with remarks, When the author resubmits it, Then it is back in review with the previous remarks still visible to the author and the Editor.
- **Predicted outcome:** metric: share of published articles whose text was changed by anyone but their author · baseline: none, new system (ASSUMED ⏳) · target: 0% · window: one run of the demo scenarios on the first usable version · attribution: every published article is counted · instrument: NEWS-FR-04 · falsifier: one published article with a text change made by someone other than its author.
- **Tests:** `NEWS-BR-02-E2E-TST-01` (return with remarks), `NEWS-BR-02-E2E-TST-02` (Editor text change refused), `NEWS-BR-02-E2E-TST-03` (resubmission keeps remarks)
- **Linked to:** `NEWS-DEC-11`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-03: A magazine with one active Editor can still publish that Editor's articles, but never unchecked for good
A magazine at launch may have a single Editor; it must still be able to publish (BRU-09). An active Editor holds the role and is not blocked.
- **Owner:** yurkenchik
- **Beneficiary:** the magazine at launch (can publish); Reader (nothing stays unreviewed for good)
- **Invariant:** every article published without review carries that mark until a second active Editor has reviewed it.
- **Acceptance:** each case below, as Given / When / Then:
  - Given exactly one active Editor, When that Editor publishes their own article, Then it is published and marked as published without review; the mark is visible to staff only, never to Visitors or Readers.
  - Given articles marked as published without review, When a second active Editor exists, Then those articles go to the second Editor for review after publication, to be reviewed within 48 hours. What happens when that deadline is missed is NEWS-Q-16.
  - Given no active Editor, When an Author submits an article, Then it waits in review, and both the Administrator and the Author are told that the magazine has no active Editor.
  - Given a blocked Editor, When active Editors are counted, Then the blocked Editor does not count.
- **Predicted outcome:** metric: share of articles marked as published without review that are reviewed within 48 hours of a second active Editor existing · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: one run of the demo scenarios in which a second Editor is appointed · attribution: every marked article is counted · instrument: NEWS-FR-04 · falsifier: one marked article still unreviewed 48 hours after a second active Editor exists.
- **Tests:** `NEWS-BR-03-E2E-TST-01` (lone Editor publishes, marked), `NEWS-BR-03-E2E-TST-02` (review after publication once a second Editor exists), `NEWS-BR-03-E2E-TST-03` (no Editor: article waits, Administrator and Author told), `NEWS-BR-03-E2E-TST-04` (blocked Editor not counted), `NEWS-BR-03-E2E-TST-05` (mark hidden from Visitors and Readers)
- **Linked to:** `NEWS-DEC-13`, `NEWS-DEC-36`, `NEWS-DEC-38`, `NEWS-DEC-49`, `NEWS-Q-16`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-04: The Administrator never touches content
The person who controls access never controls content (BRU-02). This holds for both Administrator levels (NEWS-DEC-47): an Administrator does not create, change, approve, publish or moderate articles, sections or comments.
- **Owner:** yurkenchik
- **Beneficiary:** the magazine (no single all-powerful account)
- **Invariant:** no content action is ever recorded with the Administrator as its actor.
- **Acceptance:** each case below, as Given / When / Then:
  - Given the Administrator, When they try to create, change, approve, publish or take down an article, Then the action is refused.
  - Given the Administrator, When they try to create or remove a section, or hide a comment, Then the action is refused.
- **Predicted outcome:** metric: number of content actions performed by an Administrator · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios on the first usable version · attribution: every content action is counted · instrument: NEWS-FR-04 · falsifier: one content action recorded with the Administrator as actor.
- **Tests:** `NEWS-BR-04-E2E-TST-01` (article actions refused), `NEWS-BR-04-E2E-TST-02` (section and comment actions refused)
- **Linked to:** `NEWS-DEC-09`, `NEWS-DEC-12`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-05: The Administrator role is never combined with Editor or Author
One person cannot both hand out roles and produce or approve content (BRU-06). "Administrator" here means both levels, Human and System (NEWS-DEC-47). Editor + Author is allowed, and any role may be combined with Reader.
- **Owner:** yurkenchik
- **Beneficiary:** the magazine (BRU-02 cannot be bypassed by one person)
- **Invariant:** no person holds Administrator together with Editor or Author.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a person who holds Administrator, When they are given Editor or Author, Then the assignment is refused.
  - Given a person who holds Editor or Author, When they are given Administrator, Then the assignment is refused.
  - Given an Editor, When they are given Author, or any staff member is given Reader, Then the assignment succeeds.
- **Predicted outcome:** metric: number of people holding Administrator together with Editor or Author · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios on the first usable version · attribution: every role assignment is counted · instrument: NEWS-FR-04 · falsifier: one such person at any time.
- **Tests:** `NEWS-BR-05-E2E-TST-01` (Administrator + content role refused, both directions), `NEWS-BR-05-E2E-TST-02` (allowed combinations succeed)
- **Linked to:** `NEWS-DEC-10`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-06: A Visitor reads freely; taking part needs an account
Anyone can read freely available content, browse sections and the archive, and search, without signing up. Commenting, rating, liking, saving articles, setting preferences and receiving personal notifications need an account (Reader).
- **Owner:** yurkenchik
- **Beneficiary:** Visitor (reads without friction); the magazine (a reason to sign up)
- **Invariant:** every comment, rating, like, saved article, preference and notification subscription belongs to a Reader account.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a Visitor, When they open freely available content, browse a section or the archive, or search, Then it works without signing up.
  - Given a Visitor, When they try to comment, rate, like, save an article, set a preference or sign up for notifications, Then they are asked to sign up or sign in, and nothing is recorded.
- **Predicted outcome:** metric: number of comments, ratings, likes, saved articles, preferences and notification sign-ups recorded without a Reader account · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios with Engagement · attribution: every such record is counted · instrument: NEWS-FR-04 · falsifier: one such record without a Reader account.
- **Tests:** `NEWS-BR-06-E2E-TST-01` (Visitor reading works), `NEWS-BR-06-E2E-TST-02` (Visitor participation asks to sign up, records nothing)
- **Linked to:** `NEWS-DEC-07`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-07: A person's roles all apply at once, and the article decides which one counts
Nobody switches between roles (BRU-10). On their own article a person acts as its Author; on anyone else's, as a Reader. An Author may comment on their own article but may not rate it.
- **Owner:** yurkenchik
- **Beneficiary:** staff who also read (one account, no modes); Reader (ratings are not inflated by authors)
- **Invariant:** no article carries a rating from its own author.
- **Acceptance:** each case below, as Given / When / Then:
  - Given an Author who is also a Reader, When they open another author's article, Then they can comment, rate and like it as any Reader at their own access level.
  - Given an Author, When they comment on their own article, Then the comment is posted.
  - Given an Author, When they try to rate their own article, Then the rating is refused.
- **Predicted outcome:** metric: number of ratings given by an article's own author · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios with Engagement · attribution: every rating is counted · instrument: NEWS-FR-04 · falsifier: one self-rating recorded.
- **Tests:** `NEWS-BR-07-E2E-TST-01` (Author acts as Reader on others' articles), `NEWS-BR-07-E2E-TST-02` (comment on own article allowed), `NEWS-BR-07-E2E-TST-03` (rating own article refused)
- **Linked to:** `NEWS-DEC-21`, `NEWS-DEC-22`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-09: Access levels exist only for Readers, and every new Reader starts at Free
What someone may read and whether they see ads is decided by an access level, which only the Reader role has (BRU-03, BRU-11). Signing up never requires paying: a new Reader gets free access with ads. Staff see what their work needs; Authors never pay to write. Access levels exist only once the Subscription module exists; before that there is no gradation at all (BRU-13).
- **Owner:** yurkenchik
- **Beneficiary:** Visitor becoming a Reader (no payment barrier); staff (never billed)
- **Invariant:** every access level and every plan belongs to a Reader role; a Reader without an active paid plan is at Free.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a Visitor, When they sign up, Then they are a Reader at the Free access level, without paying.
  - Given a Reader whose paid plan ends, When their access is checked, Then they are at Free.
  - Given a person with only staff roles, When their access is checked, Then they have no access level and are never offered a plan.
- **Predicted outcome:** metric: share of new Readers at Free right after signing up, and number of access levels or plans held by a role other than Reader · baseline: none, new system (ASSUMED ⏳) · target: 100% and 0 · window: one run of the demo scenarios with Subscriptions · attribution: every sign-up and every access level is counted · instrument: NEWS-FR-04 · falsifier: one new Reader without an access level or asked to pay at sign-up, or one access level or plan attached to a staff role.
- **Tests:** `NEWS-BR-09-E2E-TST-01` (sign-up gives Free), `NEWS-BR-09-E2E-TST-02` (ended plan falls back to Free), `NEWS-BR-09-E2E-TST-03` (staff without access level)
- **Linked to:** `NEWS-DEC-07`, `NEWS-DEC-23`, `NEWS-DEC-34`, `NEWS-DEC-42`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-11: The Editor hides a comment; an Administrator blocks the person, and a blocked person loses all access
A comment is content and a person is an account (BRU-08): each decision belongs to the role that acts on it. Blocking is total and has no exceptions: a blocked person has no access to the platform, whatever roles they hold (BRU-15, NEWS-DEC-48). All they see is the reason they were blocked, and signing out does not turn them back into a Visitor in the same browser (NEWS-DEC-55). A different browser or device cannot be stopped (NEWS-BTL-03).
- **Owner:** yurkenchik
- **Beneficiary:** Reader (a readable discussion); the magazine (clear accountability; a rule-breaker is out at once)
- **Invariant:** every hidden comment was hidden by an Editor; every blocked person was blocked by an Administrator allowed to block them (NEWS-BR-23); a blocked account can do nothing; every block carries a reason.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a comment that breaks the magazine's rules, When an Editor hides it, Then readers no longer see it.
  - Given a person holding any role — Reader, Author, Editor or Human Administrator — When an Administrator allowed to block them does so, giving a reason, Then they can do nothing with their account, and signing in shows them only the reason for the block.
  - Given a blocked person who signs out, When they open the magazine again in the same browser, Then they still see only the reason for the block and cannot read any article.
  - Given an Administrator blocking a person, When they give no reason, Then the block is refused.
  - Given an Editor, When they try to block a person, Then the action is refused. (An Administrator hiding a comment is refused under NEWS-BR-04.)
- **Predicted outcome:** metric: number of comment hides not done by an Editor, blocks not done by an allowed Administrator, and actions done by a blocked account · baseline: none, new system (ASSUMED ⏳) · target: 0, 0 and 0 · window: one run of the demo scenarios with Engagement · attribution: every moderation action and every action of a blocked account is counted · instrument: NEWS-FR-04 · falsifier: any count above 0.
- **Tests:** `NEWS-BR-11-E2E-TST-01` (Editor hides a comment), `NEWS-BR-11-E2E-TST-02` (blocked person of any role loses all access), `NEWS-BR-11-E2E-TST-03` (Editor refused a block), `NEWS-BR-11-E2E-TST-04` (signed-in blocked person sees only the reason), `NEWS-BR-11-E2E-TST-05` (signed out, same browser: still only the reason), `NEWS-BR-11-E2E-TST-06` (block without a reason refused)
- **Linked to:** `NEWS-DEC-09`, `NEWS-DEC-48`, `NEWS-DEC-55`, `NEWS-BTL-03`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-12: The first usable version delivers the core chain end to end
With only Accounts, Editorial and News feed, an Author writes an article, an Editor approves it, and a reader finds and reads it.
- **Owner:** yurkenchik
- **Beneficiary:** every actor: this is the magazine's core value, and the anchor every later module builds on
- **Invariant:** the core chain never depends on a module outside the anchor.
- **Acceptance:** each case below, as Given / When / Then:
  - Given only Accounts, Editorial and News feed exist, When an Author writes and submits an article and an Editor approves it, Then a Visitor finds it on the home page, in its section and by search, and can read it.
  - Given only Accounts, Editorial and News feed exist, When anyone opens any published article, Then it opens: no article is exclusive and Readers have no access levels until the Subscription module exists (BRU-13).
- **Predicted outcome:** metric: share of approved articles that readers can find and open at their publication time · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: one run of the demo scenarios on the first usable version · attribution: every approved article is counted · instrument: NEWS-FR-04 · falsifier: one approved article that readers cannot find after its publication time.
- **Tests:** `NEWS-BR-12-E2E-TST-01` (the core chain with only the anchor modules), `NEWS-BR-12-E2E-TST-02` (no exclusive articles without Subscriptions)
- **Linked to:** `NEWS-DEC-33`, `NEWS-DEC-41`, `NEWS-DEC-42`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-22: An Editor decides on a submitted article within 48 hours
An Author should not wait long for an answer, and readers should get news while it is fresh. A decision is an approval (for now or a later time) or a return with remarks (NEWS-BR-02).
- **Owner:** yurkenchik
- **Beneficiary:** Author (a timely answer); Reader (fresh news)
- **Invariant:** every submitted article gets an Editor's decision within 48 hours of its submission, or the miss is recorded.
- **Acceptance:** each case below, as Given / When / Then:
  - Given an Author submits an article, When an Editor approves it or returns it with remarks within 48 hours, Then the deadline is met.
  - Given an Author submits an article, When 48 hours pass without an Editor's decision, Then the miss is recorded, and the Editor who missed it faces sanctions or an individual review (what these are, and who is held responsible, is NEWS-Q-17).
  - Given no active Editor, When an article waits in review, Then its 48 hours are paused, and they resume when an active Editor exists again (NEWS-BR-03).
  - Whether the 48 hours restart when a returned article is resubmitted is decided in the Editorial run (NEWS-Q-18).
- **Predicted outcome:** metric: share of submitted articles decided within 48 hours · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: one run of the demo scenarios on the first usable version · attribution: every submission is counted · instrument: NEWS-FR-04 · falsifier: one article undecided after 48 hours with no miss recorded.
- **Tests:** `NEWS-BR-22-E2E-TST-01` (decision within 48 hours), `NEWS-BR-22-E2E-TST-02` (miss recorded after 48 hours), `NEWS-BR-22-E2E-TST-03` (clock paused with no active Editor)
- **Linked to:** `NEWS-DEC-37`, `NEWS-DEC-43`, `NEWS-Q-17`, `NEWS-Q-18`, PARK-005
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-23: A System Administrator governs the Human Administrators; System Administrators are managed outside the application
Someone has to stand above the Administrators. The Administrator role has two levels (NEWS-DEC-47): a **Human Administrator** is the Administrator described so far; a **System Administrator** may do everything a Human Administrator may, and also appoint, remove and block Human Administrators. In the first version no one creates, changes, removes or blocks a System Administrator inside the application; that is done outside it (how: PARK-006).
- **Owner:** yurkenchik
- **Beneficiary:** the magazine (no Administrator acts unchecked; the top level can never be locked out from inside)
- **Invariant:** only a System Administrator changes or blocks a Human Administrator; no System Administrator is created, changed, removed or blocked through the application.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a System Administrator, When they appoint, remove or block a Human Administrator, Then it takes effect.
  - Given a Human Administrator, When they try to appoint, remove or block any Administrator, Then the action is refused.
  - Given anyone using the application, When they try to create, change, remove or block a System Administrator, Then the action is refused.
  - Given a System Administrator, When they do anything a Human Administrator may, Then it works as it does for a Human Administrator.
- **Predicted outcome:** metric: number of Administrator changes made by anyone other than a System Administrator, and number of System Administrator changes made through the application · baseline: none, new system (ASSUMED ⏳) · target: 0 and 0 · window: one run of the demo scenarios on the first usable version · attribution: every role change is counted · instrument: NEWS-FR-04 · falsifier: either count above 0.
- **Tests:** `NEWS-BR-23-E2E-TST-01` (System Administrator governs Human Administrators), `NEWS-BR-23-E2E-TST-02` (Human Administrator refused), `NEWS-BR-23-E2E-TST-03` (System Administrator untouchable in the application), `NEWS-BR-23-E2E-TST-04` (System Administrator has every Human Administrator right)
- **Linked to:** `NEWS-DEC-47`, PARK-006
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-13: A person can have an account, and the Administrator decides who is staff
Every module needs to know who a person is and which roles they hold (NEWS-DEC-29). Details are in the Accounts workspace (`docs/accounts/`, `ACC-BR-NN`).
- **Owner:** yurkenchik
- **Module:** Accounts
- **Beneficiary:** every person (to be recognised); the Administrator (to staff the magazine)
- **Invariant:** every role is held by an account.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a Visitor, When they sign up, Then they have an account and can sign in to it.
  - Given the Administrator, When they create a staff account for an Author or an Editor, Then that person can act in that role; When they take the role away, Then the person can no longer act in it.
- **Predicted outcome:** metric: share of the functions listed for Accounts in `BUSINESS_ANALYSIS.md` §0.4 (signing up, roles, appointing staff, blocking, deleting an account) that are available to their actor · baseline: 0%, nothing built yet · target: 100% · window: the end of the Accounts run · attribution: each listed function checked one by one · instrument: the Accounts run's own requirements and tests · falsifier: one listed function missing when the run ends.
- **Tests:** `NEWS-BR-13-E2E-TST-01`, `NEWS-BR-13-E2E-TST-02`
- **Linked to:** `NEWS-DEC-26`, `NEWS-DEC-29`, `NEWS-DEC-31`, `NEWS-DEC-58`
- **Re-validation:** R1 ✅ · R2 ✅ (reworded and re-confirmed by the owner 2026-12-26, NEWS-DEC-58)

### NEWS-BR-14: An article goes from draft to published through the Editorial module
Authors write and submit; Editors publish now or at a chosen time, take articles down and approve corrections (NEWS-DEC-25). The review rules are NEWS-BR-01…03; details are decided in the Editorial run.
- **Owner:** yurkenchik
- **Module:** Editorial
- **Beneficiary:** Author (gets their work published); Editor (controls what is published and when)
- **Invariant:** an article is visible to readers only between its publication and its take-down.
- **Acceptance:** each case below, as Given / When / Then:
  - Given an approved article with a publication time in the future, When that time comes, Then readers can find it, and not before.
  - Given a published article, When an Editor takes it down, Then readers can no longer find or open it.
  - Given a published article, When an Editor approves its author's correction, Then readers see the corrected article.
- **Predicted outcome:** metric: share of the functions listed for Editorial in `BUSINESS_ANALYSIS.md` §0.4 that are available to their actor · baseline: 0%, nothing built yet · target: 100% · window: the end of the Editorial run · attribution: each listed function checked one by one · instrument: the Editorial run's own requirements and tests · falsifier: one listed function missing when the run ends.
- **Tests:** `NEWS-BR-14-E2E-TST-01`, `NEWS-BR-14-E2E-TST-02`, `NEWS-BR-14-E2E-TST-03`
- **Linked to:** `NEWS-DEC-25`, `NEWS-DEC-32`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-15: Readers find published articles on the home page, by section, by search and in the archive
The assignment's news feed (§0.1, M1). Editors choose the lead stories and mark breaking news. Details are decided in the News feed run.
- **Owner:** yurkenchik
- **Module:** News feed
- **Beneficiary:** Visitor and Reader (find what to read); Editor (presents the magazine)
- **Invariant:** only published articles are shown.
- **Acceptance:** each case below, as Given / When / Then:
  - Given published articles, When a reader opens the home page, Then they see the latest publications, led by the stories the Editor chose.
  - Given published articles, When a reader opens a section, searches by keyword, author or date, or opens the archive, Then they find the matching articles.
- **Predicted outcome:** metric: share of the functions the assignment lists for the news feed (§0.1, M1) plus views (§0.4) that are available to their actor · baseline: 0%, nothing built yet · target: 100% · window: the end of the News feed run · attribution: each listed function checked one by one · instrument: the News feed run's own requirements and tests · falsifier: one listed function missing when the run ends.
- **Tests:** `NEWS-BR-15-E2E-TST-01`, `NEWS-BR-15-E2E-TST-02`
- **Linked to:** `NEWS-DEC-30`, `NEWS-DEC-32`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-16: Readers comment on, rate and like published articles
The assignment's commenting and rating (§0.1), in their own module (NEWS-DEC-14, NEWS-DEC-24). Details are decided in the Engagement run.
- **Owner:** yurkenchik
- **Module:** Engagement
- **Beneficiary:** Reader (takes part); the magazine (learns what readers value)
- **Invariant:** comments, ratings and likes exist only on published articles.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a Reader and a published article, When they comment, rate or like it, Then the comment is shown with the article and the rating and like are counted.
- **Predicted outcome:** metric: share of the functions listed for Engagement in `BUSINESS_ANALYSIS.md` §0.4 that are available to their actor · baseline: 0%, nothing built yet · target: 100% · window: the end of the Engagement run · attribution: each listed function checked one by one · instrument: the Engagement run's own requirements and tests · falsifier: one listed function missing when the run ends.
- **Tests:** `NEWS-BR-16-E2E-TST-01`
- **Linked to:** `NEWS-DEC-14`, `NEWS-DEC-18`, `NEWS-DEC-24`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-17: A Reader gets recommendations from their favourites, views and likes
The assignment's personalisation (§0.1, M2). The Reader chooses favourite topics, sections and authors in their profile (NEWS-BR-18, NEWS-DEC-45); this module turns those choices, and what the Reader viewed and liked, into recommendations. Details are decided in the Personalisation run.
- **Owner:** yurkenchik
- **Module:** Content personalisation
- **Beneficiary:** Reader (reads more of what interests them)
- **Invariant:** recommendations are made only from published articles.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a Reader who chose favourites in their profile, or has viewed or liked articles, When they ask for recommendations, Then they get published articles related to those favourites, views and likes.
- **Predicted outcome:** metric: share of the functions the assignment lists for personalisation (§0.1, M2) that are available to their actor · baseline: 0%, nothing built yet · target: 100% · window: the end of the Content personalisation run · attribution: each listed function checked one by one · instrument: the Content personalisation run's own requirements and tests · falsifier: one listed function missing when the run ends.
- **Tests:** `NEWS-BR-17-E2E-TST-01` (recommendations from favourites, views and likes)
- **Linked to:** `NEWS-DEC-30`, `NEWS-DEC-45`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-18: A Reader has a profile that shows who they are and holds every setting they choose and every article they save
What the assignment's user profile keeps after comments and ratings moved out (NEWS-DEC-14), with its purpose set in Round 1 (NEWS-DEC-39) and its ownership in Round 2 (NEWS-DEC-45): the Reader's public identity, every per-Reader setting (favourite topics, sections and authors; newsletter and push sign-up and which notifications they receive), and saved articles, all on one page. Sign-in details stay with Accounts (NEWS-DEC-31). There is no separate Settings module. Details are decided in the User profile run.
- **Owner:** yurkenchik
- **Module:** User profile
- **Beneficiary:** Reader (is recognised in discussions; chooses and finds everything in one place)
- **Invariant:** every per-Reader setting and every saved article belongs to exactly one Reader's profile.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a Reader, When they save a published article, Then they find it among their saved articles later.
  - Given a Reader with a name and a picture in their profile, When they comment on an article, Then their name and picture are shown with the comment.
  - Given a Reader, When they choose favourites or notifications in their profile, Then their choices are kept, and the modules that use them (Personalisation, Notifications) follow them.
  - Given a Reader, When they open their profile, Then they see their saved articles and every setting they have chosen on one page.
- **Predicted outcome:** metric: share of the functions listed for User profile in `BUSINESS_ANALYSIS.md` §0.4 that are available to their actor · baseline: 0%, nothing built yet · target: 100% · window: the end of the User profile run · attribution: each listed function checked one by one · instrument: the User profile run's own requirements and tests · falsifier: one listed function missing when the run ends.
- **Tests:** `NEWS-BR-18-E2E-TST-01` (saved articles), `NEWS-BR-18-E2E-TST-02` (identity shown with comments), `NEWS-BR-18-E2E-TST-03` (settings and saved articles on one page), `NEWS-BR-18-E2E-TST-04` (choices followed by Personalisation and Notifications)
- **Linked to:** `NEWS-DEC-14`, `NEWS-DEC-26`, `NEWS-DEC-39`, `NEWS-DEC-45`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-19: A Reader gets the notifications they chose in their profile
The assignment's notifications (§0.1, M5). The Reader signs up for the newsletter and push notifications, and chooses which ones they receive, in their profile (NEWS-BR-18, NEWS-DEC-45); this module sends them. Details are decided in the Notifications run.
- **Owner:** yurkenchik
- **Module:** Notifications
- **Beneficiary:** Reader (hears about what matters to them); staff (told when the magazine has no Editor)
- **Invariant:** a Reader receives only the notifications they chose.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a Reader who signed up for the newsletter or push notifications in their profile and chose which ones, When something they chose happens, Then they receive breaking news, the daily digest and new articles from favourite authors as they chose, and nothing they did not choose.
- **Predicted outcome:** metric: share of the functions the assignment lists for notifications (§0.1, M5) plus the newsletter and push sign-up that are available to their actor · baseline: 0%, nothing built yet · target: 100% · window: the end of the Notifications run · attribution: each listed function checked one by one · instrument: the Notifications run's own requirements and tests · falsifier: one listed function missing when the run ends.
- **Tests:** `NEWS-BR-19-E2E-TST-01`
- **Linked to:** `NEWS-DEC-15`, `NEWS-DEC-45`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-20: A Reader can move from Free to a paid access level
The assignment's subscription system (§0.1, M4): paid access without ads and with exclusive articles, plus special packages (Student, Corporate). Money comes last (NEWS-DEC-03); details are decided in the Subscriptions run.
- **Owner:** yurkenchik
- **Module:** Subscription system
- **Beneficiary:** Reader (pays for a better magazine); the magazine (earns)
- **Invariant:** a Reader holds exactly one access level at a time.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a Reader at Free, When they take a paid access level, Then they see no ads and can open exclusive articles for as long as it lasts.
- **Predicted outcome:** metric: share of the functions the assignment lists for the subscription system (§0.1, M4) that are available to their actor · baseline: 0%, nothing built yet · target: 100% · window: the end of the Subscription system run · attribution: each listed function checked one by one · instrument: the Subscription system run's own requirements and tests · falsifier: one listed function missing when the run ends.
- **Tests:** `NEWS-BR-20-E2E-TST-01`
- **Linked to:** `NEWS-DEC-03`, `NEWS-DEC-07`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-BR-21: Readers whose access level includes ads see the advertisers' ads; others never do
Ads are entered by the Administrator (NEWS-DEC-27). Details are decided in the Advertising run.
- **Owner:** yurkenchik
- **Module:** Advertising
- **Beneficiary:** the magazine (earns from Visitors and Free readers); Advertiser (reaches readers, through the Administrator); Reader on a paid level and staff (no ads)
- **Invariant:** no ad is shown to a reader whose access level excludes ads, nor to anyone holding a staff role (BRU-17).
- **Acceptance:** each case below, as Given / When / Then:
  - Given an ad entered by the Administrator, When a Visitor or a Reader at Free reads the magazine, Then they can see it.
  - Given a Reader whose access level excludes ads, When they read the magazine, Then they see no ads.
  - Given a person holding a staff role (Author, Editor or Administrator), When they read the magazine, Then they see no ads, even if they are also a Reader at Free.
- **Predicted outcome:** metric: share of the functions listed for Advertising in `BUSINESS_ANALYSIS.md` §0.4 that are available to their actor · baseline: 0%, nothing built yet · target: 100% · window: the end of the Advertising run · attribution: each listed function checked one by one · instrument: the Advertising run's own requirements and tests · falsifier: one listed function missing when the run ends.
- **Tests:** `NEWS-BR-21-E2E-TST-01` (Visitor and Free Reader see ads), `NEWS-BR-21-E2E-TST-02` (paid level sees none), `NEWS-BR-21-E2E-TST-03` (staff see none)
- **Linked to:** `NEWS-DEC-27`, `NEWS-DEC-51`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

---

## 2. Technical / Functional Requirements (`NEWS-FR-NN`)

### NEWS-FR-01: Every function lives in the one module the module map assigns it to, in that module's own language
The responsibilities in `BUSINESS_ANALYSIS.md` §0.4 are a property of the system: each function is implemented in exactly one module, the one that owns it, and named in the terms of `CONTEXT.md` (ubiquitous language). A mechanical check sees only where code sits; whether the split still matches the business takes a review (NEWS-DEC-44).
- **Owner:** yurkenchik
- **Acceptance:** each case below, as Given / When / Then:
  - Mechanical: an automated architecture check finds no code that belongs to no module or to two modules.
  - Judgment: at the end of each module's run, a review against the module map (§0.4) and the glossary (`CONTEXT.md`) finds every function of that module in it, none implemented elsewhere, and its code using the glossary's terms.
- **Predicted property:** 0 violations from the check on every build, and 0 findings from each module's review · falsifier: one violation, or one function found outside its owning module or named in terms the glossary does not define.
- **Tests:** `NEWS-FR-01-UNIT-TST-01` (mechanical check); the review is recorded in each module's run
- **Linked to:** `NEWS-DEC-25`, `NEWS-DEC-26`, `NEWS-DEC-27`, `NEWS-DEC-32`, `NEWS-DEC-44`, `NEWS-BR-12`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-FR-02: Accounts depends on no other module
Accounts is the foundation every module depends on, and depends on nothing itself.
- **Owner:** yurkenchik
- **Acceptance:** an automated architecture check finds no dependency from Accounts on any other module.
- **Predicted property:** 0 outgoing module dependencies from Accounts on every build · falsifier: one such dependency.
- **Tests:** `NEWS-FR-02-UNIT-TST-01`
- **Linked to:** `NEWS-DEC-29`, `NEWS-DEC-31`, `NEWS-DEC-40`, `NEWS-BR-12`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-FR-03: Modules depend on each other only as the dependency map allows
A module uses another only where `BUSINESS_ANALYSIS.md` §0.5 says it needs to know something from it.
- **Owner:** yurkenchik
- **Acceptance:** an automated architecture check finds no module dependency that is absent from the dependency map.
- **Predicted property:** 0 undeclared module dependencies on every build · falsifier: one undeclared dependency.
- **Tests:** `NEWS-FR-03-UNIT-TST-01`
- **Linked to:** `NEWS-DEC-32`, `NEWS-BR-12`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-FR-04: Every publication, role change and moderation action is recorded with who did it and when
The predicted outcomes of NEWS-BR-01…11 can only be measured if each of these actions leaves a record of its actor and time.
- **Owner:** yurkenchik
- **Acceptance:** for every submission, approval, publication, missed review deadline, publication without review, return with remarks, text change, role assignment, block, comment hide, rating and member change, a record exists naming the actor, the action, its subject and the time.
- **Predicted property:** 100% of these actions have a record; 0 records without an actor · falsifier: one action without a record, or one record without an actor.
- **Tests:** `NEWS-FR-04-INT-TST-01`
- **Linked to:** `NEWS-BR-01`, `NEWS-BR-02`, `NEWS-BR-03`, `NEWS-BR-04`, `NEWS-BR-05`, `NEWS-BR-06`, `NEWS-BR-07`, `NEWS-BR-09`, `NEWS-BR-11`, `NEWS-BR-22`, `NEWS-BR-23`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

### NEWS-FR-05: The anchor modules work without any later module
Accounts, Editorial and News feed run and pass their tests while Engagement, User profile, Personalisation, Notifications, Subscriptions and Advertising are absent.
- **Owner:** yurkenchik
- **Acceptance:** the anchor modules' full test suite passes in a build that contains only Accounts, Editorial and News feed; in that build News feed treats every published article as open to everyone (BRU-13).
- **Predicted property:** that build passes 100% of the anchor tests · falsifier: one anchor test fails only because a later module is missing.
- **Tests:** `NEWS-FR-05-INT-TST-01`
- **Linked to:** `NEWS-DEC-33`, `NEWS-DEC-41`, `NEWS-BR-12`
- **Re-validation:** R1 ✅ · R2 ✅ (re-confirmed by the owner 2026-12-17 after the reshaping, NEWS-DEC-56)

---

## 3. Decisions (`NEWS-DEC-NN`)

The full decision log — why, impact, alternatives, provenance — lives in [`DECISIONS.md`](./DECISIONS.md) and is the source of truth. This table is its index, so each requirement's `Linked to` resolves here; a new decision adds a row to both, and no row is ever removed.

| ID | Date | Decision (short; full row in `DECISIONS.md`) | Status |
|----|------|----------------------------------------------|--------|
| `NEWS-DEC-01` | 2026-12-15 | The product scope is coursework variant 10 (online news magazine) plus the assignment's general requirements | in force |
| `NEWS-DEC-02` | 2026-12-15 | The analysis is split into the assignment's five business modules | in force |
| `NEWS-DEC-03` | 2026-12-15 | Main functionality first | in force |
| `NEWS-DEC-04` | 2026-12-15 | Features carry simulated business intent — no feature without an actor and a reason | in force |
| `NEWS-DEC-05` | 2026-12-15 | The first target-audience hypothesis is rejected; positioning is deferred | in force |
| `NEWS-DEC-06` | 2026-12-15 | `docs/news-magazine/` is the system-scope workspace | in force |
| `NEWS-DEC-07` | 2026-12-15 | The people model | in force |
| `NEWS-DEC-08` | 2026-12-15 | Keep a separate Editor role, on condition that the owner accepts its responsibilities (`BUSINESS_ANALYSIS.md` §1.3.1) | condition superseded by NEWS-DEC-09 |
| `NEWS-DEC-09` | 2026-12-15 | The Editor role is confirmed with three responsibilities | in force |
| `NEWS-DEC-10` | 2026-12-15 | Role combinations | in force |
| `NEWS-DEC-11` | 2026-12-15 | The Editor never changes an author's text | in force |
| `NEWS-DEC-12` | 2026-12-15 | The Editor decides which sections exist | in force |
| `NEWS-DEC-13` | 2026-12-15 | Editors' own articles | part superseded by NEWS-DEC-38 |
| `NEWS-DEC-14` | 2026-12-16 | Comments and ratings leave the User profile module and form a sixth module that works on existing articles (working name Engagement) | in force |
| `NEWS-DEC-15` | 2026-12-16 | Newsletter and push sign-up belong to the Notifications module, with its own extended push settings | part superseded by NEWS-DEC-45 |
| `NEWS-DEC-16` | 2026-12-16 | The web UI lives in this repository | in force |
| `NEWS-DEC-17` | 2026-12-16 | Rules that span several modules (account deletion, taken-down content) are shaped in the module runs, not in the system scope | in force |
| `NEWS-DEC-18` | 2026-12-16 | The comments-and-ratings module is named Engagement | in force |
| `NEWS-DEC-19` | 2026-12-16 | Rules split into module rules (belong to one module) and cross-module rules (change several modules at once, e.g | in force |
| `NEWS-DEC-20` | 2026-12-16 | The Notifications module owns every notification setting | superseded by NEWS-DEC-45 |
| `NEWS-DEC-21` | 2026-12-16 | An Author acts on other authors' articles by also holding the Reader role (role combination), not because the Author role includes a Reader's rights | in force |
| `NEWS-DEC-22` | 2026-12-16 | No switching between roles | in force |
| `NEWS-DEC-23` | 2026-12-16 | Authors are the magazine's own staff, appointed by the Administrator | in force |
| `NEWS-DEC-24` | 2026-12-16 | Ratings and likes are two separate reactions, both in the Engagement module | in force |
| `NEWS-DEC-25` | 2026-12-16 | Writing and reviewing articles form a separate Editorial module (M7) | in force |
| `NEWS-DEC-26` | 2026-12-16 | Accounts (M8) is a module separate from User profile (M3) | in force |
| `NEWS-DEC-27` | 2026-12-16 | Advertising is a module of its own (M9) | in force |
| `NEWS-DEC-28` | 2026-12-16 | Favourite authors are a preference owned by Content personalisation | superseded by NEWS-DEC-45 |
| `NEWS-DEC-29` | 2026-12-16 | Accounts is the foundation every module depends on | in force |
| `NEWS-DEC-30` | 2026-12-16 | Views (a reader opening an article) belong to the News feed, not to Engagement | in force |
| `NEWS-DEC-31` | 2026-12-16 | Accounts depends on no other module | in force |
| `NEWS-DEC-32` | 2026-12-16 | The M1 / M7 boundary and the module dependency map are confirmed | in force |
| `NEWS-DEC-33` | 2026-12-16 | The first usable version, and the anchor of the build order, is Accounts → Editorial → News feed | refined by NEWS-DEC-46 |
| `NEWS-DEC-34` | 2026-12-16 | NEWS-BR-08 is merged into NEWS-BR-09 | in force |
| `NEWS-DEC-35` | 2026-12-16 | Every predicted outcome is measured over one run of the demo scenarios on artificially populated data, not over "the first 30 days" | in force |
| `NEWS-DEC-36` | 2026-12-16 | Articles published without review (one active Editor) are reviewed within 48 hours of a second active Editor existing | in force |
| `NEWS-DEC-37` | 2026-12-16 | An Editor decides on a submitted article (approve or return with remarks) within 48 hours | in force |
| `NEWS-DEC-38` | 2026-12-16 | With no active Editor, the Author of a waiting article is told so, as well as the Administrator | in force |
| `NEWS-DEC-39` | 2026-12-16 | The User profile gives the Reader their public identity (name and picture shown with their comments) and one page where they see all their… | in force |
| `NEWS-DEC-40` | 2026-12-16 | NEWS-FR-02 (Accounts depends on nothing) stays a requirement of its own, apart from NEWS-FR-03 (the dependency map) | in force |
| `NEWS-DEC-41` | 2026-12-16 | Until the Subscription module exists, no article is exclusive | in force |
| `NEWS-DEC-42` | 2026-12-16 | Until the Subscription module exists there is no gradation at all | in force |
| `NEWS-DEC-43` | 2026-12-16 | The 48-hour decision clock (NEWS-BR-22) is paused while the magazine has no active Editor, and resumes when one exists | in force |
| `NEWS-DEC-44` | 2026-12-16 | NEWS-FR-01 is checked two ways | in force |
| `NEWS-DEC-45` | 2026-12-16 | User profile owns every per-Reader setting | in force |
| `NEWS-DEC-46` | 2026-12-16 | The first usable version stays Accounts → Editorial → News feed, unchanged | in force |
| `NEWS-DEC-47` | 2026-12-16 | The Administrator role has two levels | in force |
| `NEWS-DEC-48` | 2026-12-16 | Blocking is total | refined by NEWS-DEC-55 |
| `NEWS-DEC-49` | 2026-12-16 | The "published without review" mark is visible to staff only | in force |
| `NEWS-DEC-50` | 2026-12-16 | Bottlenecks, gaps and blind spots are kept in a register like the requirements and the decisions | in force |
| `NEWS-DEC-51` | 2026-12-17 | Visitors see ads like Readers at Free | in force |
| `NEWS-DEC-52` | 2026-12-17 | NEWS-Q-15 (the Corporate owner's work) is deferred to a later run | in force |
| `NEWS-DEC-53` | 2026-12-17 | An Administrator page for managing people and a violation system are good-to-have | in force |
| `NEWS-DEC-54` | 2026-12-17 | Checked against the owner's narration and kept unchanged | in force |
| `NEWS-DEC-55` | 2026-12-17 | A blocked person sees only the reason for the block, which the Administrator must give | in force |
| `NEWS-DEC-56` | 2026-12-17 | `REQUIREMENTS.md` brought into the gate's shape; NEWS-BR-08 and NEWS-BR-10 cut, IDs retired | in force |
| `NEWS-DEC-57` | 2026-12-17 | Risk review: NEWS-BTL-01 and NEWS-BTL-02 closed as not real risks; NEWS-BTL-03 resolved in the Accounts run, with sign-up | in force |
| `NEWS-DEC-58` | 2026-12-18 | Staff accounts are created only by an Administrator | in force |
| `NEWS-DEC-59` | 2026-12-18 | The system is a DDD modular monolith | in force |
| `NEWS-DEC-60` | 2026-12-19 | Modules communicate by queries and by events | in force |
| `NEWS-DEC-61` | 2026-12-19 | One consistency rule for the whole system | in force |
| `NEWS-DEC-62` | 2026-12-20 | Per-request account check at the edge | in force |
| `NEWS-DEC-63` | 2026-12-20 | Database distribution: a schema or collections per module | in force |
| `NEWS-DEC-64` | 2026-12-20 | Outbox and dispatcher | in force |
| `NEWS-DEC-65` | 2026-12-20 | Status history for every aggregate with a state machine | in force |
| `NEWS-DEC-66` | 2026-12-20 | A `platform` context for shared mechanisms | in force |
| `NEWS-DEC-67` | 2026-12-20 | `platform` is architecture-only | in force |
| `NEWS-DEC-68` | 2026-12-20 | Rate-limit counters stay in memory | in force |
| `NEWS-DEC-69` | 2026-12-20 | Vendor-naming code lives in vendor folders | in force |
| `NEWS-DEC-70` | 2026-12-26 | Every module in a thin form by 2026-12-30; after Accounts, the remaining modules share two combined runs | in force |

---

## 4. Bottlenecks & risks (`NEWS-BTL-NN`)

A register like the requirements and the decisions (NEWS-DEC-50): every bottleneck, gap or blind spot gets an ID that is never reused, and a row is **never deleted** — a resolved one keeps its row with status `resolved (date)` and how it was resolved.

| ID | Bottleneck | Affects | Logged | Status | Tracked by |
|----|------------|---------|--------|--------|------------|
| NEWS-BTL-01 | **Editor capacity.** The 48-hour decision (NEWS-BR-22), the lone-Editor and no-Editor cases (NEWS-BR-03) and review after publication all depend on how many Editors are active; with few Editors, missed deadlines pile up | NEWS-BR-03, NEWS-BR-22 | 2026-12-16 | closed 2026-12-17 — the owner judged it not a real risk (NEWS-DEC-57); row kept | PARK-001, PARK-005, NEWS-Q-16, NEWS-Q-17 |
| NEWS-BTL-02 | **User profile is a hub.** Since NEWS-DEC-45, Engagement, Personalisation and Notifications depend on it; a change there reaches three modules | NEWS-BR-16..19 | 2026-12-16 | closed 2026-12-17 — the owner judged it not a real risk (NEWS-DEC-57); row kept | NEWS-DEC-45, NEWS-FR-03 |
| NEWS-BTL-03 | **A blocked person can still read from another browser or device.** Once signed out, a person is recognised only by their browser; a new browser, private mode, another device or a VPN makes them an ordinary Visitor again | NEWS-BR-11 | 2026-12-17 | accepted 2026-12-21 in the Accounts run — no action, handling it is an over-complication now (ACC-DEC-14) | NEWS-DEC-55, PARK-008 |

Items for later rooms are parked: PARK-001 (keep working when the Editor count drops), PARK-002 (where readers see notification settings), PARK-003 (how modules communicate), PARK-004 (Accounts announces changes), PARK-005 (random assignment to one Editor), PARK-006 (managing System Administrators outside the application), PARK-007 (Administrator people page and violation system — good-to-have, roadmap), PARK-008 (how a signed-out blocked person's browser is recognised), PARK-009 (support message form to the Human Administrators — good-to-have, roadmap).

---

## 5. Re-validation ledger

| Requirement | R1 Value | R2 Feasibility | R3 Adversarial | State |
|-------------|:--------:|:--------------:|:--------------:|-------|
| `NEWS-BR-01` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-02` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-03` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-04` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-05` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-06` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-07` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-09` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-11` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-12` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-22` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-23` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-13` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-26 (NEWS-DEC-58) · built 2026-12-30 |
| `NEWS-BR-14` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-15` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-16` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-17` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-18` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-19` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-20` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-BR-21` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-FR-01` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-FR-02` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-FR-03` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-FR-04` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |
| `NEWS-FR-05` | ✅ | ✅ | — | Ready — re-confirmed 2026-12-17 (NEWS-DEC-56) |

Legend: ✅ passed · ⏳ in progress · ❌ failed · — not yet / N/A.

Cut from this document (NEWS-DEC-56), their IDs retired and never reused: **NEWS-BR-08** — failed Round 1 and was merged into NEWS-BR-09 (NEWS-DEC-34); **NEWS-BR-10** — the Corporate owner's work, deferred to a later run (NEWS-DEC-52), its draft kept in `BUSINESS_ANALYSIS.md` §6.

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
