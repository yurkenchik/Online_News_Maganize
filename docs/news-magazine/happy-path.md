> **Status:** agreed · **Created:** 2026-12-19 · **Last updated at:** 2026-12-26 · **Last updated by:** yurkenchik
> **Feature:** NEWS · **Fragment:** happy-path.

# Online News Magazine — Happy Path

> The end-to-end success scenarios of the first usable version: the core chain of `NEWS-BR-12` (Accounts, Editorial, News feed), plus the profile and notification steps the design adds. Each scenario is drawn only from the confirmed requirements and the owner's design in `system-design.md`. They become the E2E test skeletons. Failure and edge flows belong in `BLOCKERS.md` and in each requirement's Acceptance.

## Scenario 1 — A Visitor signs up and becomes a Reader

- **Actor:** a Visitor
- **Trigger:** `POST /v1/accounts` with an email address and a password (request)
- **Flow:**
  ```
  sign-up request ──► Accounts saves the account and `accounts.created` in one transaction ──► 201 Created
      ──► the dispatcher delivers `accounts.created` ──► User profile creates the person's profile
  ```
- **Outcome:** the person is a Reader at Free (the Subscription system is off) and has one profile, identified by their account ID. Accounts records the account; User profile records the profile.
- **Requirement(s):** NEWS-BR-06, NEWS-BR-09, NEWS-BR-13 · design I-13, NEWS-DEC-60, NEWS-DEC-61 — OWNER-STATED
- **Covered by:** NEWS-BR-13-E2E-TST-01

## Scenario 2 — An Administrator creates staff accounts

- **Actor:** a Human Administrator
- **Trigger:** a request to create an Author's account and an Editor's account (request)
- **Flow:**
  ```
  Administrator's request ──► per-request check reads status and roles from Accounts
      ──► Accounts creates each staff account (refuses Administrator + Editor/Author) ──► `accounts.created` ──► profiles created
  ```
- **Outcome:** the magazine has an Author and an active Editor, each with a profile. Accounts records the accounts and roles. At their first sign-in each is offered to change the password they were given (ACC-BR-06).
- **Requirement(s):** NEWS-BR-05, NEWS-BR-13 · NEWS-DEC-58 · design I-5, I-6 — OWNER-STATED
- **Covered by:** NEWS-BR-13-E2E-TST-02

## Scenario 3 — An Author's article is approved and published

- **Actor:** an Author, then an Editor
- **Trigger:** the Author submits a draft (request); the Editor approves it (`POST /v1/editorial/articles/{articleId}/approvals`)
- **Flow:**
  ```
  draft ──► submitted (Editorial reads the active Editor count from Accounts; the 48-hour window starts)
      ──► Editor approves within 48 hours ──► published: Editorial saves the state and "article published" together
      ──► the dispatcher delivers "article published" ──► Notifications tells the Readers who follow its kind
  ```
- **Outcome:** the article is published. Editorial records every state change; the Readers who chose it are notified.
- **Requirement(s):** NEWS-BR-01, NEWS-BR-14, NEWS-BR-19, NEWS-BR-22 · design I-1, I-2, I-12 — OWNER-STATED
- **Covered by:** NEWS-BR-12-E2E-TST-01

## Scenario 4 — A Visitor finds and reads the article

- **Actor:** a Visitor (no account)
- **Trigger:** opens the home page, a section, or searches (request)
- **Flow:**
  ```
  home page / section / search ──► News feed lists published, not taken-down articles ──► the Visitor opens the article
  ```
- **Outcome:** the Visitor reads the article. No article is exclusive while the Subscription system is off. News feed records the view.
- **Requirement(s):** NEWS-BR-06, NEWS-BR-12, NEWS-BR-15 · design I-11a — OWNER-STATED
- **Covered by:** NEWS-BR-12-E2E-TST-01, NEWS-BR-12-E2E-TST-02

## Scenario 5 — A Reader comments on the published article

- **Actor:** a Reader (signed in, one JWT)
- **Trigger:** `POST` a comment with an `Idempotency-Key` (request)
- **Flow:**
  ```
  comment request ──► per-request check (active, roles) ──► Engagement checks the article is published
      ──► comment saved ──► 201 Created (a repeat with the same key replays the same response)
  ```
- **Outcome:** the comment appears with the Reader's name and picture, read from User profile. Engagement records the comment.
- **Requirement(s):** NEWS-BR-16 · design I-11b, I-15 — OWNER-STATED
- **Covered by:** NEWS-BR-16-E2E-TST-01
