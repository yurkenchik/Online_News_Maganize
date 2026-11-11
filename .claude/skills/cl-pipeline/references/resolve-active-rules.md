> **Status:** reference for the `cl-pipeline` skill — the exact rule-resolution algorithm.
> **Last updated at:** 2026-09-08 · Read [`../SKILL.md`](../SKILL.md) first.

# Resolving the active rule-set

The active set is the frozen list of rules a given piece of work is judged against. It is a pure function of two inputs — `registry.json` (the menu) and the project's `pipeline.profile` (the order). Resolve it **once** at run start; record it; do not re-derive it mid-run.

## 1. Inputs

| Input | Where | Role |
|-------|-------|------|
| `registry.json` | `milestones/06-pipeline-rules/registry.json` | Every rule + its `enabled` / `isolatable` / `severity` / `check` / `area` / `enforced_at`. |
| `pipeline.profile` | host repo (from the profile template) | §2 active milestones · §3 active rule-sets · §4 per-rule overrides · §5 severity gate policy. |

## 2. Algorithm

```
active = []
for rule in registry.rules:
    if not rule.enabled:                      continue   # globally retired
    if profile.milestone_for(rule.area) == off: continue # feature isolation §2
    if profile.ruleset(rule.prefix) == off:   continue   # area disabled §3
    override = profile.override(rule.id)                 # §4
    if override == "off":
        assert rule.isolatable, "cannot disable a non-isolatable rule"
        assert override.reason,  "every off needs a reason"
        continue
    if override startswith "severity ->":
        rule.severity = override.new_severity                # demote/promote
    active.append(rule)

mechanical = [r for r in active if r.check == "mechanical"]  # -> enforcement layer
judgment   = [r for r in active if r.check == "judgment"]    # -> AI self-review
```

## 3. Guards (fail loud on these)

- **Non-isolatable disable** — a profile that tries to turn off a rule with `isolatable: false` is invalid. Stop and surface it; the only lever for a core rule is disabling its whole area.
- **Unreasoned disable** — any `off` without a `reason` is invalid.
- **Unknown rule ID** — an override targeting an ID not in `registry.json` is a stale profile; surface it.
- **Milestone 6 off** — the profile may never disable the Pipeline Rules milestone; it is the gate.

## 4. Output — the resolution record

Write into the run's `_milestone-state.md` §6:

| Field | Value |
|-------|-------|
| Resolved at | timestamp |
| Active rules | `N of 513` |
| Mechanical / Judgment | `M / J` |
| Disabled (with reasons) | list of `RULE-ID — reason` |
| Registry version | `registry.json` version stamp |

This record is the contract: findings may only cite rules in the active set, and any later "why wasn't this caught?" is answered by this list.
