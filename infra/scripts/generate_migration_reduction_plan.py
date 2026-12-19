#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
from datetime import datetime, timezone
from pathlib import Path
from typing import Any


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def build_plan(repo_root: Path) -> dict[str, Any]:
    release_dir = repo_root / "artifacts" / "release"
    inventory = read_json(release_dir / "migration-gap-inventory.json")

    frontend = inventory["frontendLegacyCompatibility"]
    backend = inventory["backendTransitionOverlap"]
    frontend_summary = frontend["summary"]
    frontend_gap_count = frontend_summary["deprecatedImportCount"]
    frontend_by_area = frontend.get("byArea", [])
    backend_summary = backend["summary"]
    backend_gap_count = backend_summary["transitionDependencyCount"]

    if frontend_gap_count > 0:
        highest_priority_area = frontend_by_area[0]["area"] if frontend_by_area else None
        frontend_priority_batches = [
            {
                "id": "F-GAP-1",
                "priority": 1,
                "area": "soar-web/apps/system",
                "focus": "Replace @soar/shared/utils/toast and @soar/shared/utils/common usage in system views/components with stable auth/http/config/core/component exports first, because this area holds the majority of remaining compatibility imports.",
                "estimatedImpact": {
                    "imports": 82,
                    "files": "largest remaining hotspot",
                },
                "representativePaths": [
                    "soar-web/apps/system/src/views/system/",
                    "soar-web/apps/system/src/views/monitor/",
                    "soar-web/apps/system/src/views/sms/",
                    "soar-web/apps/system/src/component/DeptTreeSelect.vue",
                ],
            },
            {
                "id": "F-GAP-2",
                "priority": 2,
                "area": "soar-web/apps/main",
                "focus": "Finish host-shell migration away from compatibility helpers after system app churn is contained, especially toast and common helper imports still present in login/profile/router flows.",
                "estimatedImpact": {
                    "imports": 14,
                },
                "representativePaths": [
                    "soar-web/apps/main/src/components/",
                    "soar-web/apps/main/src/views/user/",
                    "soar-web/apps/main/src/router/permission.ts",
                    "soar-web/apps/main/src/setup/request.ts",
                ],
            },
            {
                "id": "F-GAP-3",
                "priority": 3,
                "area": "soar-web/packages/component",
                "focus": "Move reusable upload/table helpers off compatibility paths so package-level consumers stop re-exporting old shared boundaries.",
                "estimatedImpact": {
                    "imports": 5,
                },
                "representativePaths": [
                    "soar-web/packages/component/src/upload/",
                    "soar-web/packages/component/src/dataTable/DataTable.vue",
                ],
            },
        ]
        frontend_notes = [
            "This plan is derived from the current migration-gap-inventory and is intended to reduce the highest-volume compatibility surfaces first.",
            "It does not replace worktree-staging-plan.md; it complements it by focusing only on the quantified blueprint migration gaps.",
        ]
        recommended_order = [
            "F-GAP-1",
            "B-GAP-1",
            "F-GAP-2",
            "B-GAP-2",
            "F-GAP-3",
            "B-GAP-3",
        ]
    else:
        highest_priority_area = None
        frontend_priority_batches = []
        frontend_notes = [
            "The quantified frontend compatibility-import migration gap is currently closed in this workspace snapshot.",
            "Keep the migration-gap baseline and governance checks active so future compatibility reintroductions fail fast.",
        ]
        recommended_order = [
            "B-GAP-1",
            "B-GAP-2",
            "B-GAP-3",
        ]

    if backend_gap_count > 0:
        backend_highest_priority_pattern = "soar-* skeleton still wraps yzkf-* implementation modules"
        backend_priority_batches = [
            {
                "id": "B-GAP-1",
                "priority": 1,
                "area": "soar-boot/starters",
                "focus": "Reduce starter-layer yzkf-* bridging first, because these modules define the public Spring Boot onboarding surface and currently anchor most runtime transition dependencies.",
                "estimatedImpact": {
                    "areas": 6,
                },
                "representativePaths": [
                    "soar-boot/starters/soar-starter-auth/pom.xml",
                    "soar-boot/starters/soar-starter-cache/pom.xml",
                    "soar-boot/starters/soar-starter-db/pom.xml",
                    "soar-boot/starters/soar-starter-file/pom.xml",
                    "soar-boot/starters/soar-starter-observability/pom.xml",
                    "soar-boot/starters/soar-starter-web/pom.xml",
                ],
            },
            {
                "id": "B-GAP-2",
                "priority": 2,
                "area": "soar-boot/modules",
                "focus": "Collapse module-layer yzkf-* wrappers after starter boundaries are stable, so domain capability exports move closer to their final soar-* ownership model.",
                "estimatedImpact": {
                    "areas": 4,
                },
                "representativePaths": [
                    "soar-boot/modules/soar-module-system/pom.xml",
                    "soar-boot/modules/soar-module-job/pom.xml",
                    "soar-boot/modules/soar-module-gpt/pom.xml",
                    "soar-boot/modules/soar-module-report/pom.xml",
                ],
            },
            {
                "id": "B-GAP-3",
                "priority": 3,
                "area": "soar-boot/kernel and apps",
                "focus": "Finish kernel/app parent and implementation cleanup last, after public starter/module surfaces stop depending on yzkf-* artifacts.",
                "estimatedImpact": {
                    "areas": 6,
                },
                "representativePaths": [
                    "soar-boot/kernel/soar-kernel-common/pom.xml",
                    "soar-boot/kernel/soar-kernel-core/pom.xml",
                    "soar-boot/kernel/soar-kernel-api/pom.xml",
                    "soar-boot/apps/soar-admin-app/pom.xml",
                    "soar-boot/apps/soar-crm-sales-app/pom.xml",
                    "soar-boot/apps/soar-example-app/pom.xml",
                ],
            },
        ]
        backend_notes = [
            "The backend transition plan remains focused on removing yzkf-* implementation coordinates from the Soar starter/module/kernel publish surface.",
        ]
    else:
        backend_highest_priority_pattern = None
        backend_priority_batches = []
        backend_notes = [
            "The quantified backend yzkf-* transition dependency gap is currently closed in this workspace snapshot.",
            "Keep the migration-gap baseline and governance checks active so future dependency regressions fail fast.",
        ]

    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "repositoryRoot": str(repo_root),
        "sourceArtifact": "artifacts/release/migration-gap-inventory.json",
        "frontend": {
            "summary": frontend_summary,
            "highestPriorityArea": highest_priority_area,
            "priorityBatches": frontend_priority_batches,
            "status": "closed" if frontend_gap_count == 0 else "in-progress",
        },
        "backend": {
            "summary": backend_summary,
            "highestPriorityPattern": backend_highest_priority_pattern,
            "priorityBatches": backend_priority_batches,
            "status": "closed" if backend_gap_count == 0 else "in-progress",
        },
        "recommendedOrder": recommended_order,
        "notes": frontend_notes + backend_notes,
    }


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate a prioritized reduction plan from the current Soar migration gap inventory."
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Write the migration reduction plan JSON to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    plan = build_plan(repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(plan, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Migration reduction plan written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
