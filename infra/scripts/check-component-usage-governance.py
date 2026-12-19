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
    usage_doc = repo_root / "docs/components/usage.md"
    component_package = repo_root / "soar-web/packages/component/package.json"
    ui_package = repo_root / "soar-web/packages/ui/package.json"
    ui_index = repo_root / "soar-web/packages/ui/src/index.ts"
    standards_doc = repo_root / "docs/engineering/standards.md"
    readme = repo_root / "README.md"
    status_doc = repo_root / "docs/migration/blueprint-status.md"

    errors: list[str] = []
    for path in (
        usage_doc,
        component_package,
        ui_package,
        ui_index,
        standards_doc,
        readme,
        status_doc,
    ):
        if not path.exists():
            errors.append(f"missing required component usage governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "@soar/component/Toolbar.vue",
        "@soar/component/dataTable/DataTable.vue",
        "@soar/component/dataTable/DataTableType",
        "@soar/ui",
        "defaultUiPreset",
        "不建议从 `@soar/component` 根路径",
        "apps/system/src/views/system/User.vue",
        "apps/main/src/views/user/UserProfile.vue",
    ):
        require_contains(usage_doc, snippet, repo_root, errors)

    for snippet in (
        '"./*"',
        '"./dist/types/*.d.ts"',
        '"default": "./src/*"',
    ):
        require_contains(component_package, snippet, repo_root, errors)

    for snippet in (
        '"name": "@soar/ui"',
        '"default": "./src/index.ts"',
    ):
        require_contains(ui_package, snippet, repo_root, errors)

    require_contains(ui_index, "defaultUiPreset", repo_root, errors)
    require_contains(standards_doc, "check-component-usage-governance.py", repo_root, errors)
    require_contains(readme, "usage.md", repo_root, errors)
    require_contains(status_doc, "组件使用指南", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Component usage governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
