#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(
            f"missing required test coverage governance file: {path.relative_to(repo_root)}"
        )


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    baseline_doc = repo_root / "docs/engineering/test-and-coverage-baseline.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    release_doc = repo_root / "docs/engineering/release.md"
    blueprint_status = repo_root / "docs/migration/blueprint-status.md"
    readme = repo_root / "README.md"
    makefile = repo_root / "Makefile"

    errors: list[str] = []
    for path in (
        baseline_doc,
        standards_doc,
        release_doc,
        blueprint_status,
        readme,
        makefile,
        repo_root / "soar-web/vitest.config.ts",
        repo_root / "soar-web/coverage/baseline/.gitkeep",
        repo_root / "infra/scripts/check-backend-jacoco-governance.py",
        repo_root / "infra/scripts/run-boot-testcontainers.sh",
        repo_root / "soar-web/packages/ui/src/index.test.ts",
        repo_root / "soar-web/packages/shared/src/utils/mask.test.ts",
        repo_root / "soar-web/e2e/business-app.spec.ts",
        repo_root / "soar-boot/starters/soar-starter-db/src/test/java/com/yzkf/starter/db/SoarDbStarterIT.java",
        repo_root / "soar-boot/starters/soar-starter-db/src/test/java/com/yzkf/starter/db/SoarDbMysqlStarterIT.java",
        repo_root / "soar-boot/modules/soar-module-gpt/src/test/java/com/yzkf/module/gpt/SoarGptModuleAutoConfigurationTest.java",
        repo_root / "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java",
    ):
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "## 当前测试分层",
        "## 正式门禁入口",
        "## 覆盖率基线",
        "## 集成测试基线",
        "70%",
        "vitest",
        "test:coverage",
        "playwright",
        "jacoco",
        "Testcontainers",
        "make governance-check",
        "make release-artifacts-check",
        "soar-starter-cache",
        "soar-starter-db",
        "soar-starter-file",
        "soar-module-gpt",
        "soar-example-app",
    ):
        require_contains(baseline_doc, snippet, repo_root, errors)

    require_contains(standards_doc, "check-test-coverage-governance.py", repo_root, errors)
    require_contains(standards_doc, "test-and-coverage-baseline.md", repo_root, errors)
    require_contains(release_doc, "test-and-coverage-baseline.md", repo_root, errors)
    require_contains(blueprint_status, "test-and-coverage-baseline.md", repo_root, errors)
    require_contains(blueprint_status, "测试深度", repo_root, errors)
    require_contains(readme, "test-and-coverage-baseline.md", repo_root, errors)
    require_contains(makefile, "python3 infra/scripts/check-test-coverage-governance.py", repo_root, errors)
    require_contains(makefile, "web-coverage:", repo_root, errors)
    require_contains(makefile, "cd soar-web && corepack pnpm test:coverage", repo_root, errors)
    require_contains(repo_root / "soar-web/package.json", "\"test:coverage\"", repo_root, errors)
    require_contains(repo_root / "soar-web/package.json", "corepack pnpm --pm-on-fail=ignore test:coverage", repo_root, errors)
    require_contains(repo_root / "soar-web/vitest.config.ts", "reportsDirectory: \"./coverage/baseline\"", repo_root, errors)
    require_contains(repo_root / "soar-web/vitest.config.ts", "thresholds:", repo_root, errors)
    require_contains(repo_root / "soar-web/vitest.config.ts", "lines: 70", repo_root, errors)
    require_contains(repo_root / "soar-web/vitest.config.ts", "functions: 70", repo_root, errors)
    require_contains(repo_root / "soar-web/vitest.config.ts", "branches: 70", repo_root, errors)
    require_contains(repo_root / "soar-web/vitest.config.ts", "statements: 70", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Test coverage governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
