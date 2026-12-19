#!/usr/bin/env python3

from __future__ import annotations

import json
import sys
from pathlib import Path


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    path = repo_root / "artifacts" / "release" / "migration-gap-inventory.json"
    if not path.exists():
        print("Migration gap inventory check failed: migration-gap-inventory.json is missing", file=sys.stderr)
        return 1

    report = json.loads(path.read_text(encoding="utf-8"))
    errors: list[str] = []

    if report.get("repositoryRoot") != str(repo_root):
        errors.append("repositoryRoot does not match current workspace")

    frontend = report.get("frontendLegacyCompatibility")
    if not isinstance(frontend, dict):
        errors.append("frontendLegacyCompatibility should be an object")
    else:
        summary = frontend.get("summary")
        if not isinstance(summary, dict):
            errors.append("frontendLegacyCompatibility.summary is missing")
        else:
            if not isinstance(summary.get("deprecatedImportCount"), int):
                errors.append("frontendLegacyCompatibility.summary.deprecatedImportCount should be integer")
            if summary.get("deprecatedImportCount", 0) < 0:
                errors.append("frontendLegacyCompatibility.summary.deprecatedImportCount should not be negative")
        deprecated_paths = frontend.get("deprecatedImportPaths")
        if not isinstance(deprecated_paths, list) or not deprecated_paths:
            errors.append("frontendLegacyCompatibility.deprecatedImportPaths should be a non-empty list")
        else:
            for required_path in ("@soar/shared/utils/toast", "@soar/shared/utils/common"):
                if required_path not in deprecated_paths:
                    errors.append(f"frontendLegacyCompatibility.deprecatedImportPaths should include {required_path}")
        occurrences = frontend.get("occurrences")
        if not isinstance(occurrences, list):
            errors.append("frontendLegacyCompatibility.occurrences should be a list")

    backend = report.get("backendTransitionOverlap")
    if not isinstance(backend, dict):
        errors.append("backendTransitionOverlap should be an object")
    else:
        legacy_dirs = backend.get("legacyModuleDirectories")
        if not isinstance(legacy_dirs, list) or not legacy_dirs:
            errors.append("backendTransitionOverlap.legacyModuleDirectories should be a non-empty list")
        pom_occurrences = backend.get("pomOccurrences")
        if not isinstance(pom_occurrences, list):
            errors.append("backendTransitionOverlap.pomOccurrences should be a list")
        by_artifact = backend.get("byArtifactId")
        if not isinstance(by_artifact, list):
            errors.append("backendTransitionOverlap.byArtifactId should be a list")

    open_gaps = report.get("openGaps")
    if not isinstance(open_gaps, list) or len(open_gaps) < 2:
        errors.append("openGaps should contain at least two summary items")

    if errors:
        for error in errors:
            print(f"Migration gap inventory check failed: {error}", file=sys.stderr)
        return 1

    print("Migration gap inventory check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
