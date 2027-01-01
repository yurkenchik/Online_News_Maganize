> **Status:** live profile for `online-news-magazine`.
> **Last updated at:** 2026-12-27 · Template: framework `milestones/06-pipeline-rules/profiles/pipeline.profile.template.md` @ v0.1.0.

# Pipeline Profile — `online-news-magazine`

Online news magazine. A Java / Spring Boot service (Gradle). Product scope and bounded contexts are not defined yet — they come out of Milestone 1 (Requirements) and Milestone 2 (System Design).

> **Iron Law**
> ```
> A DISABLED RULE IS AN EXPLICIT, RECORDED DECISION — NEVER A SILENT OMISSION.
> ```
> Every `off` below must carry a `reason`. A rule with `isolatable: false` in the registry **cannot** be turned off here; disabling its whole area is the only lever.

---

## 1. Host inputs (consumed by the Orchestrator for placement only)

| Input | Value |
|-------|-------|
| Framework ref | `https://github.com/yurkenchik/development-pipeline-framework` @ `v0.3.1` — what CI fetches; written by pipeline setup / upgrade |
| Repository / root | `https://github.com/yurkenchik/Online_News_Maganize` |
| Architecture vector | `java-spring-boot` |
| Documentation home | `docs/` — one workspace per capability under it (DOC-001, DOC-036) |
| Documentation routing map | framework default |
| Documentation style | framework fragment format (README-mandatory, kebab fragments, provenance marks, `## Files` table) |
| Base package / import alias root | `com.onlinenewsmagazine.<context>` — package-by-layer-within-context (`domain / application / infrastructure / presentation`); `shared` + the Spring Boot entrypoint (root package) carved out of the placement rule |
| Test paths (globs) | `src/test/**` — writable in Blue / Red (Milestone 5, Layer 1) |
| Production paths (globs) | `src/main/**` — writable in Green only |
| Slice test command | `IFS=-; set -- $(echo {slice}); ./gradlew test --tests "*$1$2$3*"` — run by `pipeline test` for the open slice; `{slice}` is replaced by the requirement ID (ENG-FR-16). Java names can't hold hyphens, so the test class of `ACC-BR-01` starts with `ACCBR01` |
| Full-suite command | `./gradlew test` — must pass for a slice to leave Green (ENG-FR-16) |
| Base branch | `main` — what the history checks diff against (G6, OP-V4) |

These affect **where and how** output is placed — never **what** a milestone concludes.

---

## 2. Active milestones

| Milestone | Active | Reason if `off` |
|-----------|:------:|-----------------|
| 1 · Requirements Compliance | on | |
| 2 · System Design | on | |
| 3 · Architecture | on | |
| 4 · Documentation Maintenance | on | |
| 5 · Testing | on | |
| 6 · Pipeline Rules | on | (never off — this is the gate) |

---

## 3. Active rule-sets

Vector `java-spring-boot`: the Java/Spring rules (`ARC-160/161/162/163`, `ARC-164`) apply and are enforced mechanically by ArchUnit (`ArchitectureRulesTest`); the TypeScript-vector rules do not apply.

| Rule-set | Prefix | Active | Reason if `off` |
|----------|--------|:------:|-----------------|
| Requirements | `REQ-` | on | |
| Architecture | `ARC-` | on | |
| Testing | `TST-` | on | |
| Project Formatting | `FMT-` | on | |
| Feature Isolation | `ISO-` | on | |
| System Design | `DSN-` | on | |
| Documentation | `DOC-` | on | |

---

## 4. Per-rule overrides

None. Only rules with `isolatable: true` in the registry may be added here, each with a reason; switching off a Blocking rule also needs the owner's sign-off file in `.pipeline/attestations/`.

---

## 5. Severity gate policy

| Severity | Gate effect |
|----------|-------------|
| Blocking | Fails the gate; must be fixed to advance. |
| Should-fix | Gate finding; fix or explicitly waive (record the waiver). |
| Hardening | Advisory; surfaced, never blocks. |

---

## 6. Resolution record

Filled by the Orchestrator at run start — the frozen set of rules a run is judged against. No run yet.

---

## 7. Check commands

Run in the repo root (exit 0 = passed). Gradle 8.10 needs a JDK 21–23 as `JAVA_HOME`. The `JAVA_TOOL_OPTIONS` settings reach the forked test JVM without a build change: JUnit reads them as configuration parameters (random order), and an unreachable SOCKS proxy blocks outbound sockets (localhost stays direct).

| Constraint(s) | Command |
|---------------|---------|
| `AR-01` · `AR-03` · `AR-05` | `./gradlew test --tests "*ArchitectureRulesTest*"` — layers present, ports in domain / adapters in infrastructure, framework-free domain |
| `TS-06` | `JAVA_TOOL_OPTIONS='-Djunit.jupiter.testmethod.order.default=org.junit.jupiter.api.MethodOrderer$Random -Djunit.jupiter.testclass.order.default=org.junit.jupiter.api.ClassOrderer$Random' ./gradlew test --rerun-tasks && ./gradlew test --rerun-tasks` — random order, then again |
| `TS-12` | `./gradlew testClasses && JAVA_TOOL_OPTIONS='-DsocksProxyHost=203.0.113.1 -DsocksProxyPort=9' ./gradlew test --offline --rerun-tasks` — the whole suite with outbound network blocked |
| `TS-13` | `bad=$(grep -L -F -e assert -e 'verify(' -e '.check(' -e expect -e 'then(' $(grep -rl '@Test' src/test/java)); if [ -n "$bad" ]; then echo "assertion-free test files: $bad"; exit 1; fi` — no assertion-free tests (a file with `@Test` and no assertion fails) |
| `TS-14` · `TS-27` | `./gradlew test --tests "*ArchitectureRulesTest*"` — the dependency rule, mechanical architecture conventions (ArchUnit) |
| `TS-15` | `node enforcement/checkers/check-secrets.mjs` — safety-critical rules (secrets) |
| `TS-18` · `TS-31` | `if grep -rqE "FEATURE_[A-Z]" src/main; then ./gradlew test --tests "*FeatureRemovalTest*"; else echo "no switchable feature yet"; fi` — the feature removal test (feature off → prior behaviour); each feature ships one. Skipped while no `FEATURE_…` flag exists: Accounts has none, it can't be switched off (`system-design.md` §2) |
| `TS-26` | `perl -e 'alarm shift; exec @ARGV' 300 ./gradlew test` — the suite under a 5-minute budget |
| `TS-29` | `./gradlew spotlessCheck` — mechanical formatting and hygiene |
