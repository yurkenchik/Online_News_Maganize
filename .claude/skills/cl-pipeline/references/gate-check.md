> **Status:** reference for the `cl-pipeline` skill — how to run a milestone gate check.
> **Last updated at:** 2026-09-08 · Read [`../SKILL.md`](../SKILL.md) first.

# Running a gate check

A gate check answers one question: **may the pipeline advance past this milestone?** It combines the deterministic (mechanical) verdict with the AI (judgment) verdict over the milestone's active rules.

## 1. The two verdicts

```
              MECHANICAL                         JUDGMENT
        ┌───────────────────────┐        ┌───────────────────────────┐
        │ enforcement layer runs │        │ you read the loaded rules  │
        │ validators / CI status │   +    │ against the actual diff    │
        │ (ARC-002, FMT-021, …)  │        │ (ARC-031 anemic? etc.)     │
        └───────────┬───────────┘        └─────────────┬─────────────┘
                    └──────────────┬──────────────────┘
                              GATE VERDICT
                   GREEN only if no Blocking finding
```

## 2. Mechanical half

- Run the [enforcement layer](../../../enforcement/README.md) for the touched vector (dependency-cruiser / eslint / ArchUnit / the traceability checker), **or** read the CI `pipeline-rules:` job status if it has already run. Do not manually eyeball a `mechanical` rule — that's the validator's job.
- Map each validator failure back to its rule ID (the enforcement `README.md` table gives the mapping).

## 3. Judgment half

For each `judgment` rule active in this milestone, inspect the diff and decide: satisfied / violated / not-applicable. Be concrete — a violation must name the file, the line, and the defect. Anchor examples per milestone:

| Milestone | High-value judgment checks |
|-----------|----------------------------|
| 1 · Requirements | `REQ-001` one classification · re-validation rounds done · outcome predicted · human can narrate scenarios |
| 3 · Architecture | `ARC-031` no anemic entity · `ARC-074` use-case holds no domain logic · `ARC-040` no persistence on entity · `ARC-016/017` port-in-domain/adapter-in-infra · `ARC-141` vendor name confined |
| 5 · Testing | `TST-001` wrapper-before-code · no tautological/implementation-coupled/horizontal-slice tests · seams pre-agreed |

## 4. Severity → gate effect

Apply the profile's §5 policy (defaults):

| Severity | Effect on the gate |
|----------|--------------------|
| Blocking | **RED** — must be fixed to advance. |
| Should-fix | Gate finding — fix, or record an explicit waiver, before advancing. |
| Hardening | Advisory — surfaced, never blocks. |

## 5. Report shape

```
GATE: Milestone 3 · Architecture — RED

Mismatches
| RULE-ID | severity   | file:line                       | fix                                   |
|---------|------------|---------------------------------|---------------------------------------|
| ARC-031 | Blocking   | domain/order/order.entity.ts:14 | move status logic onto the entity     |
| FMT-021 | Blocking   | application/place-order.ts:3    | replace ../../infra with @infra alias |
| ARC-074 | Should-fix | application/place-order.ts:40   | move the tax rule into a domain svc   |

Verdict: 2 Blocking → RED. Fix and re-run the gate.
```

A clean gate prints `GREEN — no active rule violated.` and the pipeline advances. **Clean is a valid verdict; never manufacture a finding to look thorough.**
