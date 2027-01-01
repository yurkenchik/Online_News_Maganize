> **Status:** living register · **Feature:** ACC · **Fragment:** BLOCKERS.
> **Created:** 2026-12-26 · **Last updated at:** 2026-12-26 · **Last updated by:** yurkenchik

# Accounts — Blockers, Risks, Open Questions

> IDs are never reused, and an entry is resolved in place, never deleted. The risks are the ones `REQUIREMENTS.md` §4 lists against the requirements.

## 1. Blockers

None open on 2026-12-26. OWNER-STATED (every question raised so far is answered).

## 2. Risks

OWNER-STATED 2026-12-21..26 — accepted by the owner, or following directly from the owner's choice; likelihood and impact are ASSUMED ⏳ (the agent's estimate).

| ID | Risk | Likelihood · impact | Mitigation / next step | Owner | Status | Provenance |
|----|------|---------------------|------------------------|-------|--------|------------|
| ACC-BTL-01 | One mailbox can hold several accounts that differ only in letter case, so a blocked person can return at once | medium · low | None in the first version; the new account can be blocked too | yurkenchik | accepted 2026-12-25 (ACC-DEC-03) | OWNER-STATED |
| ACC-BTL-02 | Wrong sign-in attempts have no consequence, so a password can be guessed for as long as someone tries | medium · medium | The password rule (ACC-BR-03) and the general per-client request limit slow it down | yurkenchik | accepted 2026-12-21 (ACC-DEC-05) | OWNER-STATED |
| ACC-BTL-03 | A mistaken block cannot be undone | low · high for the person | The reason is mandatory (NEWS-BR-11); the person can sign up again with another email, or with the same one after the deletion | yurkenchik | accepted 2026-12-26 for the first version (ACC-DEC-15) | OWNER-STATED |
| ACC-BTL-04 | Whoever finds a signed-in device can change the password and lock the owner out | low · high for the person | The operator handles it outside the application, as with a forgotten password (ACC-DEC-06) | yurkenchik | accepted 2026-12-26 (follows from ACC-DEC-19) | OWNER-STATED |

## 3. Open questions

None. ACC-Q-01..03 were resolved on 2026-12-26 (`DECISIONS.md` §2). OWNER-STATED.
