#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(
            f"missing required compatibility governance file: {path.relative_to(repo_root)}"
        )


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    policy_doc = repo_root / "docs/migration/compatibility-policy.md"
    upgrade_doc = repo_root / "docs/migration/upgrade-guide.md"
    frontend_versioning = repo_root / "docs/engineering/frontend-versioning.md"
    backend_versioning = repo_root / "docs/engineering/backend-versioning.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    release_doc = repo_root / "docs/engineering/release.md"
    blueprint_status = repo_root / "docs/migration/blueprint-status.md"
    readme = repo_root / "README.md"
    makefile = repo_root / "Makefile"

    errors: list[str] = []
    for path in (
        policy_doc,
        upgrade_doc,
        frontend_versioning,
        backend_versioning,
        standards_doc,
        release_doc,
        blueprint_status,
        readme,
        makefile,
        repo_root / "docs/architecture/frontend-packages.md",
        repo_root / "docs/architecture/interface-governance.md",
    ):
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "## 兼容性级别",
        "### Major",
        "### Minor",
        "### Patch",
        "## 前端兼容边界",
        "## 后端兼容边界",
        "## 协议与配置变更规则",
        "## 发布与升级证据",
        ".changeset/*.md",
        "frontend-release-notes.md",
        "backend-release-notes.md",
        "upgrade-guide.md",
        "release-manifest.json",
        "make governance-check",
        "make release-artifacts-check",
        "frontend-versioning.md",
        "backend-versioning.md",
        "typed bridge",
    ):
        require_contains(policy_doc, snippet, repo_root, errors)

    require_contains(upgrade_doc, "compatibility-policy.md", repo_root, errors)
    require_contains(frontend_versioning, "兼容性级别: major / minor / patch", repo_root, errors)
    require_contains(backend_versioning, "兼容性级别: major / minor / patch", repo_root, errors)
    require_contains(standards_doc, "check-compatibility-governance.py", repo_root, errors)
    require_contains(standards_doc, "compatibility-policy.md", repo_root, errors)
    require_contains(release_doc, "compatibility-policy.md", repo_root, errors)
    require_contains(blueprint_status, "compatibility-policy.md", repo_root, errors)
    require_contains(blueprint_status, "兼容策略", repo_root, errors)
    require_contains(readme, "compatibility-policy.md", repo_root, errors)
    require_contains(makefile, "python3 infra/scripts/check-compatibility-governance.py", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Compatibility governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
