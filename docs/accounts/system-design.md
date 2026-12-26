> **Status:** draft · **Created:** 2026-12-26 · **Last updated at:** 2026-12-26 · **Last updated by:** yurkenchik
> **Feature:** ACC · **Fragment:** system-design.

# Accounts — System Design

> How Accounts behaves. The conventions of the whole system (one server, queries and events, outbox, idempotency, logging) are in [`../news-magazine/system-design.md`](../news-magazine/system-design.md) and are not repeated. **OWNER-STATED** marks the owner's answers of 2026-12-18 to 2026-12-26. **ASSUMED ⏳** marks a detail the agent proposes; the owner's approval of this document (`pipeline approve`) accepts it.

## 1. Component map — SD-01

| Component | Responsibility (one sentence, no "and") | Design approach | New / changed / reused | Provenance |
|-----------|------------------------------------------|-----------------|------------------------|------------|
| Accounts | Holds the truth about each account: its email, password, roles, status | Layered / hexagonal (DDD) · request/response · state-machine-centric (active → blocked → deleted, or active → deleted) · batch / scheduled (the 3-month deletion) · event-driven (tells others what happened) | new | OWNER-STATED 2026-12-18 (NEWS-DEC-59) |
| Account check | Decides on every request who is asking, from the current state in Accounts | Request/response (synchronous) | new | OWNER-STATED 2026-12-18 (NEWS-DEC-62) |
| Seeder | Creates the first System Administrator when the operator runs it | Batch / scheduled (run by hand, once per environment) | new | OWNER-STATED 2026-12-21 (ACC-DEC-13) |
| Accounts pages | Shows a person the account actions they may take | CRUD / thin (every rule stays in Accounts) | new | OWNER-STATED 2026-12-16 (NEWS-DEC-16) |

**The life of an account** (OWNER-STATED 2026-12-25..26): it starts **active**. An Administrator's block makes it **blocked**, which is final. It ends **deleted**, by its holder while active, or by the system 3 months after a block. Nothing leads back to active, and nothing leaves deleted. For the rest of the system an existing account is still only active or blocked; "deleted" means there is no account any more, only its ID.

**What is left after a deletion** (OWNER-STATED, ACC-DEC-21): the account's ID, the fact that it was deleted, and its history with IDs only. The email and the password are erased in the same step, so the email is free at once.

## 2. Boundaries, dependencies and features — SD-01, SD-05

**Boundaries** (trust, ownership, transport)

| Boundary | Between | Kind (trust / ownership / transport) | Handled by (validation, mapping, failure story) |
|----------|---------|--------------------------------------|-------------------------------------------------|
| Person ↔ Accounts | Accounts pages ↔ Accounts | trust · transport | every rule is checked in Accounts, whatever the page checked before; a refusal says what to correct; a wrong email and a wrong password get the same answer, so nobody learns which emails have an account at sign-in (ASSUMED ⏳) |
| Token ↔ Account check | the browser ↔ Account check | trust | the token is trusted only for who the person is; status, roles and the sign-in number (§4, I-7) are read from Accounts on every request (OWNER-STATED, Q-D10) |
| Block mark ↔ Account check | the browser ↔ Account check | trust | the mark holds the blocked account's ID, protected against tampering, so nobody can write one to read another person's block reason (ASSUMED ⏳) |
| Accounts ↔ other modules | Accounts ↔ every module | ownership | others ask Accounts or receive its events; nobody reads its data directly, and Accounts knows none of them (`NEWS-FR-02`, OWNER-STATED) |

**External dependencies** (ISO-049)

| Dependency | Needed by (component) | Failure story | Provenance |
|------------|-----------------------|---------------|------------|
| PostgreSQL | Accounts | requests that need a person fail with an explicit error, and nothing is half-saved; a deletion that was due meanwhile runs as soon as the database is back | OWNER-STATED 2026-12-19 (`../news-magazine/system-design.md` §2) |

**Features** (ISO-020): none. Accounts is the foundation, has no flag and cannot be switched off (OWNER-STATED 2026-12-19).

## 3. Data & control flow — SD-01

| # | From | To | What (data / command) | Sync / async |
|---|------|----|-----------------------|--------------|
| 1 | Accounts pages | Accounts | sign up, sign in, change password, delete own account; for an Administrator: create a staff account, set roles, block | sync |
| 2 | Account check | Accounts | reads the account's status, roles and sign-in number, on every request that carries a token | sync |
| 3 | Account check | Accounts | asks whether the account named in a block mark is still blocked, on every request that carries a mark | sync |
| 4 | Accounts | the scheduler | asks for the deletion of a blocked account on its due day | sync (saved with the block) |
| 5 | the scheduler | Accounts | the due day came: delete this account | async |
| 6 | Accounts | any module that listens | `accounts.created`, `accounts.deleted` | async (event) |
| 7 | any module | Accounts | asks about an account ID: existing, deleted, or never known | sync |
| 8 | Seeder | Accounts | create the first System Administrator, unless there is one | sync |

OWNER-STATED 2026-12-18..26 for the flows; row 3 is ASSUMED ⏳.

**The block screen, visit by visit** (OWNER-STATED for the behaviour, ACC-DEC-09, ACC-DEC-16):
1. A blocked person signs in with the right password, or makes any request while signed in. They get only the reason, and the browser gets the mark.
2. On every later visit with the mark, signed in or not, the Account check asks Accounts. While the account is blocked, the answer is the reason and nothing else.
3. Once the account is deleted, the same check removes the mark and the person reads as a Visitor.

**Other devices after a password change** (OWNER-STATED, ACC-DEC-25): every account has a sign-in number, and each token carries the number it was issued under. Changing the password raises the number, so older tokens are refused at their next request. The device that made the change gets a new token in the answer.

## 4. Invariants and their guardians — SD-01

I-5, I-6 and I-7 of the system design stay as they are there; here they are only made more exact.

| Invariant | Guardian (a component in §1) | Held on every path because | Provenance |
|-----------|------------------------------|----------------------------|------------|
| **A-1** No two existing accounts have exactly the same email, letter case included | Accounts | sign-up, staff creation and the Seeder all save through Accounts, and its store refuses a duplicate even when two requests arrive together | OWNER-STATED (ACC-BR-02) |
| **A-2** Every password ever accepted meets the one rule | Accounts | a password can only be made through the one rule, used by sign-up, staff creation, password change and the Seeder alike | OWNER-STATED (ACC-BR-03) |
| **A-3** A blocked account never becomes active again, and is deleted on its due day | Accounts | the state machine has no way back, and the deletion is scheduled in the same step as the block | OWNER-STATED (ACC-BR-10) |
| **A-4** Only the holder deletes an active account; a System Administrator's is never deleted | Accounts | the deletion acts only on the requester's own account, and refuses a System Administrator; the scheduled one acts only on a blocked account that is due | OWNER-STATED (ACC-BR-09) |
| **A-5** A password is changed only by the account's holder | Accounts | the change acts only on the requester's own account; no other action accepts a password for an existing account | OWNER-STATED (ACC-BR-12) |
| **A-6** Taking a role away adds or removes no other role | Accounts | roles are changed only inside the account, one at a time | OWNER-STATED (ACC-BR-11) |
| **A-7** Every change has a record, and no record holds a password or a deleted person's email | Accounts | the record is saved in the same step as the change, and has a place only for the account's ID | OWNER-STATED (ACC-FR-01) |
| **A-8** Whoever is blocked, deleted or holds an old token does nothing | Account check | it runs before every action and reads the current state; no answer is remembered between requests | OWNER-STATED (NEWS-BR-11, ACC-BR-09, ACC-DEC-25) |
| **A-9** There is at most one seeded System Administrator, whatever the number of runs | Seeder | it looks first, and does nothing but say so when one exists | OWNER-STATED (ACC-FR-02) |

**The due day** (OWNER-STATED, ACC-DEC-23): the same day of the month, 3 months later; when that month has no such day, its last day (30 November → 28 or 29 February). The deletion happens at the start of that day, in UTC (ASSUMED ⏳).

**A special character** (OWNER-STATED, ACC-DEC-24): any visible symbol that is neither a letter nor a digit. A space is allowed in a password but does not count as one.

## 5. Effects and events — SD-08

**Effect order** (ARC-087)

All effects of one use-case below are saved in **one transaction** (NEWS-DEC-61), unless a row says otherwise.

| # | Use-case | Effect | Failure semantics if the next step crashes |
|---|----------|--------|--------------------------------------------|
| 1 | Create an account | save the account | nothing is saved, the requester gets the error |
| 2 | Create an account | save the history record | nothing is saved, the requester gets the error |
| 3 | Create an account | save `accounts.created` to be sent | the account stands; sending is retried for up to 24 hours, then set aside with an alarm |
| 1 | Block an account | save the blocked status with its reason | nothing is saved, the Administrator gets the error |
| 2 | Block an account | save the history record | nothing is saved, the Administrator gets the error |
| 3 | Block an account | schedule the deletion on the due day | nothing is saved, so no block exists without its deletion |
| 1 | Delete an account | erase the email and password, keep the ID as deleted | nothing is saved, the account still exists |
| 2 | Delete an account | save the history record | nothing is saved, the account still exists |
| 3 | Delete an account | save `accounts.deleted` to be sent | the deletion stands; sending is retried for up to 24 hours, then set aside with an alarm |
| 1 | Change a password | save the new password with a higher sign-in number | nothing is saved, the old password still works |
| 2 | Change a password | save the history record | nothing is saved, the old password still works |
| 3 | Change a password | give this device a new token (after the transaction) | the new password works; the person signs in again |

**Events** (ARC-102, ARC-104)

| Event | Carries (self-sufficient payload) | Contract version |
|-------|-----------------------------------|------------------|
| `accounts.created` | event ID, account ID, roles, creation time | v1 |
| `accounts.deleted` | event ID, account ID, deletion time — no personal data | v1 |

`accounts.created` is unchanged (OWNER-STATED 2026-12-19); `accounts.deleted` is new (OWNER-STATED 2026-12-26, ACC-DEC-26).

**Events can arrive out of order** (ASSUMED ⏳): a retried `accounts.created` may come after `accounts.deleted`. A receiver that creates something for an account first asks Accounts whether the account still exists, so nothing is created for a deleted person.

## 6. Seams under test — SD-06

OWNER-STATED 2026-12-19 for the choice of real or faked (`../news-magazine/system-design.md` §6).

| Seam | Between | Real or faked in tests | Why the test sits here |
|------|---------|------------------------|------------------------|
| Clock | the due day, token lifetime ↔ real time | faked | a test moves 3 months instead of waiting |
| PostgreSQL | Accounts ↔ its store | real, in a throwaway test instance | the duplicate-email rule and the one-transaction rule live there |
| HTTP | Accounts pages ↔ Accounts | real | each requirement is proved the way a person meets it |
| Event receiver | Accounts ↔ any module | faked | Accounts knows no receiver; the test sees what was sent |

## 7. Patterns & components inventory — SD-01, SD-09

**Components**

| Component | Responsibility | Owns (writes) / Reads | Approach | Seen at | Provenance |
|-----------|----------------|-----------------------|----------|---------|------------|
| Accounts | the truth about each account | owns accounts, their history, their events | layered / hexagonal | `src/main/java/com/onlinenewsmagazine/accounts` (empty skeleton) | VERIFIED 2026-12-26 |
| Shared mechanisms (`platform`) | events, scheduling, idempotency, request checks | owns deliveries and scheduled actions | layered / hexagonal | `src/main/java/com/onlinenewsmagazine/platform` (contracts only) | VERIFIED 2026-12-26 |

**Patterns**

| Concern | The project's pattern | Seen at | Provenance |
|---------|-----------------------|---------|------------|
| Who is asking | one check at the edge, fresh on every request | `docs/news-magazine/ARCHITECTURE.md` §4 | OWNER-STATED (NEWS-DEC-62) |
| Status history | each change saved with its record | `src/main/java/com/onlinenewsmagazine/shared/StatusChange.java` | OWNER-STATED (NEWS-DEC-65) |
| Telling other modules | outbox, retries, receivers that ignore repeats | `src/main/java/com/onlinenewsmagazine/platform/application/published/OutboxWriter.java` | OWNER-STATED (NEWS-DEC-61, NEWS-DEC-64) |
| Acting at a later time | the general scheduler | `src/main/java/com/onlinenewsmagazine/platform/application/published/ScheduledActions.java` | OWNER-STATED (`../news-magazine/system-design.md` §7) |

## 8. Carried forward to Architecture — SD-09

- **Corrections touching layering, ports, or the model boundary** (DSN-010): the four obligations below.
- **The block mark needs Accounts:** today a request without a token never calls Accounts (`ARCHITECTURE.md` §4 of the system). A request with a block mark must.
- **A deleted account is a third answer:** the account check and the published queries must tell existing, deleted and unknown apart (ACC-FR-03).
- **The sign-in number** travels in the token and is compared by the account check.
- **New or changed parts:** the uses "change password", "answer the first-password offer", "delete own account" and "delete a due account", and the `accounts.deleted` event.

**Left to Architecture:** how passwords are stored, how tokens and the mark are protected, how the pages are built. ASSUMED ⏳ until decided there.

## 9. One-way decisions — SD-02

| ID | Decision | Why it is hard to reverse | Provenance |
|----|----------|---------------------------|------------|
| `ACC-DEC-15` | A block is final and ends in deletion | the data of a mistakenly blocked person is gone after 3 months | OWNER-STATED |
| `ACC-DEC-21` | A deletion erases the email and password at once | there is no way to restore an account | OWNER-STATED |
| `ACC-DEC-03` | Letter case in an email counts | once two accounts differ only in case, ignoring case would have to merge them | OWNER-STATED |
| `ACC-DEC-26` | `accounts.deleted` v1 carries only the ID and the time | other modules will build on it | OWNER-STATED |
