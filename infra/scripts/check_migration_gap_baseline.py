#!/usr/bin/env python3

from __future__ import annotations

import json
import sys
from pathlib import Path

from generate_migration_gap_inventory import build_inventory


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    baseline_path = repo_root / "infra" / "baselines" / "migration-gap-baseline.json"
    if not baseline_path.exists():
        print("Migration gap baseline check failed: baseline file is missing", file=sys.stderr)
        return 1

    baseline = json.loads(baseline_path.read_text(encoding="utf-8"))
    current = build_inventory(repo_root)

    errors: list[str] = []

    frontend_baseline = baseline.get("frontendLegacyCompatibility", {})
    frontend_summary = current.get("frontendLegacyCompatibility", {}).get("summary", {})
    backend_baseline = baseline.get("backendTransitionOverlap", {})
    backend_summary = current.get("backendTransitionOverlap", {}).get("summary", {})

    frontend_count = frontend_summary.get("deprecatedImportCount")
    frontend_count_max = frontend_baseline.get("deprecatedImportCountMax")
    if not isinstance(frontend_count, int):
        errors.append("frontend deprecatedImportCount is missing")
    elif not isinstance(frontend_count_max, int):
        errors.append("frontend deprecatedImportCountMax baseline is missing")
    elif frontend_count > frontend_count_max:
        errors.append(
            f"frontend deprecated import count regressed: current {frontend_count} > baseline {frontend_count_max}"
        )

    frontend_files = frontend_summary.get("filesAffected")
    frontend_files_max = frontend_baseline.get("filesAffectedMax")
    if not isinstance(frontend_files, int):
        errors.append("frontend filesAffected is missing")
    elif not isinstance(frontend_files_max, int):
        errors.append("frontend filesAffectedMax baseline is missing")
    elif frontend_files > frontend_files_max:
        errors.append(
            f"frontend files affected regressed: current {frontend_files} > baseline {frontend_files_max}"
        )

    backend_count = backend_summary.get("transitionDependencyCount")
    backend_count_max = backend_baseline.get("transitionDependencyCountMax")
    if not isinstance(backend_count, int):
        errors.append("backend transitionDependencyCount is missing")
    elif not isinstance(backend_count_max, int):
        errors.append("backend transitionDependencyCountMax baseline is missing")
    elif backend_count > backend_count_max:
        errors.append(
            f"backend transition dependency count regressed: current {backend_count} > baseline {backend_count_max}"
        )

    backend_areas = backend_summary.get("areasAffected")
    backend_areas_max = backend_baseline.get("areasAffectedMax")
    if not isinstance(backend_areas, int):
        errors.append("backend areasAffected is missing")
    elif not isinstance(backend_areas_max, int):
        errors.append("backend areasAffectedMax baseline is missing")
    elif backend_areas > backend_areas_max:
        errors.append(
            f"backend affected areas regressed: current {backend_areas} > baseline {backend_areas_max}"
        )

    backend_legacy_dirs = backend_summary.get("legacyModuleDirectoryCount")
    backend_legacy_dirs_max = backend_baseline.get("legacyModuleDirectoryCountMax")
    if not isinstance(backend_legacy_dirs, int):
        errors.append("backend legacyModuleDirectoryCount is missing")
    elif not isinstance(backend_legacy_dirs_max, int):
        errors.append("backend legacyModuleDirectoryCountMax baseline is missing")
    elif backend_legacy_dirs > backend_legacy_dirs_max:
        errors.append(
            f"backend legacy module directory count regressed: current {backend_legacy_dirs} > baseline {backend_legacy_dirs_max}"
        )

    if errors:
        for error in errors:
            print(f"Migration gap baseline check failed: {error}", file=sys.stderr)
        return 1

    print(
        "Migration gap baseline check passed "
        f"(frontend imports: {frontend_count}/{frontend_count_max}, "
        f"backend transition refs: {backend_count}/{backend_count_max})"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
