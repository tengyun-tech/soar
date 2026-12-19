#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_contains(repo_root: Path, path: Path, snippet: str, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    errors: list[str] = []

    config_package = repo_root / "soar-web/packages/config/src/index.ts"
    config_tests = repo_root / "soar-web/packages/config/src/index.test.ts"
    main_env = repo_root / "soar-web/apps/main/src/setup/env.ts"
    main_env_test = repo_root / "soar-web/apps/main/src/setup/env.test.ts"
    template_main = repo_root / "soar-web/templates/business-app/src/main.ts"
    template_readme = repo_root / "soar-web/templates/business-app/README.md"

    for path in (
        config_package,
        config_tests,
        main_env,
        main_env_test,
        template_main,
        template_readme,
    ):
        if not path.exists():
            errors.append(f"missing required frontend config governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(repo_root, config_package, "export function validateRuntimeConfigInput(", errors)
    require_contains(repo_root, config_package, "export function initConfig(data: RuntimeConfigInput)", errors)
    require_contains(repo_root, config_package, "const issues = validateRuntimeConfigInput(data);", errors)
    require_contains(repo_root, config_package, "throw new Error(`Invalid runtime config: ${message}`);", errors)

    require_contains(repo_root, config_tests, 'it("rejects invalid runtime config shapes before mutating runtime state"', errors)
    require_contains(repo_root, config_tests, ").toThrow(/Invalid runtime config/);", errors)

    require_contains(repo_root, main_env, "export function buildRuntimeConfigInput(", errors)
    require_contains(repo_root, main_env, "const envData = buildRuntimeConfigInput(import.meta.env);", errors)
    require_contains(repo_root, main_env, "initConfig(envData);", errors)
    require_contains(repo_root, main_env, "observability: {", errors)

    require_contains(repo_root, main_env_test, 'it("builds default app and observability runtime config from browser location"', errors)

    require_contains(repo_root, template_main, 'import {initConfig} from "@soar/config";', errors)
    require_contains(repo_root, template_main, 'import {setupFrontendObservability} from "@soar/core/observability";', errors)
    require_contains(repo_root, template_main, "initConfig({", errors)
    require_contains(repo_root, template_main, "projectInfo: {", errors)
    require_contains(repo_root, template_main, "observability: {", errors)
    require_contains(repo_root, template_main, "setupFrontendObservability({router});", errors)

    require_contains(repo_root, template_readme, "通过 `@soar/config` 初始化统一运行时配置", errors)
    require_contains(repo_root, template_readme, "统一应用配置 schema", errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Frontend config governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
