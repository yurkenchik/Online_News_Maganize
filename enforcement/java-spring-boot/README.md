> **Status:** Java/Spring vector — ArchUnit adoption guide (adopted into this repo).
> **Last updated at:** 2026-11-11 · Rules enforced: ARC-002/003/004/005/010/160/161/162/163.

# Java / Spring Boot enforcement

The mechanical DDD-layering rules are encoded as an [ArchUnit](https://www.archunit.org/) JUnit 5
test. It runs in the normal test phase, so a layering violation **fails the build** — CI is the
authority.

## Where it lives

Adopted (not a template here) — the live test is at:

```
src/test/java/com/onlinenewsmagazine/architecture/ArchitectureRulesTest.java
```

`BASE_PACKAGE` is set to `com.onlinenewsmagazine`. The dependency is declared in `build.gradle`:

```groovy
testImplementation 'com.tngtech.archunit:archunit-junit5:1.3.0'
```

Run it: `gradle test` (or `./gradlew test` once the wrapper is generated) — the CI
`pipeline-rules:java-arch` job runs the same.

## Canonical tree

Package-by-layer-within-context, one package per bounded context:

```
com.onlinenewsmagazine.<context>.domain
com.onlinenewsmagazine.<context>.application
com.onlinenewsmagazine.<context>.infrastructure
com.onlinenewsmagazine.<context>.presentation
```

The `@SpringBootApplication` entrypoint sits in the base package root; `shared` and `architecture`
are carved out of the package-placement rule.

**Bootstrap note:** while the layer packages are still empty, `src/test/resources/archunit.properties`
sets `archRule.failOnEmptyShould=false` so a layer-scoped rule that currently matches zero classes
doesn't fail the build. Remove that line once the first bounded context is populated to get the
stricter "a rule must check something" guarantee back. The layer rule needs the same treatment separately: `layers_only_depend_inward` uses
`.withOptionalLayers(true)` for the same bootstrap reason — drop it at the same time.

## What each test maps to

| Test method | Rule IDs |
|-------------|----------|
| `layers_only_depend_inward` | ARC-002/003/004/005 |
| `domain_imports_nothing_outward` | ARC-003 |
| `domain_is_free_of_framework_types` | ARC-010, ARC-161, ARC-163 |
| `domain_classes_carry_no_spring_stereotypes` | ARC-161 |
| `no_field_injection` | ARC-162 |
| `every_class_lives_in_a_known_layer` | ARC-160 |

## Honest limits

- ArchUnit reasons over **compiled bytecode** — it sees dependencies and annotations, not statement
  bodies. It cannot prove ARC-011 (config injected) or FMT-043 (magic numbers). Those stay in the
  judgment set / a static-analysis tool (Checkstyle/PMD/Sonar) if added later.
- `every_class_lives_in_a_known_layer` assumes package-by-layer-within-context; if you move to
  package-by-feature with layer leaves, adjust the package matchers.
- Formatting (FMT-001/002/065/066/069/070) is enforced separately by **Spotless** (`gradle
  spotlessCheck` / `spotlessApply`), configured in `build.gradle`.
