> **Status:** live profile for `online-news-magazine`.
> **Last updated at:** 2026-11-11 · Template: `development-pipeline-framework/milestones/06-pipeline-rules/profiles/pipeline.profile.template.md`.

# Pipeline Profile — `online-news-magazine`

Online news magazine. A Java / Spring Boot service (Gradle). Product scope and bounded contexts are not defined yet — they come out of Milestone 1 (Requirements) and Milestone 2 (System Design).

> **Iron Law**
> ```
> A DISABLED RULE IS AN EXPLICIT, RECORDED DECISION — NEVER A SILENT OMISSION.
> ```

---

## 1. Host inputs (consumed by the Orchestrator for placement only)

| Input | Value |
|-------|-------|
| Repository / root | `/Users/yurii/proffesional/online-news-magazine` |
| Framework path | `../development-pipeline-framework` |
| Architecture vector | `java-spring-boot` |
| Runtime framework | **Spring Boot 3.3.x** (Gradle build; Java 21 toolchain) |
| Documentation style | Not set yet — framework fragment format (README-mandatory, kebab fragments) under `docs/` once the first doc is written |
| Base package | `com.onlinenewsmagazine` — one bounded context per package, package-by-layer-within-context (`domain / application / infrastructure / presentation`); `shared` + the Spring Boot entrypoint (root package) carved out of the placement rule |

These affect **where and how** output is placed — never **what** a milestone concludes.

---

## 2. Active milestones

| Milestone | Active | Reason if `off` |
|-----------|:------:|-----------------|
| 1 · Requirements Compliance | on | |
| 2 · System Design | on | |
| 3 · Architecture | on | |
| 4 · Documentation Maintenance | off | deferred framework-wide |
| 5 · Testing | on | |
| 6 · Pipeline Rules | on | (never off — this is the gate) |

---

## 3. Active rule-sets

| Rule-set | Prefix | Active | Reason if `off` |
|----------|--------|:------:|-----------------|
| Requirements | `REQ-` | on | |
| Architecture | `ARC-` | on | |
| Testing | `TST-` | on | |
| Project Formatting | `FMT-` | on | |
| Feature Isolation | `ISO-` | on | |

Vector-specific rules applied: Java/Spring (`ARC-160/161/162/163`) — mechanically enforced by ArchUnit (`ArchitectureRulesTest`). TypeScript rules (`ARC-157/158/159/164/165/166`) are **not applicable** — vector is `java-spring-boot`.

---

## 4. Per-rule overrides

None at bootstrap. (Only `isolatable: true` rules may be added here, each with a reason.)

| Rule ID | Override | Reason |
|---------|----------|--------|
| — | — | — |

---

## 5. Severity gate policy

Defaults kept: Blocking fails the gate; Should-fix must fix-or-waive (record the waiver); Hardening advisory.

---

## 6. Resolution record

- **Resolved at:** 2026-11-11 (bootstrap).
- **Active rules:** 522 of 522 enabled _(vector `java-spring-boot`; TypeScript-vector rules not applicable; Milestone 4 disabled but owns no rule area; 0 overrides)_
- **Disabled (with reasons):** none
- **Registry snapshot / version:** `.pipeline/registry.json @ 2026-09-14`
