#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_contains(text: str, snippet: str, errors: list[str], label: str) -> None:
    if snippet not in text:
        errors.append(f"{label} is missing required snippet: {snippet}")


def require_target_dependencies(
    makefile: str,
    target: str,
    expected_dependencies: tuple[str, ...],
    errors: list[str],
) -> None:
    prefix = f"{target}:"
    line = next(
        (raw_line.strip() for raw_line in makefile.splitlines() if raw_line.startswith(prefix)),
        None,
    )
    if line is None:
        errors.append(f"Makefile is missing target line: {prefix}")
        return
    for dependency in expected_dependencies:
        if dependency not in line:
            errors.append(
                f"Makefile target {target} should include dependency '{dependency}' to preserve CI coverage"
            )


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    workflow_path = repo_root / ".github/workflows/ci.yml"
    makefile_path = repo_root / "Makefile"
    readme_path = repo_root / "infra/ci/README.md"

    workflow = workflow_path.read_text(encoding="utf-8")
    makefile = makefile_path.read_text(encoding="utf-8")
    readme = readme_path.read_text(encoding="utf-8")

    errors: list[str] = []

    for target in ("governance-ci:", "web-ci:", "boot-ci:", "release-artifacts-check:"):
        require_contains(makefile, target, errors, "Makefile")
    require_target_dependencies(
        makefile,
        "governance-ci",
        ("governance-check", "release-artifacts-check"),
        errors,
    )
    require_target_dependencies(
        makefile,
        "web-ci",
        ("web-install", "changeset-check", "web-check", "web-e2e"),
        errors,
    )
    require_target_dependencies(
        makefile,
        "boot-ci",
        (
            "boot-format-check",
            "boot-verify",
            "boot-skeleton-validate",
            "boot-report-validate",
            "boot-unit-test",
            "boot-integration-test",
        ),
        errors,
    )
    require_target_dependencies(
        makefile,
        "boot-unit-test",
        ("boot-starter-test", "boot-module-test", "boot-app-contract-test"),
        errors,
    )
    require_contains(
        makefile,
        "cd soar-web && corepack pnpm check",
        errors,
        "Makefile",
    )
    require_contains(
        makefile,
        "-Pwith-report -pl dependencies/soar-dependencies-bom,kernel/soar-kernel-common,kernel/soar-kernel-api,soar-impl-report,modules/soar-module-report -am test",
        errors,
        "Makefile",
    )

    workflow_requirements = [
        "governance:",
        "web:",
        "boot:",
        "dependency-review:",
        "version: 9",
        "node-version: 20.19.0",
        "java-version: 17",
        "- run: make governance-report-artifact",
        "- run: make governance-ci",
        "- run: PNPM_INSTALL_FLAGS=--frozen-lockfile make web-ci",
        "- run: make boot-ci",
        "name: governance-report",
        "path: artifacts/release/governance-report.json",
        "name: release-artifacts",
        "path: artifacts/release",
        "actions/dependency-review-action@v4",
        "fail-on-severity: high",
    ]
    for snippet in workflow_requirements:
        require_contains(workflow, snippet, errors, str(workflow_path))

    readme_requirements = [
        "artifacts/release",
        "release artifacts",
        "根目录 `Makefile` 需要与 CI 门禁保持同步",
        "PNPM_INSTALL_FLAGS=--frozen-lockfile make web-ci",
        "make boot-ci",
        "spotless",
        "dependency-review",
        "soar-module-report",
        "boot-unit-test",
        "coverage",
        "pnpm test:coverage",
        "70%",
    ]
    for snippet in readme_requirements:
        require_contains(readme, snippet, errors, str(readme_path))

    if "只上传 `release-manifest.json`" in readme:
        errors.append(
            "infra/ci/README.md still says CI only uploads release-manifest.json; it should describe the full release artifacts bundle"
        )

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("CI contract check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
