> **Status:** draft · **Created:** 2026-12-26 · **Last updated at:** 2026-12-30 · **Last updated by:** yurkenchik
> **Feature:** ACC · **Fragment:** core-design.

# Accounts — Core

## 1. TL;DR

Accounts holds each person's email, password, roles and status, and every request is checked against it. The most important thing to know: **a block is final**. Nothing lifts it, and 3 months later the account is deleted for good. OWNER-STATED

## 2. Why?

OWNER-STATED 2026-12-16..26.

- **Problem:** no module can work without knowing who a person is and what they may do.
- **Why now:** Editorial and News feed build on Accounts, and the project ends on 2026-12-30 (NEWS-DEC-70).
- **Why this shape:** one small state machine keeps the rules about blocking and deletion in one place, and Accounts knows none of the modules that use it (`NEWS-FR-02`).

## 3. Key Concepts

### Account status
Active, then blocked or deleted; blocked, then deleted. Never back. `OWNER-STATED`

### Account check
Before every action the current status and roles are read from Accounts. The token only says who the person is. `OWNER-STATED`

### Block mark
What a browser keeps after showing the block screen. It keeps the screen up without a token, until the account is deleted. `OWNER-STATED`

### Sign-in number
Raised by a password change, so that every other device must sign in again (ACC-DEC-25). `OWNER-STATED`

### Due day
The day a blocked account is deleted: 3 months after the block, or the last day of a shorter month (ACC-DEC-23). It is saved with the block, and a daily task deletes every account that is due (ACC-DEC-30). `OWNER-STATED`

## 4. Impact

OWNER-STATED — from `system-design.md` §3 and §8.

| Touches | How | Blast radius |
|---------|-----|--------------|
| every module | reads the person's status and roles through the account check | hot path: every signed-in request reads PostgreSQL |
| User profile | will create a profile on `accounts.created` and erase it on `accounts.deleted` | contract: one new event |
| Editorial, Engagement | will show "Former author" and "deleted user" when Accounts answers "deleted" | contract: one new answer |

## 5. Document Set

VERIFIED (the files exist in this workspace).

- [README.md](README.md)
- [CONTEXT.md](CONTEXT.md)
- [BUSINESS_ANALYSIS.md](BUSINESS_ANALYSIS.md)
- [REQUIREMENTS.md](REQUIREMENTS.md)
- [DECISIONS.md](DECISIONS.md)
- [BLOCKERS.md](BLOCKERS.md)
- [system-design.md](system-design.md)
- [happy-path.md](happy-path.md)
