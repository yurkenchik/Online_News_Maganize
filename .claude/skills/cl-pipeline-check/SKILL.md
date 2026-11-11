---
name: cl-pipeline-check
disable-model-invocation: true
description: Manual, on-demand full-catalogue validation of a repo against the development-pipeline-framework rules. Use when the user says "pipeline check", "validate against the pipeline rules", "check rule compatibility", "audit this repo", "/cl-pipeline-check", "run pipeline validation", or "is this compliant". Unlike the continuous `cl-pipeline` driver (which walks the gated milestones during a task), this is a one-shot audit: it detects the language vector (TypeScript vs Java/Spring), resolves the full active rule-set, runs every mechanical validator, self-reviews every judgment rule, applies the vector- and framework-specific rules for what it detected, and prints one compliance report. Read-only — it reports mismatches, it does not fix them.
---

# cl-pipeline-check — manual full-catalogue validation

A **deliberate, explicit** compliance run. Where `cl-pipeline` is the driver that keeps a single task in compliance milestone-by-milestone, this skill answers a different question, on demand: **"Given everything in this repo right now, which pipeline rules does it satisfy and which does it violate?"** It is the audit you run before a release, after adopting the framework, or when someone asks "is this compliant?".

> **Iron Law**
> ```
> DETECT THE VECTOR FIRST. A CHECK THAT GUESSED THE LANGUAGE CHECKED THE WRONG RULES.
> ```

## 0. When this runs

Only on an explicit request — it is **manual**, never automatic (that is `cl-pipeline`'s job). Triggers: "pipeline check", "validate the pipeline rules", "audit compliance", "/cl-pipeline-check". It reads the whole repo; it changes nothing.

## 1. Detect the vector and framework

The active rule-set depends on the language. Detect it from the repo, do not assume:

| Signal (in repo root / manifests) | Vector | Framework | Adds these framework-specific rules |
|-----------------------------------|--------|-----------|-------------------------------------|
| `tsconfig.json` + `package.json` | **TypeScript** | — | `ARC-157` (alias-addressed layers), `ARC-158` (no `any` across a port), `ARC-159` (curated published index), `ARC-164` |
| deps include `@nestjs/core` | TypeScript | **NestJS** | + module-boundary / DI-token checks (`ARC-161`-analogue: framework decorators out of domain) |
| deps include `express` (no Nest) | TypeScript | **Express** | + middleware-at-edge only (no domain logic in handlers) |
| deps include `aws-lambda` / `serverless` | TypeScript | **AWS Lambda** | + handler is presentation-thin; composition at the adapter edge |
| `pom.xml` / `build.gradle` with `org.springframework.boot` | **Java** | **Spring Boot** | `ARC-160` (package-by-layer-within-context), `ARC-161` (annotations out of domain), `ARC-162` (constructor injection only), `ARC-163` (separate JPA entity), `ARC-164` |

Rules:
- **Both detected** (a polyglot repo) — run each vector's check over its own subtree; report per vector.
- **Neither detected** — stop and report: "no supported vector found; this framework validates TypeScript and Java/Spring." Do not fabricate findings against an unknown language.
- Framework-specific rule **packs** live at `milestones/06-pipeline-rules/rules/frameworks/<framework>.md` when present. Apply the pack for the detected framework; if the pack is absent, apply the base vector rules and note "no `<framework>` pack — base vector rules only."

Record what you detected (vector, framework, evidence file) at the top of the report — a reader must be able to see *why* these rules were chosen.

## 2. Resolve the full active rule-set

This is a **full-catalogue** check, so the default scope is **every `enabled` rule** in `registry.json`, not a milestone slice.

1. Read `milestones/06-pipeline-rules/registry.json`.
2. If the repo has a `pipeline.profile`, apply it (§2 milestones, §3 rule-sets, §4 per-rule overrides, §5 severity policy) — the same resolution as [`../cl-pipeline/references/resolve-active-rules.md`](../cl-pipeline/references/resolve-active-rules.md). A profiled repo is judged against its profile; report which rules the profile switched off (with their reasons) so "not checked" is never silent.
3. If there is **no** profile, judge against the full enabled catalogue and say so — an unprofiled repo is held to everything.
4. Add the vector/framework-specific rules from §1 to the active set.
5. Split by `check`: `mechanical` → validators; `judgment` → self-review.

## 3. Run the mechanical half

For the detected vector, run the [enforcement layer](../../enforcement/README.md) — or read the CI `pipeline-rules:` job status if it is authoritative and current:

- **TypeScript:** `dependency-cruiser` (layer/import rules), ESLint (`.eslintrc.cjs`), `tsconfig.strict.json` compile, the `checkers/*.mjs` (traceability, secret tripwire).
- **Java/Spring:** the ArchUnit `ArchitectureRulesTest`, the `checkers/*.mjs`.

Map every validator failure back to its rule ID via the enforcement `README.md` table. Do not eyeball a `mechanical` rule — that is the validator's verdict, not yours.

## 4. Run the judgment half

For each `judgment` rule in the active set, inspect the repo and decide **satisfied / violated / not-applicable**. Group the walk by area so it is legible and complete:

- `REQ-` — requirements traced, classified, ID-tagged, re-validated.
- `ARC-` — layering, rich model (`ARC-031`), ports-in-domain / adapters-in-infra (`ARC-016/017`), no persistence on entities (`ARC-040`), vendor names confined (`ARC-141`), **plus the vector/framework rules from §1**.
- `TST-` — wrapper-before-code, no tautological / implementation-coupled / horizontal-slice tests, traceability IDs on tests.
- `FMT-` — formatting/import/secret rules not already covered mechanically.
- `ISO-` — feature-isolation invariants (a disabled rule is reasoned & isolatable).

Every violation must name the **file, line, and the defect the rule prevents** — a finding without a concrete anchor is not a finding.

## 5. Report — the compliance matrix

One report. It must make the scope explicit so the reader trusts the coverage:

```
PIPELINE CHECK — <repo> — 2026-09-08

Detected: TypeScript · NestJS  (evidence: package.json @nestjs/core, tsconfig.json)
Scope:    full catalogue (no pipeline.profile) · 517 active of 513+pack
          mechanical 95 / judgment 422

Compliance by area
| Area | Active | Pass | Violations | Blocking |
|------|--------|------|------------|----------|
| REQ  |   94   |  90  |     4      |    1     |
| ARC  |  168   | 160  |     8      |    3     |
| TST  |   93   |  93  |     0      |    0     |
| FMT  |   90   |  88  |     2      |    0     |
| ISO  |   72   |  72  |     0      |    0     |

Violations (Blocking first)
| RULE-ID | severity | file:line                        | defect / fix                          |
|---------|----------|----------------------------------|---------------------------------------|
| ARC-163 | Blocking | domain/order/order.entity.ts:1   | @Entity on domain type — split JPA entity |
| ARC-031 | Blocking | domain/order/order.entity.ts:14  | anemic entity — move status logic on    |
| ...     | ...      | ...                              | ...                                   |

Not checked (profile-disabled): none
Verdict: NOT COMPLIANT — 4 Blocking. Production-ready gate fails (<95% traceable coverage).
```

- A clean repo prints `COMPLIANT — no active rule violated`. **Clean is a valid verdict; never manufacture a finding to look thorough.**
- Tie the verdict back to the prime directive: any Blocking finding or untraced requirement means **not production-ready** (the 95% bar).
- This skill **reports**; it does not edit. If the user then asks to fix, hand off to `cl-pipeline` to remediate under the gates.

---

> **Install:** copy `skills/cl-pipeline-check/` into the host repo's `.claude/skills/` alongside `cl-pipeline`. It reads the framework's `registry.json` + `enforcement/` and the host's `pipeline.profile` at runtime. `cl-pipeline-init` installs it for you.
