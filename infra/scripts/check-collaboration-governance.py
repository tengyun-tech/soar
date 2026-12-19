#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(f"missing required collaboration governance file: {path.relative_to(repo_root)}")


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    workflow_doc = repo_root / "docs/engineering/collaboration-workflows.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    release_doc = repo_root / "docs/engineering/release.md"
    blueprint_status = repo_root / "docs/migration/blueprint-status.md"
    readme = repo_root / "README.md"
    makefile = repo_root / "Makefile"
    release_manifest = repo_root / "infra/scripts/generate_release_manifest.py"
    interface_check = repo_root / "infra/scripts/check-interface-protocol-governance.py"
    security_check = repo_root / "infra/scripts/check-security-governance.py"
    masking_check = repo_root / "infra/scripts/check-data-masking-governance.py"
    template_check = repo_root / "infra/scripts/check-frontend-template-bootstrap-governance.py"
    backend_bootstrap_check = repo_root / "infra/scripts/check-backend-template-bootstrap-governance.py"

    errors: list[str] = []
    for path in (
        workflow_doc,
        standards_doc,
        release_doc,
        blueprint_status,
        readme,
        makefile,
        release_manifest,
        interface_check,
        security_check,
        masking_check,
        template_check,
        backend_bootstrap_check,
    ):
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "## 角色分工",
        "## 架构变更评审流程",
        "## 公共能力接入和发布流程",
        "架构负责人",
        "框架维护者",
        "业务接入方",
        "make governance-ci",
        "make release-artifacts-check",
        ".changeset/*.md",
        "check-interface-protocol-governance.py",
        "check-security-governance.py",
        "check-data-masking-governance.py",
        "check-backend-template-bootstrap-governance.py",
    ):
        require_contains(workflow_doc, snippet, repo_root, errors)

    for snippet in (
        "check-collaboration-governance.py",
        "collaboration-workflows.md",
    ):
        require_contains(standards_doc, snippet, repo_root, errors)
        require_contains(blueprint_status, "协作流程", repo_root, errors)
        require_contains(readme, "collaboration-workflows.md", repo_root, errors)

    for snippet in (
        "collaboration-workflows.md",
        "公共能力",
    ):
        require_contains(release_doc, snippet, repo_root, errors)

    require_contains(makefile, "python3 infra/scripts/check-collaboration-governance.py", repo_root, errors)
    require_contains(release_manifest, '"id": "security-governance"', repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Collaboration governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
