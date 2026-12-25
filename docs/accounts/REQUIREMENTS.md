> **Status:** draft · **Feature:** ACC · **Fragment:** REQUIREMENTS.
> **Created:** 2026-12-25 · **Last updated at:** 2026-12-25 · **Last updated by:** yurkenchik

# Accounts — Requirements

- **Feature Code:** `ACC`
- **Author / owner:** yurkenchik
- **Status:** draft
- **Last updated at:** 2026-12-25

---

## 0. Summary

Accounts knows who a person is, which roles they hold and whether they are blocked; every other module relies on it. This document details `NEWS-BR-13` and the account side of `NEWS-BR-11` and `NEWS-BR-23`, which stay in the [system requirements](../news-magazine/REQUIREMENTS.md) and are not repeated here. It is drafted from the owner's answers of 2026-12-21 and 2026-12-25; anything marked ASSUMED ⏳ is the agent's addition and waits for the owner.

**Minimum slice:** all of it, since Editorial and News feed build on Accounts. **Depends on:** no other module (`NEWS-FR-02`).

**Out of scope:** email confirmation (`ACC-DEC-02`) · forgotten passwords (`ACC-DEC-06`) · making a signed-up Reader staff (`NEWS-DEC-58`) · name, picture and settings (User profile) · showing "Former author" and "deleted user", which belongs to the modules that show articles and comments (`ACC-FR-03` gives them what they need) · the Administrator people page and the support form (roadmap).

As in the system requirements, there is no live magazine, so outcomes are measured over the demo scenarios (`NEWS-DEC-35`).

---

## 1. Business Requirements (`ACC-BR-NN`)

### ACC-BR-01: A Visitor becomes a Reader by giving an email and a password
A Visitor has no data in the magazine and is asked for none while they read. When they choose to take part, an email and a password are all it takes to open an account; name and picture come later, in User profile.
- **Owner:** yurkenchik
- **Beneficiary:** Visitor (takes part after one short step)
- **Invariant:** every account opened by signing up belongs to a Reader and has an email and a password.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a Visitor who only reads, When they browse, search or open articles, Then they are asked for no personal data.
  - Given a Visitor, When they sign up with an acceptable email and password, Then they have an account, are a Reader and can sign in, with no email confirmation.
  - Given a Visitor, When they leave out the email or the password, or the email is not a well-formed address, Then no account is created and they are told what to correct.
  - Given a Visitor signing up, When they try to become an Author, an Editor or an Administrator, Then no such role is given.
- **Predicted outcome:** metric: share of valid sign-ups that end with a Reader who can sign in · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: any case below the target.
- **Tests:** `ACC-BR-01-E2E-TST-01` (sign-up gives a working Reader account), `ACC-BR-01-E2E-TST-02` (missing or malformed data refused), `ACC-BR-01-E2E-TST-03` (no staff role through sign-up)
- **Linked to:** `ACC-DEC-01`, `ACC-DEC-02`, `NEWS-BR-06`, `NEWS-BR-13`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-BR-02: One email opens one account, and letter case counts
An email identifies one account. Emails are compared exactly as written, so two that differ only in letter case are two emails.
- **Owner:** yurkenchik
- **Beneficiary:** every account holder (nobody else can hold an account under their exact email)
- **Invariant:** no two existing accounts have exactly the same email.
- **Acceptance:** each case below, as Given / When / Then:
  - Given an account with an email, When someone signs up, or an Administrator creates a staff account, with exactly the same email, Then it is refused and they are told the email is taken.
  - Given an account for `UserUnknown@gmail.com`, When someone signs up with `userunknown@gmail.com`, Then a second, separate account is created.
  - Given an account for `UserUnknown@gmail.com`, When its owner signs in as `userunknown@gmail.com`, Then that account is not opened.
- **Predicted outcome:** metric: number of pairs of accounts with exactly the same email · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: one such case.
- **Tests:** `ACC-BR-02-E2E-TST-01` (same email refused), `ACC-BR-02-E2E-TST-02` (different case, separate account), `ACC-BR-02-E2E-TST-03` (sign-in needs the exact case)
- **Linked to:** `ACC-DEC-02`, `ACC-DEC-03`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-BR-03: A password meets one fixed rule wherever it is set
The same rule holds at sign-up, for a first password set by an Administrator, for a changed password and for the seeded System Administrator: at least 10 characters, with at least one capital letter, one digit and one special character, and no letters outside the Latin alphabet.
- **Owner:** yurkenchik
- **Beneficiary:** every account holder (a password that is hard to guess)
- **Invariant:** no password that breaks the rule is ever accepted.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a password of 10 characters with a capital Latin letter, a digit and a special character, When it is set, Then it is accepted.
  - Given a password of 9 characters, or one with no capital letter, no digit or no special character, When it is set, Then it is refused and the person is told which part of the rule it breaks.
  - Given a password containing a letter outside the Latin alphabet, such as a Cyrillic one, When it is set, Then it is refused with that reason.
- **Predicted outcome:** metric: number of accepted passwords that break the rule · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: one such case.
- **Tests:** `ACC-BR-03-E2E-TST-01` (password at the limit accepted), `ACC-BR-03-E2E-TST-02` (each broken part refused), `ACC-BR-03-E2E-TST-03` (non-Latin letter refused)
- **Linked to:** `ACC-DEC-04`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-BR-04: A person signs in with their email and password
Signing in is how the magazine recognises a returning person. Wrong attempts are refused and have no other consequence.
- **Owner:** yurkenchik
- **Beneficiary:** every account holder
- **Invariant:** nobody is signed in to an account without its exact email and password.
- **Acceptance:** each case below, as Given / When / Then:
  - Given an active account, When its email and password are given, Then the person is signed in with all their roles.
  - Given an email with no account, or a wrong password, When someone signs in, Then it is refused.
  - Given several wrong attempts in a row, When the right email and password are given next, Then the person is signed in: the account was not locked.
- **Predicted outcome:** metric: number of sign-ins accepted with a wrong email or password · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: one such case.
- **Tests:** `ACC-BR-04-E2E-TST-01` (sign-in works), `ACC-BR-04-E2E-TST-02` (wrong details refused), `ACC-BR-04-E2E-TST-03` (no lock-out)
- **Linked to:** `ACC-DEC-05`, `ACC-DEC-06`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-BR-05: Staff accounts are created only by an Administrator
Staff are the magazine's own people and never sign up as staff. An Administrator creates the account with its email, first password and role. Any Administrator creates Authors and Editors; only a System Administrator creates a Human Administrator.
- **Owner:** yurkenchik
- **Beneficiary:** the Administrator (staffs the magazine); the magazine (nobody makes themselves staff)
- **Invariant:** every account that ever held a staff role was created by an Administrator allowed to create it, or by the seeder (ACC-FR-02).
- **Acceptance:** each case below, as Given / When / Then:
  - Given an Administrator, When they create an Author's or an Editor's account, Then that person can sign in and act in that role.
  - Given a System Administrator, When they create a Human Administrator's account, Then that person can sign in and act in that role.
  - Given a Human Administrator, When they try to create any Administrator's account, Then it is refused.
  - Given a Reader, an Author or an Editor, When they try to create an account for someone else, Then it is refused.
  - Given an account opened by signing up, When an Administrator tries to give it a staff role, Then it is refused.
- **Predicted outcome:** metric: number of staff accounts not created by an allowed Administrator or the seeder · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: one such case.
- **Tests:** `ACC-BR-05-E2E-TST-01` (Author and Editor created), `ACC-BR-05-E2E-TST-02` (Human Administrator created by a System Administrator), `ACC-BR-05-E2E-TST-03` (not-allowed creators refused), `ACC-BR-05-E2E-TST-04` (signed-up Reader not made staff)
- **Linked to:** `ACC-DEC-07`, `NEWS-DEC-58`, `NEWS-BR-05`, `NEWS-BR-23`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-BR-06: At their first sign-in, a staff member is offered to change the password they were given
The first password is known to the Administrator who set it, so the person is told they may replace it. The choice is theirs.
- **Owner:** yurkenchik
- **Beneficiary:** Author, Editor, Human Administrator (control of their own password)
- **Invariant:** every staff account created by an Administrator gets the offer at its first sign-in.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a staff member signing in for the first time, When they are signed in, Then they are offered to change their password.
  - Given that offer, When they set a new acceptable password, Then only the new one works from then on.
  - Given that offer, When they keep the password, Then they carry on working and the same password still works.
  - Given a staff member who has already answered the offer, When they sign in again, Then it is not shown.
- **Predicted outcome:** metric: share of first staff sign-ins that show the offer · baseline: none, new system (ASSUMED ⏳) · target: 100% · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: any case below the target.
- **Tests:** `ACC-BR-06-E2E-TST-01` (offer shown), `ACC-BR-06-E2E-TST-02` (password changed), `ACC-BR-06-E2E-TST-03` (password kept), `ACC-BR-06-E2E-TST-04` (offer not repeated)
- **Linked to:** `ACC-DEC-07`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-BR-07: A block can be lifted, with a reason, by those who may block that person
A mistaken or served block must not last forever. Unblocking follows the same hierarchy as blocking (NEWS-BR-11, NEWS-BR-23).
- **Owner:** yurkenchik
- **Beneficiary:** a blocked person (a way back); the magazine (mistakes can be corrected)
- **Invariant:** every lifted block was lifted by an Administrator allowed to block that person, and has a reason.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a blocked Reader, Author or Editor, When any Administrator unblocks them with a reason, Then they can sign in and act in the roles they held before.
  - Given a blocked Human Administrator, When a System Administrator unblocks them with a reason, Then they can act again; When a Human Administrator tries to, Then it is refused.
  - Given an Administrator unblocking a person, When they give no reason, Then it is refused and the block stays.
- **Predicted outcome:** metric: number of blocks lifted without a reason or by someone not allowed to · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: one such case.
- **Tests:** `ACC-BR-07-E2E-TST-01` (unblock restores access and roles), `ACC-BR-07-E2E-TST-02` (hierarchy kept), `ACC-BR-07-E2E-TST-03` (no reason, no unblock)
- **Linked to:** `ACC-DEC-08`, `NEWS-BR-11`, `NEWS-BR-23`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-BR-08: The block screen lasts exactly as long as the block
A browser that has shown a person their block keeps showing only the reason, signed in or not (NEWS-BR-11). Once the person is unblocked, their next visit clears it. Another browser is an accepted limit (NEWS-BTL-03).
- **Owner:** yurkenchik
- **Beneficiary:** the magazine (a block is not avoided by signing out); an unblocked person (not locked out by an old screen)
- **Invariant:** a browser that has shown the block screen shows nothing else while the block is in force, and stops showing it at the first visit after the unblock.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a blocked person who saw the block screen, When they return to the same browser days later without signing in, Then they still see only the reason.
  - Given a person unblocked since their last visit, When they open the magazine in that browser, Then the block screen is gone and they can read and sign in.
- **Predicted outcome:** metric: number of visits showing the block screen after an unblock, or articles after a block, in the same browser · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: one such case.
- **Tests:** `ACC-BR-08-E2E-TST-01` (screen stays while blocked), `ACC-BR-08-E2E-TST-02` (screen clears after the unblock)
- **Linked to:** `ACC-DEC-09`, `ACC-DEC-14`, `NEWS-BR-11`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-BR-09: Only the person deletes their own account
A Reader, Author, Editor or Human Administrator can end their account whenever they want. Nobody can do it for them: an Administrator's tool is the block. A System Administrator is managed only outside the application (NEWS-BR-23).
- **Owner:** yurkenchik
- **Beneficiary:** every account holder (can leave for good)
- **Invariant:** every deletion was made by the account's own holder, or automatically under ACC-BR-10.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a signed-in Reader, Author, Editor or Human Administrator, When they delete their account, Then they are signed out everywhere, can no longer sign in, and their email and password are erased (the erasure is ASSUMED ⏳).
  - Given an Administrator of either level, When they try to delete someone else's account, Then it is refused.
  - Given a System Administrator, When they try to delete their own account in the application, Then it is refused.
  - Given a blocked person, When they try to delete their account, Then it is refused: a blocked account can do nothing (NEWS-BR-11).
- **Predicted outcome:** metric: number of accounts deleted by anyone but their holder, outside ACC-BR-10 · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: one such case.
- **Tests:** `ACC-BR-09-E2E-TST-01` (own account deleted), `ACC-BR-09-E2E-TST-02` (Administrator refused), `ACC-BR-09-E2E-TST-03` (System Administrator refused), `ACC-BR-09-E2E-TST-04` (blocked person refused)
- **Linked to:** `ACC-DEC-10`, `NEWS-BR-23`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-BR-10: A blocked account is deleted 3 months after the block
A block that nobody lifts ends in deletion, with no one having to act. An unblock before then cancels it, and a later block starts a new 3 months.
- **Owner:** yurkenchik
- **Beneficiary:** the magazine (no blocked accounts kept forever)
- **Invariant:** no account stays blocked for longer than 3 months, and none is deleted automatically without a block that old.
- **Acceptance:** each case below, as Given / When / Then:
  - Given an account blocked on 10 January and never unblocked, When 10 April comes, Then the account is deleted with the same effect as in ACC-BR-09.
  - Given an account blocked on 10 January, When it is 9 April, Then it still exists and can be unblocked.
  - Given an account unblocked before the 3 months pass, When the original date comes, Then nothing is deleted.
  - Given an account unblocked and later blocked again, When 3 months pass from the second block, Then it is deleted then, not earlier.
- **Predicted outcome:** metric: number of accounts still blocked after 3 months, or deleted automatically before them · baseline: none, new system (ASSUMED ⏳) · target: 0 · window: one run of the demo scenarios · attribution: every such case in the run is counted · instrument: ACC-FR-01 and the stored accounts · falsifier: one such case.
- **Tests:** `ACC-BR-10-E2E-TST-01` (deleted at 3 months), `ACC-BR-10-E2E-TST-02` (not deleted earlier), `ACC-BR-10-E2E-TST-03` (unblock cancels), `ACC-BR-10-E2E-TST-04` (second block restarts the time)
- **Linked to:** `ACC-DEC-11`
- **Re-validation:** R1 ⏳ · R2 ⏳

---

## 2. Technical / Functional Requirements (`ACC-FR-NN`)

### ACC-FR-01: Every change to an account is recorded with who did it, when and why
NEWS-FR-04 already asks for role changes and blocks to be recorded. Accounts adds the actions this document introduces. The record outlives the account, but keeps only its ID.
- **Owner:** yurkenchik
- **Invariant:** no record is changed or removed, and none holds a password.
- **Acceptance:** each case below, as Given / When / Then:
  - Given an account that is opened, created by an Administrator, given or stripped of a role, blocked, unblocked or deleted, When the action succeeds, Then a record names the actor, the action, the account and the time, and the reason for a block or an unblock.
  - Given an automatic deletion, When it happens, Then the record names the system as its actor.
  - Given a deleted account, When its records are read, Then they identify it by its ID only, with no email (ASSUMED ⏳).
- **Predicted property:** 100% of these actions have a record · falsifier: one action without a record, or one record holding a password or a deleted person's email.
- **Tests:** `ACC-FR-01-INT-TST-01` (every action recorded), `ACC-FR-01-INT-TST-02` (automatic deletion recorded), `ACC-FR-01-INT-TST-03` (no personal data after deletion)
- **Linked to:** `ACC-DEC-08`, `ACC-DEC-10`, `ACC-DEC-11`, `NEWS-FR-04`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-FR-02: The first System Administrator comes from a separate seeder
Without a System Administrator nobody can create a Human Administrator, and the application may never create one (NEWS-BR-23). The operator runs the seeder when an environment is set up.
- **Owner:** yurkenchik
- **Invariant:** the application itself offers no way to create a System Administrator.
- **Acceptance:** each case below, as Given / When / Then:
  - Given an environment with no System Administrator, When the operator runs the seeder with an email and an acceptable password, Then one System Administrator exists and can sign in.
  - Given an environment that already has one, When the seeder runs again, Then nothing changes (ASSUMED ⏳).
  - Given a password that breaks ACC-BR-03, When the seeder runs, Then nothing is created and the operator is told why.
- **Predicted property:** exactly 1 System Administrator after any number of seeder runs · falsifier: a second one, or a changed first one.
- **Tests:** `ACC-FR-02-INT-TST-01` (first run creates one), `ACC-FR-02-INT-TST-02` (second run changes nothing), `ACC-FR-02-INT-TST-03` (bad password refused)
- **Linked to:** `ACC-DEC-13`, `ACC-DEC-04`, `NEWS-BR-23`
- **Re-validation:** R1 ⏳ · R2 ⏳

### ACC-FR-03: Other modules can tell that an account was deleted
Articles and comments outlive their author's account and must be shown as "Former author" and "deleted user". Accounts does not show them; it makes the deletion known and depends on no module that uses it (NEWS-FR-02).
- **Owner:** yurkenchik
- **Invariant:** a deleted account is never reported as an existing one.
- **Acceptance:** each case below, as Given / When / Then:
  - Given a deleted account, When a module asks Accounts about its ID, Then the answer is that the account was deleted, with no personal data.
  - Given an ID that never existed, When a module asks about it, Then the answer differs from the one for a deleted account.
- **Predicted property:** 100% of questions about deleted accounts are answered as deleted · falsifier: one answered as existing, or as never having existed.
- **Tests:** `ACC-FR-03-INT-TST-01` (deleted account reported), `ACC-FR-03-INT-TST-02` (unknown ID told apart)
- **Linked to:** `ACC-DEC-12`, `NEWS-FR-02`
- **Re-validation:** R1 ⏳ · R2 ⏳

---

## 3. Decisions (`ACC-DEC-NN`)

Index only; the full rows are in [`DECISIONS.md`](./DECISIONS.md). `NEWS-DEC` rows are listed when a requirement here links to them.

| ID | Date | Decision | Status |
|----|------|----------|--------|
| `ACC-DEC-01` | 2026-12-25 | A Visitor has no data at all. Becoming a Reader takes an email and a password, nothing else; the profile is filled in later, in User profile | in force |
| `ACC-DEC-02` | 2026-12-21 | No email confirmation in the first version; one account per email | in force |
| `ACC-DEC-03` | 2026-12-25 | Letter case in an email counts: two spellings that differ only in case are two emails | in force |
| `ACC-DEC-04` | 2026-12-25 | A password has at least 10 characters, at least one capital letter, one digit and one special character; its letters are Latin only | in force |
| `ACC-DEC-05` | 2026-12-21 | No cool-down or lock-out after wrong sign-in attempts | in force |
| `ACC-DEC-06` | 2026-12-21 | No forgotten-password feature; handled by the operator outside the application | in force |
| `ACC-DEC-07` | 2026-12-25 | The Administrator sets a staff member's first password. At the first sign-in the offer to change it is always shown; keeping or changing it is the person's choice | in force |
| `ACC-DEC-08` | 2026-12-25 | A block can be lifted, with a reason, by the same Administrators who may block that person | in force |
| `ACC-DEC-09` | 2026-12-25 | The block screen stays in the browser until the person is unblocked; their next visit after that clears it | in force |
| `ACC-DEC-10` | 2026-12-25 | Only the person deletes their own account, Readers and staff alike. No Administrator deletes anyone's account | in force |
| `ACC-DEC-11` | 2026-12-25 | A blocked account is deleted automatically 3 months after the block; an unblock before then cancels the deletion | in force |
| `ACC-DEC-12` | 2026-12-25 | After a deletion, the person's articles show "Former author" and their comments "deleted user" | in force |
| `ACC-DEC-13` | 2026-12-21 | A separate seeder creates the first System Administrator | in force |
| `ACC-DEC-14` | 2026-12-21 | NEWS-BTL-03 stays accepted: a blocked person can read from another browser | in force |
| `NEWS-DEC-58` | 2026-12-18 | Staff accounts are created only by an Administrator | in force |

---

## 4. Bottlenecks & risks (`ACC-BTL-NN`)

| ID | Risk | Affects | Logged | Status |
|----|------|---------|--------|--------|
| ACC-BTL-01 | **One mailbox, several accounts.** Most mail providers ignore letter case, so one person can open several accounts by changing it, a blocked person included | ACC-BR-02, ACC-BR-08 | 2026-12-25 | accepted — the owner kept letter case after this was raised (ACC-DEC-03) |
| ACC-BTL-02 | **Unlimited password guessing.** Wrong attempts have no consequence for the account; only the general per-client request limit slows guessing | ACC-BR-04 | 2026-12-25 | accepted (ACC-DEC-05) |

---

## 5. Re-validation ledger

| Requirement | R1 Value | R2 Feasibility | R3 Adversarial | State |
|-------------|:--------:|:--------------:|:--------------:|-------|
| `ACC-BR-01` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-BR-02` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-BR-03` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-BR-04` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-BR-05` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-BR-06` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-BR-07` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-BR-08` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-BR-09` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-BR-10` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-FR-01` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-FR-02` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |
| `ACC-FR-03` | ⏳ | ⏳ | — | Draft — waiting for the owner's review |

Legend: ✅ passed · ⏳ in progress · ❌ failed · — not yet / N/A.

---

## 6. Production-ready gate

Measured when the `feature/accounts` run reaches its final check.

| Axis | Score | ≥95%? |
|------|:-----:|:-----:|
| Requirement→Test | — | — |
| Requirement→Impl | — | — |
| Test→Requirement | — | — |
| Failure-mode coverage | — | — |
