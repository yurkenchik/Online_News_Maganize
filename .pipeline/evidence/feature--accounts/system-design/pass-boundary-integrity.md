# Validation pass — Boundary integrity

- **Pass:** boundary-integrity
- **Design:** docs/accounts/system-design.md · **Run at:** 2026-12-26
- **Verdict:** SOUND

## Findings

No findings.

Checked, and written into the design while drafting:
- the block mark comes back from the browser, so it is protected against tampering; without that, anyone could read another person's block reason (§2);
- sign-in gives one answer for a wrong email and a wrong password (§2). Sign-up still says that an email is taken, because ACC-BR-02 asks for it;
- `accounts.deleted` carries no personal data (§5).
