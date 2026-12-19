#!/usr/bin/env python3

from __future__ import annotations

import json
import sys
from pathlib import Path


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    index_path = repo_root / "artifacts" / "release" / "release-artifacts-index.json"
    if not index_path.exists():
        print("Release artifacts index check failed: release-artifacts-index.json is missing", file=sys.stderr)
        return 1

    index = json.loads(index_path.read_text(encoding="utf-8"))
    errors: list[str] = []

    if index.get("repositoryRoot") != str(repo_root):
        errors.append("repositoryRoot does not match current workspace")
    if index.get("artifactsDirectory") != "artifacts/release":
        errors.append("artifactsDirectory should be 'artifacts/release'")

    artifacts = index.get("artifacts")
    if not isinstance(artifacts, list) or not artifacts:
        errors.append("artifacts should be a non-empty list")
        artifacts = []

    expected_ids = {
        "release-manifest",
        "frontend-changeset-report",
        "release-readiness",
        "governance-report",
        "environment-baseline",
        "release-publish-plan",
        "pilot-adoption-evidence",
        "migration-gap-inventory",
        "migration-reduction-plan",
        "blueprint-completion-report",
        "frontend-release-notes",
        "backend-release-notes",
        "worktree-staging-plan",
        "release-summary",
    }
    actual_ids = {artifact.get("id") for artifact in artifacts if isinstance(artifact, dict)}
    missing_ids = expected_ids - actual_ids
    if missing_ids:
        errors.append(f"missing artifact ids: {', '.join(sorted(missing_ids))}")

    for artifact in artifacts:
        if not isinstance(artifact, dict):
            errors.append("artifact entries must be objects")
            continue
        artifact_id = artifact.get("id")
        description = artifact.get("description")
        relative_path = artifact.get("path")
        if not artifact_id:
            errors.append("artifact id is missing")
        if not description:
            errors.append(f"artifact '{artifact_id}' is missing description")
        if not relative_path:
            errors.append(f"artifact '{artifact_id}' is missing path")
            continue
        artifact_path = repo_root / relative_path
        if not artifact_path.exists():
            errors.append(f"artifact '{artifact_id}' points to missing file: {relative_path}")

    if errors:
        for error in errors:
            print(f"Release artifacts index check failed: {error}", file=sys.stderr)
        return 1

    print("Release artifacts index check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
