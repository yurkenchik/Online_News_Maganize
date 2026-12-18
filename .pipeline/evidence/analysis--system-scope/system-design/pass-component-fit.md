# Validation pass — Component fit

- **Pass:** component-fit
- **Design:** docs/news-magazine/system-design.md · **Run at:** 2026-12-19
- **Verdict:** SOUND

## Findings

### CORRECTION C-01
- **Finding:** Editorial "tells" the Administrators and the Author (I-4, `NEWS-BR-03`, `NEWS-BR-22`), while Notifications owns "alerts to staff". Two components could end up owning the sending of staff alerts.
- **Cites:** Component fit — "two components now own the same fact"; `BUSINESS_ANALYSIS.md` §0.4 (Notifications owns alerts to staff, BRU-09); system-design.md §1 and §4 I-4.
- **Proposal:** Editorial only decides that an alert is due and raises an event. Notifications is the only module that sends anything. The events are "review window missed" and "no active Editor"; the alert reaches the Administrators and the Author through Notifications.
- **Cost:** none. Two more in-process events in §5. Nothing is built yet.
- **Verdict-if-ignored:** SOUND-WITH-CONDITIONS

Resolution (owner, 2026-12-19): accepted. Editorial demands the alert and Notifications completes it; each keeps its own responsibility (NEWS-DEC-60). Applied in system-design.md §1, §3 row 4, §5.
