# online-news-magazine

Online news magazine. This repo is **governed by the development pipeline framework**.

## Pipeline governance

This repo is governed by the development pipeline. Use `cl-pipeline` for all feature / fix work and `cl-pipeline-check` to audit. Never write under `.pipeline/attestations/`. Engine: `.pipeline/bin/pipeline`.

- **Framework:** pinned by `.pipeline/framework.lock` (fetched through the shim `.pipeline/bin/pipeline`; `.pipeline/bin/pipeline --framework-root` prints its folder). Upgrade with `.pipeline/bin/pipeline upgrade <version|latest>` on its own `infra/` branch.
- **Profile:** `./pipeline.profile` — the active milestones, rule-sets, overrides and check commands for this repo.
- **Do not advance past a red gate.** The repo is set up; `cl-pipeline-init` is only needed to finish a half-done wiring.

**Enforcement (mechanical rules):** `./enforcement/` — **ArchUnit** (`src/test/java/com/onlinenewsmagazine/architecture/ArchitectureRulesTest.java`, the DDD-layering gate), **Spotless** (`build.gradle`), and the traceability + secret checkers. Run as the profile's §7 check commands. CI (`.github/workflows/pipeline.yml`, check `pipeline`) is the authority; git hooks (`.pipeline/bin/pipeline githooks install`) are feedback.

**Build / test:** `./gradlew test` (runs ArchUnit + unit tests) and `./gradlew spotlessApply` to format. Gradle 8.10 does not run on JDK 25 — point `JAVA_HOME` at a JDK 21–23 (the Java 21 toolchain is auto-provisioned).

**Commit discipline:** implement → pause for owner sign-off → then commit. Nothing is committed yet.

## Layout

- `src/main/java/com/onlinenewsmagazine/` — application source. One bounded context per package, each package-by-layer-within-context: `domain / application / infrastructure / presentation`. The `@SpringBootApplication` entrypoint sits in the base package root.
- `src/test/java/` — tests, including the ArchUnit `architecture/ArchitectureRulesTest`.
- `build.gradle` / `settings.gradle` / `gradle/` — Gradle build + wrapper.
- `enforcement/` — adopted mechanical validators (`java-spring-boot/` guide + language-agnostic `checkers/` + `ci/`).
- `.pipeline/` — wiring marker + registry snapshot.
