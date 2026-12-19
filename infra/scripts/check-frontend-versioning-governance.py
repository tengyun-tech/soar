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
    versioning_doc = repo_root / "docs/engineering/frontend-versioning.md"
    release_doc = repo_root / "docs/engineering/release.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    readme = repo_root / "README.md"
    docs_baseline = repo_root / "infra/scripts/check-docs-baseline.sh"
    status_doc = repo_root / "docs/migration/blueprint-status.md"
    frontend_notes_script = repo_root / "infra/scripts/generate_frontend_release_notes.py"

    errors: list[str] = []
    for path in (
        versioning_doc,
        release_doc,
        standards_doc,
        readme,
        docs_baseline,
        status_doc,
        frontend_notes_script,
    ):
        if not path.exists():
            errors.append(f"missing required frontend versioning governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "# 前端版本治理",
        "packages/*",
        "templates/*",
        "changesets",
        "兼容性级别: major / minor / patch",
        "make frontend-release-notes",
    ):
        require_contains(versioning_doc, snippet, repo_root, errors)

    require_contains(docs_baseline, "docs/engineering/frontend-versioning.md", repo_root, errors)
    require_contains(release_doc, "frontend-versioning.md", repo_root, errors)
    require_contains(standards_doc, "frontend-versioning.md", repo_root, errors)
    require_contains(readme, "frontend-versioning.md", repo_root, errors)
    require_contains(status_doc, "frontend-versioning.md", repo_root, errors)
    require_contains(frontend_notes_script, "兼容性级别: major / minor / patch", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Frontend versioning governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
