#!/usr/bin/env python3

from __future__ import annotations

import json
import sys
from pathlib import Path


ALLOWED_STATUSES = {
    "verified",
    "partially-verified",
    "blocked-by-external-release-state",
    "verified-with-external-release-blockers",
    "verified-complete",
}

REQUIRED_SECTION_IDS = {
    "framework-definition",
    "phase-1-stabilization",
    "repository-shape",
    "frontend-architecture",
    "backend-architecture",
    "unified-constraints",
    "quality-gates",
    "version-and-release-strategy",
    "documentation-system",
    "migration-roadmap-and-pilot",
    "collaboration-process",
}


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    path = repo_root / "artifacts" / "release" / "blueprint-completion-report.json"
    if not path.exists():
        print("Blueprint completion report check failed: blueprint-completion-report.json is missing", file=sys.stderr)
        return 1

    report = json.loads(path.read_text(encoding="utf-8"))
    errors: list[str] = []

    if report.get("repositoryRoot") != str(repo_root):
        errors.append("repositoryRoot does not match current workspace")
    if report.get("blueprintPath") != "FRAMEWORK_BLUEPRINT.md":
        errors.append("blueprintPath should be 'FRAMEWORK_BLUEPRINT.md'")

    overall = report.get("overall")
    if not isinstance(overall, dict):
        errors.append("overall should be an object")
    else:
        if overall.get("status") not in ALLOWED_STATUSES:
            errors.append("overall.status should be one of the allowed statuses")
        if not isinstance(overall.get("fullyProven"), bool):
            errors.append("overall.fullyProven should be boolean")
        if not isinstance(overall.get("readyForFormalRelease"), bool):
            errors.append("overall.readyForFormalRelease should be boolean")
        if not overall.get("summary"):
            errors.append("overall.summary is missing")

    current_state = report.get("currentState")
    if not isinstance(current_state, dict):
        errors.append("currentState should be an object")
    else:
        release_readiness = current_state.get("releaseReadiness")
        if not isinstance(release_readiness, dict):
            errors.append("currentState.releaseReadiness is missing")
        else:
            if not isinstance(release_readiness.get("ready"), bool):
                errors.append("currentState.releaseReadiness.ready should be boolean")
            if not isinstance(release_readiness.get("blockers"), list):
                errors.append("currentState.releaseReadiness.blockers should be a list")
        publish_plan = current_state.get("publishPlan")
        if not isinstance(publish_plan, dict):
            errors.append("currentState.publishPlan is missing")
        else:
            if not isinstance(publish_plan.get("publishable"), bool):
                errors.append("currentState.publishPlan.publishable should be boolean")
            if not isinstance(publish_plan.get("blockers"), list):
                errors.append("currentState.publishPlan.blockers should be a list")
        governance = current_state.get("governance")
        if not isinstance(governance, dict):
            errors.append("currentState.governance is missing")
        else:
            if governance.get("failedChecks") != 0:
                errors.append("currentState.governance.failedChecks should be 0 in the current blueprint report")
        environment = current_state.get("environment")
        if not isinstance(environment, dict):
            errors.append("currentState.environment is missing")
        else:
            if environment.get("ready") is not True:
                errors.append("currentState.environment.ready should be true in the current blueprint report")
            if not isinstance(environment.get("errors"), list):
                errors.append("currentState.environment.errors should be a list")
        pilot = current_state.get("pilot")
        if not isinstance(pilot, dict):
            errors.append("currentState.pilot is missing")
        else:
            if pilot.get("id") != "crm-sales-internal-pilot":
                errors.append("currentState.pilot.id should be 'crm-sales-internal-pilot'")

    sections = report.get("sections")
    if not isinstance(sections, list) or not sections:
        errors.append("sections should be a non-empty list")
    else:
        section_ids = {item.get("id") for item in sections if isinstance(item, dict)}
        missing = REQUIRED_SECTION_IDS - section_ids
        if missing:
            errors.append(f"sections are missing required ids: {', '.join(sorted(missing))}")
        for item in sections:
            if not isinstance(item, dict):
                errors.append("section entries should be objects")
                continue
            if item.get("status") not in ALLOWED_STATUSES:
                errors.append(f"section '{item.get('id')}' has invalid status")
            if not isinstance(item.get("blueprintSections"), list) or not item.get("blueprintSections"):
                errors.append(f"section '{item.get('id')}' should include blueprintSections")
            if not item.get("summary"):
                errors.append(f"section '{item.get('id')}' summary is missing")
            if not isinstance(item.get("evidence"), list) or not item.get("evidence"):
                errors.append(f"section '{item.get('id')}' evidence should be a non-empty list")
            if not isinstance(item.get("openItems"), list):
                errors.append(f"section '{item.get('id')}' openItems should be a list")

    if not isinstance(report.get("remainingExternalBlockers"), list):
        errors.append("remainingExternalBlockers should be a list")
    if not isinstance(report.get("remainingInRepoGaps"), list):
        errors.append("remainingInRepoGaps should be a list")

    if errors:
        for error in errors:
            print(f"Blueprint completion report check failed: {error}", file=sys.stderr)
        return 1

    print("Blueprint completion report check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
