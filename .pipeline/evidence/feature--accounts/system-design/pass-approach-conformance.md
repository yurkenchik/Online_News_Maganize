# Validation pass — Approach conformance

- **Pass:** approach-conformance
- **Design:** docs/accounts/system-design.md · **Run at:** 2026-12-26
- **Verdict:** SOUND

## Findings

No findings.

Checked against `docs/accounts/system-design.md` and the change to `docs/news-magazine/system-design.md`:
- Accounts is a real state machine: three states, one owner, no way back from blocked or deleted (§1).
- The scheduled deletion belongs to Accounts, which re-checks that the account is blocked and due (A-4), so a late or repeated run does no harm.
- Both events are raised only for a saved change, and each carries what a receiver needs (§5).
- The Accounts pages are thin and hide no invariant: every rule in §4 is guarded by Accounts, the Account check or the Seeder.
