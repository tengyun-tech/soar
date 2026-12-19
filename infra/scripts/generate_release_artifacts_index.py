#!/usr/bin/env python3

from __future__ import annotations

import argparse
import json
from datetime import datetime, timezone
from pathlib import Path


def build_index(repo_root: Path) -> dict[str, object]:
    release_dir = repo_root / "artifacts" / "release"
    artifacts = [
        {
            "id": "release-manifest",
            "path": str((release_dir / "release-manifest.json").relative_to(repo_root)),
            "description": "Traceable inventory of frontend and backend release units, versions, git metadata, and required quality-gate entrypoints.",
        },
        {
            "id": "frontend-changeset-report",
            "path": str((release_dir / "frontend-changeset-report.json").relative_to(repo_root)),
            "description": "Frontend changeset governance context, touched release units, and base-ref resolution details.",
        },
        {
            "id": "release-readiness",
            "path": str((release_dir / "release-readiness.json").relative_to(repo_root)),
            "description": "Release blockers, next actions, and aggregated frontend changeset summary.",
        },
        {
            "id": "governance-report",
            "path": str((release_dir / "governance-report.json").relative_to(repo_root)),
            "description": "Structured pass/fail report for the root governance quality gates.",
        },
        {
            "id": "environment-baseline",
            "path": str((release_dir / "env-baseline.json").relative_to(repo_root)),
            "description": "Structured machine-readable snapshot of local environment baseline compatibility.",
        },
        {
            "id": "release-publish-plan",
            "path": str((release_dir / "release-publish-plan.json").relative_to(repo_root)),
            "description": "Structured publish rehearsal plan showing current preflight blockers and per-lane publish readiness.",
        },
        {
            "id": "pilot-adoption-evidence",
            "path": str((release_dir / "pilot-adoption-evidence.json").relative_to(repo_root)),
            "description": "Structured evidence bundle for the verified internal CRM Sales pilot across the generated frontend app and the soar-crm-sales-app backend reference app.",
        },
        {
            "id": "migration-gap-inventory",
            "path": str((release_dir / "migration-gap-inventory.json").relative_to(repo_root)),
            "description": "Structured inventory of the remaining in-repo migration gaps, including frontend compatibility-path imports and backend soar-to-yzkf transition overlap.",
        },
        {
            "id": "migration-reduction-plan",
            "path": str((release_dir / "migration-reduction-plan.json").relative_to(repo_root)),
            "description": "Prioritized reduction plan derived from the migration gap inventory, showing which frontend and backend areas should be reduced first.",
        },
        {
            "id": "blueprint-completion-report",
            "path": str((release_dir / "blueprint-completion-report.json").relative_to(repo_root)),
            "description": "Structured section-by-section completion report mapping FRAMEWORK_BLUEPRINT.md requirements to current repository evidence, open gaps, and external blockers.",
        },
        {
            "id": "frontend-release-notes",
            "path": str((release_dir / "frontend-release-notes.md").relative_to(repo_root)),
            "description": "Human-readable frontend release notes scaffold generated from manifest, changeset, readiness, and publish-plan artifacts.",
        },
        {
            "id": "backend-release-notes",
            "path": str((release_dir / "backend-release-notes.md").relative_to(repo_root)),
            "description": "Human-readable backend release notes scaffold generated from manifest, readiness, and publish-plan artifacts.",
        },
        {
            "id": "worktree-staging-plan",
            "path": str((release_dir / "worktree-staging-plan.md").relative_to(repo_root)),
            "description": "Human-readable staging plan that groups the remaining dirty frontend and backend worktrees into reviewable batches without discarding blueprint scope.",
        },
        {
            "id": "release-summary",
            "path": str((release_dir / "release-artifacts-summary.md").relative_to(repo_root)),
            "description": "Human-readable markdown summary of the current release governance snapshot.",
        },
    ]

    return {
        "generatedAt": datetime.now(timezone.utc).isoformat(),
        "repositoryRoot": str(repo_root),
        "artifactsDirectory": str(release_dir.relative_to(repo_root)),
        "artifacts": artifacts,
    }


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate an index for Soar release governance artifacts."
    )
    parser.add_argument(
        "--output",
        type=Path,
        required=True,
        help="Write the release artifacts index JSON to this file.",
    )
    return parser.parse_args()


def main() -> int:
    args = parse_args()
    repo_root = Path(__file__).resolve().parents[2]
    index = build_index(repo_root)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(
        json.dumps(index, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    print(f"Release artifacts index written to {args.output}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
