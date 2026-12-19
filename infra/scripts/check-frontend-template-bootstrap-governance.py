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
    bootstrap_script = repo_root / "soar-web/scripts/bootstrap-business-app.mjs"
    makefile = repo_root / "Makefile"
    new_app_doc = repo_root / "docs/getting-started/new-app.md"
    template_readme = repo_root / "soar-web/templates/business-app/README.md"
    template_package = repo_root / "soar-web/templates/business-app/package.json"
    template_gitignore = repo_root / "soar-web/templates/business-app/.gitignore"
    status_doc = repo_root / "docs/migration/blueprint-status.md"

    errors: list[str] = []
    for path in (
        bootstrap_script,
        makefile,
        new_app_doc,
        template_readme,
        template_package,
        template_gitignore,
        status_doc,
    ):
        if not path.exists():
            errors.append(f"missing required frontend template bootstrap governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(bootstrap_script, "TEMPLATE_ENTRIES", repo_root, errors)
    require_contains(bootstrap_script, "APP_NAME", repo_root, errors)
    require_contains(bootstrap_script, "Created", repo_root, errors)
    require_contains(makefile, "web-new-app-bootstrap", repo_root, errors)
    require_contains(makefile, "bootstrap-business-app.mjs", repo_root, errors)
    require_contains(new_app_doc, "make web-new-app-bootstrap APP_NAME=crm-sales", repo_root, errors)
    require_contains(new_app_doc, "APP_FRAMEWORK_BASE_PATH", repo_root, errors)
    require_contains(template_readme, "make web-new-app-bootstrap", repo_root, errors)
    require_contains(template_package, "\".gitignore\"", repo_root, errors)
    require_contains(template_gitignore, "node_modules", repo_root, errors)
    require_contains(status_doc, "前端模板脚手架生成入口", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Frontend template bootstrap governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
