#!/usr/bin/env python3

from __future__ import annotations

import json
import sys
from pathlib import Path
from typing import Any


def read_json(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def require_contains(repo_root: Path, path: Path, snippet: str, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    web_root = repo_root / "soar-web"
    web_package = web_root / "package.json"
    prettier_config = web_root / ".prettierrc.json"
    prettier_ignore = web_root / ".prettierignore"
    standards_doc = repo_root / "docs/engineering/standards.md"
    release_doc = repo_root / "docs/engineering/release.md"
    ci_readme = repo_root / "infra/ci/README.md"

    errors: list[str] = []
    for path in (
        web_package,
        prettier_config,
        prettier_ignore,
        standards_doc,
        release_doc,
        ci_readme,
    ):
        if not path.exists():
            errors.append(
                f"missing required frontend prettier governance file: {path.relative_to(repo_root)}"
            )

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    data = read_json(web_package)
    scripts = data.get("scripts")
    dev_dependencies = data.get("devDependencies")

    if not isinstance(scripts, dict):
        errors.append("soar-web/package.json should declare scripts for prettier governance")
    else:
        lint_format = scripts.get("lint:format")
        check_script = scripts.get("check")
        if not isinstance(lint_format, str):
            errors.append("soar-web/package.json should declare a lint:format script")
        else:
            for snippet in (
                "prettier --check",
                "packages/{auth,build,config,eslint-config,http,tsconfig,ui}",
                "templates/business-app",
            ):
                if snippet not in lint_format:
                    errors.append(
                        f"soar-web/package.json lint:format should include {snippet}"
                    )
        if not isinstance(check_script, str):
            errors.append("soar-web/package.json should declare a check script")
        elif "lint:format" not in check_script:
            errors.append("soar-web/package.json check script should include lint:format")

    if not isinstance(dev_dependencies, dict):
        errors.append("soar-web/package.json should declare devDependencies for prettier governance")
    elif "prettier" not in dev_dependencies:
        errors.append("soar-web/package.json devDependencies should include prettier")

    ignore_content = prettier_ignore.read_text(encoding="utf-8")
    for snippet in ("node_modules", "dist", "**/*.d.ts", "**/*.d.ts.map", "**/*.tsbuildinfo"):
        if snippet not in ignore_content:
            errors.append(f"soar-web/.prettierignore should include {snippet}")

    require_contains(repo_root, standards_doc, "`pnpm lint:format`", errors)
    require_contains(repo_root, standards_doc, "prettier(新框架包与模板)", errors)
    require_contains(
        repo_root,
        standards_doc,
        "前端 `lint / prettier / stylelint / typecheck / unit / E2E / build`",
        errors,
    )
    require_contains(
        repo_root,
        release_doc,
        "前端 `lint / prettier / stylelint / typecheck / unit / E2E / build`",
        errors,
    )
    require_contains(
        repo_root,
        ci_readme,
        "lint / prettier / stylelint / typecheck / unit test / build",
        errors,
    )

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Frontend prettier governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
