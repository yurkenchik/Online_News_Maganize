# Validation pass — Blast radius

- **Pass:** blast-radius
- **Design:** docs/news-magazine/system-design.md · **Run at:** 2026-12-19
- **Verdict:** SOUND

## Findings

No findings.

Checked the hot paths and how each stays safe:
- **The per-request Accounts read** runs on every request. It is intended, because it is the price of `NEWS-BR-11` holding at once (Q-D10). At this scale it is one PostgreSQL read. If PostgreSQL is down, everything that needs a person fails explicitly and nothing is half-saved (§2). Where the check sits is carried forward (§8, PARK-012).
- **Publishing:** a notification failure can never undo or block a publication (§5 effect order, Q-D11).
- **Scheduled jobs:** they cannot act twice or early, because each acts at its window's end and records its outcome (§7).
- **Switching a module off** retains its data, so switching it back on cannot lose anything (§2 Features).
