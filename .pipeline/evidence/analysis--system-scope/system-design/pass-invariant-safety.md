# Validation pass — Invariant safety

- **Pass:** invariant-safety
- **Design:** docs/news-magazine/system-design.md · **Run at:** 2026-12-19
- **Verdict:** SOUND

## Findings

### CORRECTION C-03
- **Finding:** I-13 says User profile "creates the one profile with the account". But Accounts announces nothing (Q-D7) and depends on no module (`NEWS-FR-02`), so User profile is never told that an account was created. The stated guard cannot run on the sign-up path or the staff-creation path.
- **Cites:** Invariant safety — "an invariant enforceable only on the happy path"; system-design.md §1 "Accounts announces nothing", §4 I-13; `NEWS-FR-02`.
- **Proposal:** a profile is identified by the account's ID and is created the first time anyone needs it. That happens when the person first opens or changes their profile, or when another module first asks for their name and picture. Until then, defaults apply. One account ID gives at most one profile, so I-13 holds on every path without Accounts telling anyone.
- **Cost:** none. The I-13 guard text changes.
- **Verdict-if-ignored:** UNSOUND

Resolution (owner, 2026-12-19): accepted with a different fix. Accounts raises `accounts.created` after saving, and User profile creates the profile, identified by the account ID (NEWS-DEC-60, revises Q-D7). Applied in system-design.md §1, §3 row 5, §4 I-13, §5.

Checked otherwise:
- I-1 to I-12 and I-14 to I-16 hold on every path, including with Subscriptions or Advertising switched off (§2 Features);
- when MongoDB is down, scheduled jobs act at their next run (§2);
- I-7 holds with no token, through the browser mark.
