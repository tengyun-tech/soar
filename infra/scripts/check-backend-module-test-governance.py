#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(
            f"missing required backend module test governance file: {path.relative_to(repo_root)}"
        )


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    makefile = repo_root / "Makefile"
    ci_readme = repo_root / "infra/ci/README.md"
    baseline_doc = repo_root / "docs/engineering/test-and-coverage-baseline.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    release_doc = repo_root / "docs/engineering/release.md"
    blueprint_status = repo_root / "docs/migration/blueprint-status.md"

    module_tests = (
        repo_root / "soar-boot/modules/soar-module-system/src/test/java/com/yzkf/module/system/SoarSystemModuleAutoConfigurationTest.java",
        repo_root / "soar-boot/modules/soar-module-job/src/test/java/com/yzkf/module/job/SoarJobModuleAutoConfigurationTest.java",
        repo_root / "soar-boot/modules/soar-module-gpt/src/test/java/com/yzkf/module/gpt/SoarGptModuleAutoConfigurationTest.java",
        repo_root / "soar-boot/modules/soar-module-report/src/test/java/com/yzkf/module/report/SoarReportModuleAutoConfigurationTest.java",
    )

    errors: list[str] = []
    for path in (
        makefile,
        ci_readme,
        baseline_doc,
        standards_doc,
        release_doc,
        blueprint_status,
        *module_tests,
    ):
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(makefile, "boot-module-test:", repo_root, errors)
    require_contains(makefile, "boot-unit-test: boot-starter-test boot-module-test boot-app-contract-test", repo_root, errors)
    require_contains(makefile, "-pl modules/soar-module-system,modules/soar-module-job,modules/soar-module-gpt -am test", repo_root, errors)
    require_contains(makefile, "-Pwith-report -pl dependencies/soar-dependencies-bom,kernel/soar-kernel-common,kernel/soar-kernel-api,soar-impl-report,modules/soar-module-report -am test", repo_root, errors)

    require_contains(ci_readme, "boot-unit-test", repo_root, errors)
    require_contains(ci_readme, "module auto-configuration 测试", repo_root, errors)

    for snippet in (
        "SoarSystemModuleAutoConfigurationTest",
        "SoarJobModuleAutoConfigurationTest",
        "SoarGptModuleAutoConfigurationTest",
        "SoarReportModuleAutoConfigurationTest",
        "make boot-unit-test",
        "soar-module-gpt",
        "soar-module-report",
    ):
        require_contains(baseline_doc, snippet, repo_root, errors)

    require_contains(standards_doc, "check-backend-module-test-governance.py", repo_root, errors)
    require_contains(standards_doc, "module 级 auto-configuration 测试入口", repo_root, errors)
    require_contains(release_doc, "boot-unit-test", repo_root, errors)
    require_contains(blueprint_status, "soar-module-gpt", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Backend module test governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
