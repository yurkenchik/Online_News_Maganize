> **Status:** draft · **Created:** 2026-12-26 · **Last updated at:** 2026-12-30 · **Last updated by:** yurkenchik
> **Feature:** ACC · **Fragment:** happy-path.

# Accounts — Happy Path

> The success scenarios of Accounts, drawn from the confirmed requirements and `system-design.md`. They become the E2E test skeletons. Refusals are in each requirement's Acceptance.

## Scenario 1 — A Visitor becomes a Reader and signs in

- **Actor:** a Visitor
- **Trigger:** sends an email and a password (request)
- **Flow:**
  ```
  email + password ──► both rules checked ──► account and record saved together ──► `accounts.created` raised ──► sign in ──► one token for 24 hours
  ```
- **Outcome:** the person is a Reader. Accounts recorded the account.
- **Requirement(s):** ACC-BR-01, ACC-BR-02, ACC-BR-03, ACC-BR-04 — OWNER-STATED
- **Covered by:** ACC-BR-01-E2E-TST-01, ACC-BR-04-E2E-TST-01

## Scenario 2 — An environment gets its staff

- **Actor:** the operator, then a System Administrator, then an Editor
- **Trigger:** the operator runs the Seeder
- **Flow:**
  ```
  Seeder ──► System Administrator signs in ──► creates an Editor with a first password
      ──► the Editor signs in, is offered to change the password, changes it ──► only the new password works
  ```
- **Outcome:** the magazine has a System Administrator and an Editor whose password nobody else knows.
- **Requirement(s):** ACC-FR-02, ACC-BR-05, ACC-BR-06 — OWNER-STATED
- **Covered by:** ACC-FR-02-INT-TST-01, ACC-BR-05-E2E-TST-01, ACC-BR-06-E2E-TST-02

## Scenario 3 — A person who breaks the rules is blocked, and the account ends

- **Actor:** a Human Administrator, then the system
- **Trigger:** the Administrator blocks a Reader and gives a reason (request)
- **Flow:**
  ```
  block + reason ──► status, record and the due day of the deletion saved together
      ──► the person's next request shows only the reason; the browser keeps the mark
      ──► due day ──► the daily task deletes the account, `accounts.deleted` raised ──► the next visit clears the mark
  ```
- **Outcome:** the email is free again, and that browser reads as a Visitor. Only the ID stays in the history.
- **Requirement(s):** NEWS-BR-11, ACC-BR-08, ACC-BR-10, ACC-FR-01 — OWNER-STATED
- **Covered by:** ACC-BR-08-E2E-TST-01, ACC-BR-08-E2E-TST-02, ACC-BR-10-E2E-TST-01

## Scenario 4 — A person changes their password

- **Actor:** any person with an active account
- **Trigger:** sends a new password (request)
- **Flow:**
  ```
  new password ──► rule checked ──► saved with a higher sign-in number ──► this device gets a new token; the others sign in again
  ```
- **Outcome:** only the new password works.
- **Requirement(s):** ACC-BR-12, ACC-BR-03 — OWNER-STATED
- **Covered by:** ACC-BR-12-E2E-TST-01

## Scenario 5 — An Editor stops being an Editor

- **Actor:** a Human Administrator
- **Trigger:** takes the Editor role from a person who is also an Author (request)
- **Flow:**
  ```
  remove Editor ──► Accounts keeps Author, saves the record ──► the person's next request is checked with Author only
  ```
- **Outcome:** the person is an Author and nothing else.
- **Requirement(s):** ACC-BR-11 — OWNER-STATED
- **Covered by:** ACC-BR-11-E2E-TST-02

## Scenario 6 — A person leaves for good

- **Actor:** a Reader, an Author, an Editor or a Human Administrator
- **Trigger:** deletes their own account (request)
- **Flow:**
  ```
  delete ──► email and password erased ──► `accounts.deleted` raised ──► every device is signed out
      ──► another module asks about the ID ──► "deleted", with no personal data
  ```
- **Outcome:** the account no longer exists; what the person wrote can be shown without naming them.
- **Requirement(s):** ACC-BR-09, ACC-FR-03 — OWNER-STATED
- **Covered by:** ACC-BR-09-E2E-TST-01, ACC-FR-03-INT-TST-01
