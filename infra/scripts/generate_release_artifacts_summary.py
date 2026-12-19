#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
from pathlib import Path
from typing import Any


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def render_summary(repo_root: Path) -> str:
    release_dir = repo_root / "artifacts" / "release"
    manifest = read_json(release_dir / "release-manifest.json")
    changeset = read_json(release_dir / "frontend-changeset-report.json")
    readiness = read_json(release_dir / "release-readiness.json")
    governance = read_json(release_dir / "governance-report.json")
    environment = read_json(release_dir / "env-baseline.json")
    publish_plan = read_json(release_dir / "release-publish-plan.json")
    pilot = read_json(release_dir / "pilot-adoption-evidence.json")
    migration_gaps = read_json(release_dir / "migration-gap-inventory.json")
    reduction_plan = read_json(release_dir / "migration-reduction-plan.json")
    blueprint = read_json(release_dir / "blueprint-completion-report.json")

    ready = readiness.get("ready")
    blockers = readiness.get("blockers", [])
    next_actions = readiness.get("nextActions", [])
    publish_actions = publish_plan.get("nextActions", {})
    touched_units = readiness.get("frontendChangesetSummary", {}).get("touchedReleaseUnits", [])
    touched_package_units = readiness.get("frontendChangesetSummary", {}).get("touchedPackageUnits", [])
    touched_template_units = readiness.get("frontendChangesetSummary", {}).get("touchedTemplateUnits", [])

    frontend_units = manifest.get("frontend", {}).get("releaseUnits", [])
    frontend_package_units = manifest.get("frontend", {}).get("packageUnits", [])
    frontend_template_units = manifest.get("frontend", {}).get("templateUnits", [])
    backend_units = manifest.get("backend", {}).get("releaseUnits", [])
    quality_gates = manifest.get("qualityGates", [])
    base_ref = changeset.get("repoContext", {}).get("baseRef")
    configured_base = changeset.get("repoContext", {}).get("configuredBaseBranch")
    governance_summary = governance.get("summary", {})
    governance_checks = governance.get("checks", [])
    governance_ready = governance_summary.get("ready")
    governance_failed = governance_summary.get("failedChecks")
    governance_total = governance_summary.get("totalChecks")
    environment_ready = environment.get("ready")
    environment_errors = environment.get("errors", [])
    publishable = publish_plan.get("publishable")
    publish_blockers = publish_plan.get("blockers", [])
    pilot_info = pilot.get("pilot", {})
    pilot_ready = pilot_info.get("ready")
    pilot_status = pilot_info.get("status")
    pilot_blockers = pilot_info.get("blockers", [])
    frontend_gap_summary = migration_gaps.get("frontendLegacyCompatibility", {}).get("summary", {})
    backend_gap_summary = migration_gaps.get("backendTransitionOverlap", {}).get("summary", {})
    frontend_reduction = reduction_plan.get("frontend", {})
    backend_reduction = reduction_plan.get("backend", {})
    blueprint_overall = blueprint.get("overall", {})
    blueprint_sections = blueprint.get("sections", [])
    blueprint_verified = sum(
        1
        for item in blueprint_sections
        if isinstance(item, dict) and item.get("status") == "verified"
    )
    blueprint_partial = sum(
        1
        for item in blueprint_sections
        if isinstance(item, dict) and item.get("status") == "partially-verified"
    )
    blueprint_blocked = sum(
        1
        for item in blueprint_sections
        if isinstance(item, dict)
        and item.get("status") in {
            "blocked-by-external-release-state",
            "verified-with-external-release-blockers",
        }
    )
    failing_checks = [
        check.get("id")
        for check in governance_checks
        if isinstance(check, dict) and check.get("passed") is False and check.get("id")
    ]

    lines: list[str] = []
    lines.append("# Release Artifacts Summary")
    lines.append("")
    lines.append(f"- Repository: `{repo_root}`")
    lines.append(f"- Ready: `{ready}`")
    lines.append(f"- Governance ready: `{governance_ready}`")
    lines.append(f"- Environment ready: `{environment_ready}`")
    lines.append(f"- Publishable: `{publishable}`")
    lines.append(f"- Pilot adoption ready: `{pilot_ready}`")
    lines.append(f"- Pilot adoption status: `{pilot_status}`")
    lines.append(f"- Blueprint overall status: `{blueprint_overall.get('status')}`")
    lines.append(f"- Blueprint fully proven: `{blueprint_overall.get('fullyProven')}`")
    lines.append(f"- Governance checks: `{governance_total}` total / `{governance_failed}` failed")
    lines.append(f"- Frontend release units: `{len(frontend_units)}`")
    lines.append(f"- Frontend package units: `{len(frontend_package_units)}`")
    lines.append(f"- Frontend template units: `{len(frontend_template_units)}`")
    lines.append(f"- Backend release units: `{len(backend_units)}`")
    lines.append(f"- Quality gates: `{len(quality_gates)}`")
    lines.append(f"- Changeset base ref: `{base_ref}`")
    lines.append(f"- Configured changeset base branch: `{configured_base}`")
    lines.append("")

    lines.append("## Blueprint Completion")
    lines.append(
        f"- Sections: `{len(blueprint_sections)}` total / `{blueprint_verified}` verified / `{blueprint_partial}` partially verified / `{blueprint_blocked}` carrying external release blockers"
    )
    lines.append(
        f"- Frontend compatibility imports remaining: `{frontend_gap_summary.get('deprecatedImportCount')}` across `{frontend_gap_summary.get('filesAffected')}` files"
    )
    lines.append(
        f"- Backend transition overlap: `{backend_gap_summary.get('transitionDependencyCount')}` yzkf-* dependency references across `{backend_gap_summary.get('areasAffected')}` areas"
    )
    lines.append(
        "- Next frontend reduction focus: `none (compatibility imports cleared)`"
        if frontend_gap_summary.get("deprecatedImportCount") == 0
        else f"- Next frontend reduction focus: `{frontend_reduction.get('highestPriorityArea')}`"
    )
    lines.append(
        "- Next backend reduction focus: `none (transition dependencies cleared)`"
        if backend_gap_summary.get("transitionDependencyCount") == 0
        else f"- Next backend reduction focus: `{backend_reduction.get('highestPriorityPattern')}`"
    )
    blueprint_external_blockers = blueprint.get("remainingExternalBlockers", [])
    blueprint_repo_gaps = blueprint.get("remainingInRepoGaps", [])
    if blueprint_external_blockers:
        for blocker in blueprint_external_blockers:
            lines.append(f"- External blocker: {blocker}")
    if blueprint_repo_gaps:
        for gap in blueprint_repo_gaps:
            lines.append(f"- Repo gap: {gap}")
    lines.append("")

    lines.append("## Governance Checks")
    if failing_checks:
        for check_id in failing_checks:
            lines.append(f"- Failing: `{check_id}`")
    else:
        lines.append("- All root governance checks passed")
    lines.append("")

    lines.append("## Quality Gates")
    if quality_gates:
        for gate in quality_gates:
            if not isinstance(gate, dict):
                continue
            lines.append(
                f"- `{gate.get('id')}` [{gate.get('scope')}/{gate.get('category')}]: `{gate.get('rootCommand')}`"
            )
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Environment Baseline")
    if environment_errors:
        for error in environment_errors:
            lines.append(f"- {error}")
    else:
        lines.append("- Local environment matches documented baseline")
    lines.append("")

    lines.append("## Current Blockers")
    if blockers:
        for blocker in blockers:
            lines.append(f"- {blocker}")
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Publish Rehearsal")
    if publish_blockers:
        for blocker in publish_blockers[:10]:
            lines.append(f"- {blocker}")
        if len(publish_blockers) > 10:
            lines.append(f"- ... and {len(publish_blockers) - 10} more publish blockers")
    else:
        lines.append("- Publish rehearsal has no extra blockers")
    lines.append("")

    lines.append("## Pilot Adoption Evidence")
    if pilot_blockers:
        for blocker in pilot_blockers:
            lines.append(f"- {blocker}")
    else:
        lines.append("- Internal pilot evidence has no blockers")
    lines.append("")

    lines.append("## Publish Next Actions")
    for section in ("frontend", "backend"):
        section_actions = publish_actions.get(section, [])
        if section_actions:
            for action in section_actions:
                lines.append(f"- `{section}` / `{action.get('id')}`: {action.get('summary')}")
                commands = action.get("commands", [])
                if commands:
                    lines.append(f"Commands for `{action.get('id')}`: {', '.join(f'`{command}`' for command in commands)}")
        else:
            lines.append(f"- `{section}`: None")
    lines.append("")

    lines.append("## Touched Frontend Release Units")
    if touched_units:
        for unit in touched_units:
            lines.append(f"- `{unit.get('name')}` ({unit.get('path')})")
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Touched Frontend Packages")
    if touched_package_units:
        for unit in touched_package_units:
            lines.append(f"- `{unit.get('name')}` ({unit.get('path')})")
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Touched Frontend Templates")
    if touched_template_units:
        for unit in touched_template_units:
            lines.append(f"- `{unit.get('name')}` ({unit.get('path')})")
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Next Actions")
    if next_actions:
        for action in next_actions:
            lines.append(f"- `{action.get('id')}`: {action.get('summary')}")
            commands = action.get("commands", [])
            if commands:
                lines.append(f"Commands for `{action.get('id')}`: {', '.join(f'`{command}`' for command in commands)}")
    else:
        lines.append("- None")
    lines.append("")

    lines.append("## Artifact Files")
    lines.append(f"- `artifacts/release/release-manifest.json`")
    lines.append(f"- `artifacts/release/frontend-changeset-report.json`")
    lines.append(f"- `artifacts/release/release-readiness.json`")
    lines.append(f"- `artifacts/release/governance-report.json`")
    lines.append(f"- `artifacts/release/env-baseline.json`")
    lines.append(f"- `artifacts/release/release-publish-plan.json`")
    lines.append(f"- `artifacts/release/pilot-adoption-evidence.json`")
    lines.append(f"- `artifacts/release/migration-gap-inventory.json`")
    lines.append(f"- `artifacts/release/migration-reduction-plan.json`")
    lines.append(f"- `artifacts/release/blueprint-completion-report.json`")
    lines.append(f"- `artifacts/release/frontend-release-notes.md`")
    lines.append(f"- `artifacts/release/backend-release-notes.md`")
    lines.append(f"- `artifacts/release/worktree-staging-plan.md`")
    lines.append(f"- `artifacts/release/release-artifacts-index.json`")
    lines.append(f"- `artifacts/release/release-artifacts-summary.md`")
    lines.append("")

    return "\n".join(lines) + "\n"


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate a human-readable summary for Soar release governance artifacts."
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Write the release artifacts summary markdown to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    content = render_summary(repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(content, encoding="utf-8")
    print(f"Release artifacts summary written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
