# Validation pass — Boundary integrity

- **Pass:** boundary-integrity
- **Design:** docs/news-magazine/system-design.md · **Run at:** 2026-12-19
- **Verdict:** SOUND

## Findings

### CORRECTION C-02
- **Finding:** Email and push delivery is an external dependency. It is listed as a test seam in §6, but it is missing from §2's external dependencies and has no failure story.
- **Cites:** Boundary integrity — "a network hop with no failure story"; ISO-049 (declared external dependencies); system-design.md §2 and §6.
- **Proposal:** add a §2 row for email and push delivery, needed by Notifications. If a send fails, the action that caused it stands, and the failed send is logged in full (message, recipient, error, request ID, time) for a manual replay. This is the same rule as a failing event receiver (Q-D11).
- **Cost:** none. One row; it reuses a decided rule.
- **Verdict-if-ignored:** SOUND-WITH-CONDITIONS

Resolution (owner, 2026-12-19): accepted as proposed. Applied in system-design.md §2.

Checked otherwise:
- client ↔ server: trust, validation, idempotency and rate limit;
- the per-request account check;
- module data ownership in both stores;
- the private S3 bucket.
