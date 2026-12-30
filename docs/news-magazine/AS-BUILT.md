> **Status:** as-built · **Feature:** NEWS · **Fragment:** AS-BUILT.
> **Created:** 2026-12-30 · **Last updated at:** 2026-12-30 · **Last updated by:** yurkenchik · **Verified against:** online-news-magazine @ 33245f2

# Online News Magazine — As Built

Accounts is the first module built; its behaviour is in [`../accounts/AS-BUILT.md`](../accounts/AS-BUILT.md). This file holds what every module shares.

## 1. Behaviour

| Behaviour | Where (code citation) | Provenance |
|---|---|---|
| Every API request is checked at the edge first: who is asking, and whether they are blocked | `src/main/java/com/onlinenewsmagazine/platform/presentation/AuthenticationFilter.java:43` | VERIFIED 2026-12-30 |
| An event reaches its receivers after the sender's change is saved; a failing receiver is logged and harms nobody | `src/main/java/com/onlinenewsmagazine/platform/infrastructure/InProcessEventPublisher.java:41` | VERIFIED 2026-12-30 |
| Modules meet only through published contracts; the build fails otherwise | `src/test/java/com/onlinenewsmagazine/architecture/ArchitectureRulesTest.java` | VERIFIED 2026-12-30 |
| The web pages are plain files that get all data from the API | `src/main/resources/static/shared/magazine.js:7` | VERIFIED 2026-12-30 |

## 2. Configuration that changes behaviour

See the Accounts file; nothing else is configurable yet.

## 3. Known gaps vs the design

| Gap | Design says | System does | Tracked in |
|---|---|---|---|
| The other modules | all modules of the module map | only Accounts and the shared parts it needs exist | NEWS-DEC-70 |
