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
    spec = repo_root / "soar-web/e2e/business-app.spec.ts"
    config = repo_root / "soar-web/playwright.config.ts"
    package_json = repo_root / "soar-web/package.json"
    web_readme = repo_root / "soar-web/README.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    faq_doc = repo_root / "docs/faq/common-issues.md"
    upgrade_doc = repo_root / "docs/migration/upgrade-guide.md"

    errors: list[str] = []
    for path in (spec, config, package_json, web_readme, standards_doc, faq_doc, upgrade_doc):
        if not path.exists():
            errors.append(f"missing required frontend e2e governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        'testDir: "./e2e"',
        'templates/business-app/dist',
    ):
        require_contains(config, snippet, repo_root, errors)

    require_contains(
        package_json,
        'playwright test --config playwright.config.ts',
        repo_root,
        errors,
    )

    for snippet in (
        'page.route("**/framework/example/capabilities**"',
        'page.route("**/framework/example/audits**"',
        'page.route("**/framework/example/telemetry**"',
        'link", {name: "审计轨迹"}',
        'link", {name: "前端观测"}',
        'link", {name: "接入说明"}',
        'heading", {name: "HTTP 审计轨迹"}',
        'heading", {name: "前端观测事件"}',
        'heading", {name: "最小接入清单"}',
    ):
        require_contains(spec, snippet, repo_root, errors)

    require_contains(web_readme, "模板级 E2E 关键页面 smoke", repo_root, errors)
    require_contains(standards_doc, "playwright(模板关键页面 smoke)", repo_root, errors)
    require_contains(faq_doc, "playwright(模板关键页面 smoke)", repo_root, errors)
    require_contains(upgrade_doc, "模板关键页面 smoke E2E", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Frontend e2e governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
