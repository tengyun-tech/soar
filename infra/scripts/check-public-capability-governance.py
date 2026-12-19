#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(
            f"missing required public capability governance file: {path.relative_to(repo_root)}"
        )


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    review_doc = repo_root / "docs/engineering/public-capability-review.md"
    collaboration_doc = repo_root / "docs/engineering/collaboration-workflows.md"
    security_doc = repo_root / "docs/architecture/security-governance.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    release_doc = repo_root / "docs/engineering/release.md"
    blueprint_status = repo_root / "docs/migration/blueprint-status.md"
    readme = repo_root / "README.md"
    makefile = repo_root / "Makefile"

    errors: list[str] = []
    for path in (
        review_doc,
        collaboration_doc,
        security_doc,
        standards_doc,
        release_doc,
        blueprint_status,
        readme,
        makefile,
        repo_root / "docs/architecture/data-masking-governance.md",
        repo_root / "docs/engineering/observability-alerting.md",
        repo_root / "docs/migration/compatibility-policy.md",
    ):
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "## 适用范围",
        "## 最小评审问题",
        "### 1. 能力边界",
        "### 2. 权限模型",
        "### 3. 审计与可观测",
        "### 4. 敏感数据与安全",
        "### 5. 兼容性与升级",
        "### 6. 发布证据",
        "## 最小通过标准",
        "make governance-check",
        "make release-artifacts-check",
        ".changeset/*.md",
        "security-governance.md",
        "data-masking-governance.md",
        "observability-alerting.md",
        "compatibility-policy.md",
        "@PreAuthorize",
        "typed bridge",
    ):
        require_contains(review_doc, snippet, repo_root, errors)

    require_contains(collaboration_doc, "public-capability-review.md", repo_root, errors)
    require_contains(security_doc, "public-capability-review.md", repo_root, errors)
    require_contains(standards_doc, "check-public-capability-governance.py", repo_root, errors)
    require_contains(standards_doc, "public-capability-review.md", repo_root, errors)
    require_contains(release_doc, "public-capability-review.md", repo_root, errors)
    require_contains(blueprint_status, "public-capability-review.md", repo_root, errors)
    require_contains(blueprint_status, "权限与审计设计评审", repo_root, errors)
    require_contains(readme, "public-capability-review.md", repo_root, errors)
    require_contains(makefile, "python3 infra/scripts/check-public-capability-governance.py", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Public capability governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
