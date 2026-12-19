#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    ui_index = repo_root / "soar-web/packages/ui/src/index.ts"
    ui_test = repo_root / "soar-web/packages/ui/src/index.test.ts"
    ui_package = repo_root / "soar-web/packages/ui/package.json"
    usage_doc = repo_root / "docs/components/usage.md"
    frontend_packages_doc = repo_root / "docs/architecture/frontend-packages.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    status_doc = repo_root / "docs/migration/blueprint-status.md"

    errors: list[str] = []
    for path in (
        ui_index,
        ui_test,
        ui_package,
        usage_doc,
        frontend_packages_doc,
        standards_doc,
        status_doc,
    ):
        if not path.exists():
            errors.append(f"missing required frontend ui governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "export const defaultUiPreset",
        "export const slateUiPreset",
        "export const builtInUiPresets",
        "createUiCssVarName",
        "createUiCssVars",
        "resolveUiPreset",
        "color-brand-primary",
    ):
        require_contains(ui_index, snippet, repo_root, errors)

    for snippet in (
        'describe("@soar/ui"',
        "creates css custom property names and maps",
        "applies token overrides without mutating source preset",
    ):
        require_contains(ui_test, snippet, repo_root, errors)

    require_contains(ui_package, '"name": "@soar/ui"', repo_root, errors)
    require_contains(usage_doc, "createUiCssVars", repo_root, errors)
    require_contains(usage_doc, "slateUiPreset", repo_root, errors)
    require_contains(frontend_packages_doc, "builtInUiPresets", repo_root, errors)
    require_contains(standards_doc, "check-frontend-ui-governance.py", repo_root, errors)
    require_contains(status_doc, "前端 UI token 治理检查", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Frontend ui governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
