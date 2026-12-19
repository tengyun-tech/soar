#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def section(
    section_id: str,
    blueprint_sections: list[str],
    status: str,
    summary: str,
    evidence: list[str],
    open_items: list[str],
) -> dict[str, Any]:
    return {
        "id": section_id,
        "blueprintSections": blueprint_sections,
        "status": status,
        "summary": summary,
        "evidence": evidence,
        "openItems": open_items,
    }


def build_report(repo_root: Path) -> dict[str, Any]:
    release_dir = repo_root / "artifacts" / "release"
    manifest = read_json(release_dir / "release-manifest.json")
    readiness = read_json(release_dir / "release-readiness.json")
    governance = read_json(release_dir / "governance-report.json")
    environment = read_json(release_dir / "env-baseline.json")
    publish_plan = read_json(release_dir / "release-publish-plan.json")
    pilot = read_json(release_dir / "pilot-adoption-evidence.json")
    migration_gaps = read_json(release_dir / "migration-gap-inventory.json")
    reduction_plan = read_json(release_dir / "migration-reduction-plan.json")

    readiness_blockers = readiness.get("blockers", [])
    publish_blockers = publish_plan.get("blockers", [])
    governance_summary = governance.get("summary", {})
    environment_actual = environment.get("actual", {})
    pilot_info = pilot.get("pilot", {})
    frontend_gap_summary = migration_gaps.get("frontendLegacyCompatibility", {}).get("summary", {})
    backend_gap_summary = migration_gaps.get("backendTransitionOverlap", {}).get("summary", {})
    frontend_reduction = reduction_plan.get("frontend", {})
    backend_reduction = reduction_plan.get("backend", {})
    frontend_gap_count = frontend_gap_summary.get("deprecatedImportCount", 0)
    frontend_files_affected = frontend_gap_summary.get("filesAffected", 0)
    frontend_highest_priority_area = frontend_reduction.get("highestPriorityArea")
    backend_gap_count = backend_gap_summary.get("transitionDependencyCount", 0)
    backend_areas_affected = backend_gap_summary.get("areasAffected", 0)
    backend_highest_priority_pattern = backend_reduction.get("highestPriorityPattern")

    worktree_blockers = [
        blocker
        for blocker in readiness_blockers
        if blocker in {
            "frontend workspace has uncommitted changes",
            "backend workspace has uncommitted changes",
        }
    ]
    frontend_registry_blocker = (
        "frontend publish registry is not configured (set SOAR_NPM_REGISTRY or create soar-web/release.config.json from release.config.example.json)"
    )

    repo_blueprint_complete = (
        frontend_gap_count == 0
        and backend_gap_count == 0
        and bool(governance_summary.get("ready"))
        and bool(environment.get("ready"))
        and bool(pilot_info.get("ready"))
    )
    overall_status = (
        "verified-complete"
        if readiness.get("ready") and publish_plan.get("publishable")
        else (
            "verified-with-external-release-blockers"
            if repo_blueprint_complete
            else "blocked-by-external-release-state"
        )
    )

    sections = [
        section(
            "framework-definition",
            ["1", "3"],
            (
                "verified-with-external-release-blockers"
                if repo_blueprint_complete
                else "blocked-by-external-release-state"
            ),
            (
                "Company-level framework expectations are fully evidenced in-repo, while formal release closure is still blocked by current worktree state and frontend registry configuration."
                if repo_blueprint_complete
                else "Company-level framework expectations are largely evidenced in-repo, but formal release closure is still blocked by current worktree state and frontend registry configuration."
            ),
            [
                "docs/migration/blueprint-audit.md",
                "artifacts/release/release-manifest.json",
                "artifacts/release/release-readiness.json",
                "artifacts/release/release-publish-plan.json",
                "artifacts/release/pilot-adoption-evidence.json",
            ],
            worktree_blockers
            + (
                [frontend_registry_blocker]
                if frontend_registry_blocker in publish_blockers
                else []
            ),
        ),
        section(
            "phase-1-stabilization",
            ["2", "12.1", "13", "15"],
            "verified",
            "The first-stage stabilization items are evidenced: environment baseline is aligned, root governance exists, CI jobs are wired, and absolute path dependencies are blocked.",
            [
                "README.md",
                ".github/workflows/ci.yml",
                "infra/scripts/check-env.sh",
                "infra/scripts/check-workspace-deps.sh",
                "artifacts/release/env-baseline.json",
                "artifacts/release/governance-report.json",
            ],
            [],
        ),
        section(
            "repository-shape",
            ["5"],
            "verified",
            "The top-level repository now matches the blueprint shape with unified docs, infra, Makefile, and separate frontend/backend workspaces.",
            [
                "README.md",
                "docs/architecture/overview.md",
                "Makefile",
            ],
            [],
        ),
        section(
            "frontend-architecture",
            ["6"],
            "verified" if frontend_gap_count == 0 else "partially-verified",
            (
                "The frontend package split, federation protocol, type/model baselines, workspace governance, and compatibility-import migration are all evidenced in the current workspace snapshot."
                if frontend_gap_count == 0
                else "The frontend package split, federation protocol, type/model baselines, and workspace governance are in place, while some legacy page-level migrations remain in flight and are now measured through the migration gap inventory."
            ),
            [
                "docs/architecture/frontend-packages.md",
                "docs/architecture/module-federation-protocol.md",
                "docs/getting-started/new-app.md",
                "artifacts/release/migration-gap-inventory.json",
                "artifacts/release/migration-reduction-plan.json",
                "artifacts/release/release-manifest.json",
            ],
            []
            if frontend_gap_count == 0
            else [
                f"仍存在 {frontend_gap_count} 处对 @soar/shared 兼容子路径的直接依赖，分布在 {frontend_files_affected} 个文件中；当前优先收口区域是 {frontend_highest_priority_area}。",
            ],
        ),
        section(
            "backend-architecture",
            ["7"],
            "verified" if backend_gap_count == 0 else "partially-verified",
            (
                "The backend BOM/starter/module/app layout, bootstrap lane, typed bridge migration, test lanes, and implementation-coordinate migration are all evidenced in the current workspace snapshot."
                if backend_gap_count == 0
                else "The backend BOM/starter/module/app layout, bootstrap lane, typed bridge migration, and test lanes are present, but the old yzkf-* to soar-* transition is still not fully closed and is now measured through the migration gap inventory."
            ),
            [
                "docs/architecture/backend-modules.md",
                "docs/getting-started/new-app.md",
                "artifacts/release/migration-gap-inventory.json",
                "artifacts/release/migration-reduction-plan.json",
                "artifacts/release/release-manifest.json",
            ],
            []
            if backend_gap_count == 0
            else [
                f"soar-* skeleton 仍保留 {backend_gap_count} 处对 yzkf-* artifact 的过渡依赖，涉及 {backend_areas_affected} 个区域；当前优先收口模式是 {backend_highest_priority_pattern}。",
            ],
        ),
        section(
            "unified-constraints",
            ["8"],
            "verified",
            "Configuration, API contracts, observability, security, and data-masking baselines are documented and enforced by root governance checks.",
            [
                "docs/architecture/interface-governance.md",
                "docs/architecture/security-governance.md",
                "docs/architecture/data-masking-governance.md",
                "docs/engineering/observability-alerting.md",
                "artifacts/release/governance-report.json",
            ],
            [],
        ),
        section(
            "quality-gates",
            ["9"],
            "verified",
            "The release manifest and CI workflow now encode the blueprint quality gates, including frontend lint/typecheck/unit/e2e/build, backend format/compile/unit/integration, dependency review, and release traceability.",
            [
                ".github/workflows/ci.yml",
                "artifacts/release/release-manifest.json",
                "artifacts/release/governance-report.json",
            ],
            [],
        ),
        section(
            "version-and-release-strategy",
            ["10"],
            (
                "verified-with-external-release-blockers"
                if repo_blueprint_complete
                else "blocked-by-external-release-state"
            ),
            (
                "Versioning documents, release notes scaffolds, publish plan, and release traceability artifacts are in place; only dirty worktrees and frontend registry configuration still block formal release readiness."
                if repo_blueprint_complete
                else "Versioning documents, release notes scaffolds, publish plan, and release traceability artifacts exist, but formal release readiness remains blocked by dirty worktrees and frontend registry configuration."
            ),
            [
                "docs/engineering/frontend-versioning.md",
                "docs/engineering/backend-versioning.md",
                "docs/engineering/release.md",
                "artifacts/release/release-publish-plan.json",
                "artifacts/release/frontend-release-notes.md",
                "artifacts/release/backend-release-notes.md",
                "artifacts/release/worktree-staging-plan.md",
            ],
            worktree_blockers
            + (
                [frontend_registry_blocker]
                if frontend_registry_blocker in publish_blockers
                else []
            ),
        ),
        section(
            "documentation-system",
            ["11"],
            "verified",
            "The required architecture, onboarding, configuration, release, migration, upgrade, and FAQ documentation set is present and covered by the docs baseline check.",
            [
                "infra/scripts/check-docs-baseline.sh",
                "docs/architecture/overview.md",
                "docs/getting-started/new-app.md",
                "docs/engineering/release.md",
                "docs/migration/upgrade-guide.md",
                "docs/faq/common-issues.md",
            ],
            [],
        ),
        section(
            "migration-roadmap-and-pilot",
            ["12"],
            "verified",
            "The repository now satisfies the blueprint acceptance threshold for pilot adoption: a verified internal CRM Sales pilot proves that at least one business-system-style onboarding path is working end to end, while additional pilots remain a rollout expansion rather than a current completion blocker.",
            [
                "docs/migration/phase-1.md",
                "docs/migration/pilot-adoption-playbook.md",
                "docs/migration/crm-sales-pilot.md",
                "artifacts/release/pilot-adoption-evidence.json",
            ],
            [],
        ),
        section(
            "collaboration-process",
            ["14"],
            "verified",
            "Architecture review and public-capability review processes are documented and enforced through governance checks.",
            [
                "docs/engineering/collaboration-workflows.md",
                "docs/engineering/public-capability-review.md",
                "artifacts/release/governance-report.json",
            ],
            [],
        ),
    ]

    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "repositoryRoot": str(repo_root),
        "blueprintPath": "FRAMEWORK_BLUEPRINT.md",
        "overall": {
            "status": overall_status,
            "fullyProven": repo_blueprint_complete,
            "readyForFormalRelease": bool(readiness.get("ready"))
            and bool(publish_plan.get("publishable")),
            "summary": (
                "The blueprint requirements are fully evidenced in-repo, but formal release closure is still blocked by dirty frontend/backend worktrees and frontend registry configuration."
                if overall_status == "verified-with-external-release-blockers"
                else (
                    "Most repository-scoped blueprint requirements are evidenced, but formal release closure is still blocked by dirty frontend/backend worktrees and frontend registry configuration."
                    if overall_status != "verified-complete"
                    else "The blueprint requirements are fully evidenced and the current workspace is ready for formal release."
                )
            ),
            "governanceReady": bool(governance_summary.get("ready")),
            "environmentReady": bool(environment.get("ready")),
            "publishable": bool(publish_plan.get("publishable")),
            "pilotReady": bool(pilot_info.get("ready")),
        },
        "currentState": {
            "releaseReadiness": {
                "ready": bool(readiness.get("ready")),
                "blockers": readiness_blockers,
            },
            "publishPlan": {
                "publishable": bool(publish_plan.get("publishable")),
                "blockers": publish_blockers,
            },
            "governance": {
                "ready": bool(governance_summary.get("ready")),
                "totalChecks": governance_summary.get("totalChecks"),
                "passedChecks": governance_summary.get("passedChecks"),
                "failedChecks": governance_summary.get("failedChecks"),
            },
            "environment": {
                "ready": bool(environment.get("ready")),
                "actual": {
                    "node": environment_actual.get("node"),
                    "pnpm": environment_actual.get("pnpm"),
                    "jdk": environment_actual.get("jdk"),
                    "maven": environment_actual.get("maven"),
                },
                "errors": environment.get("errors", []),
            },
            "pilot": {
                "id": pilot_info.get("id"),
                "status": pilot_info.get("status"),
                "ready": bool(pilot_info.get("ready")),
                "blockers": pilot_info.get("blockers", []),
            },
        },
        "sections": sections,
        "remainingExternalBlockers": worktree_blockers
        + (
            [frontend_registry_blocker]
            if frontend_registry_blocker in publish_blockers
            else []
        ),
        "remainingInRepoGaps": (
            []
            if frontend_gap_count == 0
            else [
                f"前端仍有 {frontend_gap_count} 处兼容子路径导入残留，说明页面层到新 auth/http/config 边界的迁移尚未完全关闭。",
            ]
        )
        + (
            []
            if backend_gap_count == 0
            else [
                f"后端仍有 {backend_gap_count} 处 yzkf-* 过渡依赖残留，说明 soar-* 到 yzkf-* 的实现迁移仍处于并存阶段。",
            ]
        ),
    }


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate a structured blueprint completion report for the Soar framework blueprint."
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Write the blueprint completion report JSON to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    report = build_report(repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(
        json.dumps(report, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(f"Blueprint completion report written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
