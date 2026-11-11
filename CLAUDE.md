# online-news-magazine

Online news magazine. This repo is **governed by the development pipeline framework**.

## Pipeline governance

- **Framework:** `../development-pipeline-framework` (read its `README.md` + `MILESTONES.md` first).
- **Profile:** `./pipeline.profile` — the active milestones, rule-sets, and overrides for this repo.
- **Rule index:** the framework's `milestones/06-pipeline-rules/registry.json` (a `2026-09-14` snapshot is vendored at `./.pipeline/registry.json` so CI is self-contained — refresh it when the framework registry changes).

**How to work here:**
- Use **`cl-pipeline`** for every feature / fix / improvement — it resolves the active rules from `registry.json` + `pipeline.profile`, walks the gated milestones one at a time, and refuses a red gate. **Do not advance past a red gate.**
- Use **`cl-pipeline-check`** to audit the whole repo on demand (before a release, or "is this compliant?").
- Both skills are installed under `.claude/skills/`. **Do not re-run `cl-pipeline-init`** — the repo is wired (`.pipeline/wired.json`).

**Enforcement (mechanical rules):** `./enforcement/` — **ArchUnit** (`src/test/java/com/onlinenewsmagazine/architecture/ArchitectureRulesTest.java`, the DDD-layering gate), **Spotless** (`build.gradle`), and the traceability + secret checkers. Wired via `.pre-commit-config.yaml` (feedback) and `.gitlab-ci.yml` → `pipeline-rules:` (authority — ArchUnit + Spotless run in the Gradle test phase). *Hooks are feedback; CI is the authority.*

**Build / test:** `./gradlew test` (runs ArchUnit + unit tests) and `./gradlew spotlessApply` to format. Gradle 8.10 does not run on JDK 25 — point `JAVA_HOME` at a JDK 21–23 (the Java 21 toolchain is auto-provisioned).

**Commit discipline:** implement → pause for owner sign-off → then commit. Nothing is committed yet.

## Layout

- `src/main/java/com/onlinenewsmagazine/` — application source. One bounded context per package, each package-by-layer-within-context: `domain / application / infrastructure / presentation`. The `@SpringBootApplication` entrypoint sits in the base package root.
- `src/test/java/` — tests, including the ArchUnit `architecture/ArchitectureRulesTest`.
- `build.gradle` / `settings.gradle` / `gradle/` — Gradle build + wrapper.
- `enforcement/` — adopted mechanical validators (`java-spring-boot/` guide + language-agnostic `checkers/` + `ci/`).
- `.pipeline/` — wiring marker + registry snapshot.
