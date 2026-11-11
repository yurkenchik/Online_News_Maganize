---
name: cl-pipeline
description: The development-pipeline-framework driver. Use whenever implementing a feature, fix, or improvement in a repo governed by this framework — or when the user says "follow the pipeline", "check against the rules", "run the pipeline", "does this violate the rules", "pipeline-check", or references a pipeline.profile. Loads the active rule-set from registry.json + the project's pipeline.profile, walks the gated milestones one at a time, self-checks the work against the judgment rules, runs (or defers to CI for) the mechanical validators, and reports every mismatch by rule ID. This is how the AI dynamically consults the pipeline so nothing is built out of compliance.
---

# cl-pipeline — the pipeline driver skill

This skill makes the framework **active** instead of passive. Without it, the 513 rules are prose an agent may ignore. With it, an agent **resolves the active rules for this project, checks the work against them continuously, and refuses to advance a red gate.**

> **Iron Law**
> ```
> NEVER IMPLEMENT AGAINST A RULE YOU HAVE NOT LOADED. RESOLVE THE ACTIVE SET FIRST — THEN WORK.
> ```

## 0. When this runs

Any implementation work inside a framework-governed repo. The trigger is: *about to design, write, test, or review code that the pipeline governs.* If there is a `pipeline.profile` file (or the framework is referenced in the host's `CLAUDE.md`), this skill owns the loop.

## 1. Locate the framework and resolve the active rule-set

Do this **before touching code** — it is the fixed point the whole session hangs on.

1. Find the framework root (this repo, or the path the host `CLAUDE.md` points at) and read:
   - `milestones/06-pipeline-rules/registry.json` — the flat, machine-readable rule index (every rule's `id`, `area`, `severity`, `enabled`, `isolatable`, `check`, `enforced_at`).
   - the project's `pipeline.profile` (from `milestones/06-pipeline-rules/profiles/` template, filled in the host repo).
2. **Resolve the active set** — the exact rules this work is judged against:
   - Start from every rule with `enabled: true`.
   - Drop rules whose **area** is `off` in the profile's §3, and rules whose **milestone** is `off` in §2.
   - Apply §4 per-rule overrides (only `isolatable: true` rules may be disabled/demoted; each needs a recorded reason).
   - Record the resolution (count, disabled-with-reasons) into the run's `_milestone-state.md` §6.
3. **Split the active set by `check`:**
   - `mechanical` → the [enforcement layer](../../enforcement/README.md) (validators/CI) owns these. You run them or trust CI; you do not eyeball them.
   - `judgment` → **you** own these. Load the relevant area files (`rules/architecture.md`, etc.) for the milestone you are in and hold them in working memory.

See [`references/resolve-active-rules.md`](./references/resolve-active-rules.md) for the exact resolution algorithm and edge cases.

## 2. Walk the milestones one at a time

Follow [`MILESTONES.md`](../../MILESTONES.md). The pipeline is **gated**: do not open milestone N+1 until N's gate is green. For each milestone, load its judgment rules and its gate:

| Milestone | Load these rules | Gate |
|-----------|------------------|------|
| 1 · Requirements | `REQ-` (+ its guides) | Every requirement classified, ID'd, re-validated, traced; human narrates scenarios |
| 2 · System Design | design guides | Design validated against project patterns/components |
| 3 · Architecture | `ARC-` | Work fits the chosen vector's layering, rich-model, ports-in-domain |
| 5 · Testing | `TST-` | Failing wrappers exist for every requirement **before** implementation; each test carries its ID |
| 6 · Pipeline Rules | full active set | No enabled rule violated |

At every gate, run the **gate check** in [`references/gate-check.md`](./references/gate-check.md): mechanical validators (or CI status) + a judgment self-review against the loaded rules. Emit findings as `RULE-ID — file:line — what's wrong — how to fix`.

## 3. Prevent mismatches continuously (not just at the gate)

This is the point of the skill — catch drift **as you write**, not after:

- **Before writing a file**, name the layer it belongs to and the rules that govern it (e.g. a new entity → `ARC-031` rich model, `ARC-040` no persistence method, `ARC-037` construct-valid-or-fail).
- **Before adding an import**, check it against the import matrix (`ARC-002/003/004/005`, `FMT-021`). A domain file importing infrastructure is a hard stop.
- **Before implementation**, confirm the failing test wrapper exists (`TST-001`). No wrapper → do not write the code.
- **After a slice**, run the mechanical validators for the touched vector; fix Blocking findings before the next slice.

## 4. Report

End every pipeline run (or gate) with:
- **Gate verdict** per milestone: GREEN / RED, with the blocking rule IDs.
- **Mismatches**: table of `RULE-ID | severity | file:line | fix`.
- **Resolution record**: active-rule count and any disabled rules (with reasons).
- **A clean verdict is valid** — "no active rule violated" is a real, common result. Do not invent findings.

## 5. What this skill will NOT do

- It will not change a rule's outcome to fit the code — the rule is the authority; the code conforms or the gate stays red.
- It will not enforce a rule that is `off` in the profile, nor block on `Hardening` severity (advisory only).
- It will not silently disable a rule — every `off` is an explicit, recorded profile decision (`ISO` rules).

---

> **Install:** copy `skills/cl-pipeline/` into the host repo's `.claude/skills/` (or your global `~/.claude/skills/`) so the harness auto-surfaces it, and reference the framework path in the host `CLAUDE.md`. The skill is self-sufficient — it reads the framework's `registry.json` and the host's `pipeline.profile` at runtime.
