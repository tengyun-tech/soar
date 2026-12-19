#!/usr/bin/env python3

from __future__ import annotations

import json
import sys
from pathlib import Path


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    path = repo_root / "artifacts" / "release" / "migration-reduction-plan.json"
    if not path.exists():
        print("Migration reduction plan check failed: migration-reduction-plan.json is missing", file=sys.stderr)
        return 1

    report = json.loads(path.read_text(encoding="utf-8"))
    errors: list[str] = []

    if report.get("repositoryRoot") != str(repo_root):
        errors.append("repositoryRoot does not match current workspace")
    if report.get("sourceArtifact") != "artifacts/release/migration-gap-inventory.json":
        errors.append("sourceArtifact should be artifacts/release/migration-gap-inventory.json")

    frontend = report.get("frontend")
    if not isinstance(frontend, dict):
        errors.append("frontend section is missing")
    else:
        frontend_summary = frontend.get("summary", {})
        frontend_gap_count = frontend_summary.get("deprecatedImportCount")
        batches = frontend.get("priorityBatches")
        if not isinstance(batches, list):
            errors.append("frontend.priorityBatches should be a list")
        elif frontend_gap_count == 0:
            if frontend.get("highestPriorityArea") is not None:
                errors.append("frontend.highestPriorityArea should be null when frontend compatibility imports are cleared")
            if batches:
                errors.append("frontend.priorityBatches should be empty when frontend compatibility imports are cleared")
        elif len(batches) < 3:
            errors.append("frontend.priorityBatches should contain at least three batches")

    backend = report.get("backend")
    if not isinstance(backend, dict):
        errors.append("backend section is missing")
    else:
        backend_summary = backend.get("summary", {})
        backend_gap_count = backend_summary.get("transitionDependencyCount")
        batches = backend.get("priorityBatches")
        if not isinstance(batches, list):
            errors.append("backend.priorityBatches should be a list")
        elif backend_gap_count == 0:
            if backend.get("highestPriorityPattern") is not None:
                errors.append("backend.highestPriorityPattern should be null when backend transition dependencies are cleared")
            if batches:
                errors.append("backend.priorityBatches should be empty when backend transition dependencies are cleared")
        elif len(batches) < 3:
            errors.append("backend.priorityBatches should contain at least three batches")

    order = report.get("recommendedOrder")
    if not isinstance(order, list) or not order:
        errors.append("recommendedOrder should be a non-empty ordered list")

    notes = report.get("notes")
    if not isinstance(notes, list) or not notes:
        errors.append("notes should be a non-empty list")

    if errors:
        for error in errors:
            print(f"Migration reduction plan check failed: {error}", file=sys.stderr)
        return 1

    print("Migration reduction plan check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
