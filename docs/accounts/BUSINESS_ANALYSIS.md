> **Status:** draft · **Feature:** ACC · **Fragment:** BUSINESS_ANALYSIS.
> **Created:** 2026-12-26 · **Last updated at:** 2026-12-26 · **Last updated by:** yurkenchik

# Accounts — Business Analysis

> Who uses Accounts, what they do with it and the rules it obeys. The actors, roles and cross-module rules are those of [`../news-magazine/BUSINESS_ANALYSIS.md`](../news-magazine/BUSINESS_ANALYSIS.md) (§1, §4); only what Accounts adds is written here. Everything comes from the owner's answers of 2026-12-21 to 2026-12-26.

## 1. Actors and roles

OWNER-STATED 2026-12-21..26.

| Actor | Wants from Accounts | Role |
|-------|---------------------|------|
| Person without an account | to take part, not only read | Visitor |
| Reader, Author, Editor | to be recognised; to control their password; to leave for good | Reader · Author · Editor |
| Human Administrator | to staff the magazine with Authors and Editors; to stop a rule-breaker | Human Administrator |
| System Administrator | the same, and to manage Human Administrators | System Administrator |
| Operator | to give a new environment its first System Administrator | no role: works outside the application |

## 2. Use cases

OWNER-STATED 2026-12-21..26.

| ID | Use case | Primary actor | Trigger | Outcome | Requirement(s) |
|----|----------|---------------|---------|---------|----------------|
| UC-01 | Sign up | Visitor | wants to take part | has an account and is a Reader | ACC-BR-01, ACC-BR-02, ACC-BR-03 |
| UC-02 | Sign in | any account holder | returns to the magazine | is recognised with all their roles | ACC-BR-04 |
| UC-03 | Create a staff account | Administrator | a person joins the staff | the person can act in their role | ACC-BR-05, ACC-BR-06 |
| UC-04 | Take a role away | Administrator | a person stops doing that work | the person keeps only their other roles | ACC-BR-11 |
| UC-05 | Change a password | any account holder | wants a new password | only the new password works | ACC-BR-12, ACC-BR-03 |
| UC-06 | Block a person | Administrator | a person breaks the rules | they see only the reason, and the account is deleted after 3 months | NEWS-BR-11, ACC-BR-08, ACC-BR-10 |
| UC-07 | Delete one's own account | any account holder except a System Administrator | wants to leave | the account no longer exists | ACC-BR-09, ACC-FR-03 |
| UC-08 | Set up the first System Administrator | Operator | a new environment | one System Administrator exists | ACC-FR-02 |

## 3. Acceptance criteria (Given / When / Then)

OWNER-STATED 2026-12-21..26 — the main scenario of each use case; the full criteria are in `REQUIREMENTS.md`.

### UC-01 Sign up
Given a Visitor, When they give an email nobody uses and an acceptable password, Then they have an account and are a Reader (ACC-BR-01).

### UC-02 Sign in
Given an active account, When its exact email and password are given, Then the person is signed in with all their roles (ACC-BR-04).

### UC-03 Create a staff account
Given an Administrator, When they create an Author's or an Editor's account with a first password, Then that person can sign in, is offered to change the password, and can act in the role (ACC-BR-05, ACC-BR-06).

### UC-04 Take a role away
Given an Editor who is also an Author, When the Administrator takes Editor away, Then the person is still an Author and nothing else (ACC-BR-11).

### UC-05 Change a password
Given a signed-in person, When they set a new acceptable password, Then only the new one works (ACC-BR-12).

### UC-06 Block a person
Given a person who breaks the rules, When an allowed Administrator blocks them with a reason, Then they see only that reason, and 3 months later the account is deleted (NEWS-BR-11, ACC-BR-08, ACC-BR-10).

### UC-07 Delete one's own account
Given a signed-in Reader, When they delete their account, Then they can no longer sign in, and their email and password are erased (ACC-BR-09).

### UC-08 Set up the first System Administrator
Given a new environment, When the operator runs the seeder, Then one System Administrator can sign in; When it runs again, Then nothing changes (ACC-FR-02).

## 4. Business rules

OWNER-STATED — each rule is written once, as a requirement; this list only names them.

| Rule | Where |
|------|-------|
| One account per exact email | ACC-BR-02 |
| One password rule everywhere | ACC-BR-03 |
| Only an Administrator creates staff | ACC-BR-05 |
| A block is final and ends in deletion after 3 months | ACC-BR-08, ACC-BR-10 |
| Only the person deletes their own account | ACC-BR-09 |
| Taking a role away changes nothing else | ACC-BR-11 |

**Cross-module rule for later runs** (OWNER-STATED 2026-12-25, ACC-DEC-12): after a deletion the person's articles show "Former author" and their comments "deleted user". Accounts makes the deletion known (ACC-FR-03); the modules that show articles and comments show the labels.

## 5. Non-functional requirements

None set by the owner for Accounts. The history of account changes is required by ACC-FR-01 — OWNER-STATED 2026-12-26.

## 6. Scope boundaries

OWNER-STATED 2026-12-21..26.

- **In scope:** the eight use cases of §2.
- **Minimum slice:** all of them, since Editorial and News feed build on Accounts.
- **Out of scope:** unblocking · email confirmation · forgotten passwords · making a signed-up Reader staff · name, picture and settings (User profile).
- **Good-to-have, on the roadmap:** the Administrator people page and the support form for blocked people.
