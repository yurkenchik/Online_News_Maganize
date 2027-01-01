# Validation pass — Invariant safety

- **Pass:** invariant-safety
- **Design:** docs/accounts/system-design.md · **Run at:** 2026-12-26
- **Verdict:** SOUND

## Findings

No findings.

Checked on the paths that are not the happy one, and written into the design while drafting:
- two sign-ups with one email at the same moment: the store refuses the second (A-1);
- a block with no scheduled deletion cannot exist: both are saved together (A-3);
- a deletion that falls due while the server or the database is down runs when it is back (§2);
- a retried `accounts.created` arriving after `accounts.deleted` creates nothing (§5);
- a password change while another device is signed in: the older token is refused (A-8).
