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
    errors: list[str] = []

    config_guide = repo_root / "docs/configuration/guide.md"
    new_app_doc = repo_root / "docs/getting-started/new-app.md"
    template_package = repo_root / "soar-web/templates/business-app/package.json"
    admin_base = repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application.yml"
    example_base = repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application.yml"

    required_paths = (
        config_guide,
        new_app_doc,
        template_package,
        admin_base,
        example_base,
        repo_root / "soar-web/apps/main/.env.development",
        repo_root / "soar-web/apps/main/.env.test",
        repo_root / "soar-web/apps/main/.env.staging",
        repo_root / "soar-web/apps/main/.env.production",
        repo_root / "soar-web/templates/business-app/.env.development",
        repo_root / "soar-web/templates/business-app/.env.test",
        repo_root / "soar-web/templates/business-app/.env.staging",
        repo_root / "soar-web/templates/business-app/.env.production",
        repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-dev.yml",
        repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-test.yml",
        repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-staging.yml",
        repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-prod.yml",
        repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-dev.yml",
        repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-test.yml",
        repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-staging.yml",
        repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-prod.yml",
    )

    for path in required_paths:
        if not path.exists():
            errors.append(f"missing required environment layer governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(repo_root, config_guide, "本地开发、测试、预发、生产四层", errors)
    require_contains(repo_root, config_guide, "soar-web/apps/main/.env.development", errors)
    require_contains(repo_root, config_guide, "soar-web/templates/business-app/.env.production", errors)
    require_contains(repo_root, config_guide, "application-staging.yml", errors)
    require_contains(repo_root, new_app_doc, ".env.staging", errors)
    require_contains(repo_root, new_app_doc, "application-prod.yml", errors)

    require_contains(repo_root, admin_base, 'active: ${SOAR_APP_PROFILE:dev}', errors)
    require_contains(repo_root, example_base, 'active: ${SOAR_APP_PROFILE:dev}', errors)

    for path, expected_mode in (
        (repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-dev.yml", "dev"),
        (repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-test.yml", "test"),
        (repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-staging.yml", "staging"),
        (repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-prod.yml", "prod"),
        (repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-dev.yml", "dev"),
        (repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-test.yml", "test"),
        (repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-staging.yml", "staging"),
        (repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-prod.yml", "prod"),
    ):
        require_contains(repo_root, path, f"mode: {expected_mode}", errors)

    template_package_json = read_json(template_package)
    files = template_package_json.get("files")
    if not isinstance(files, list):
        errors.append("soar-web/templates/business-app/package.json should declare a files allowlist")
    else:
        file_entries = {str(item) for item in files if isinstance(item, str)}
        for required_entry in (
            ".env.development",
            ".env.test",
            ".env.staging",
            ".env.production",
        ):
            if required_entry not in file_entries:
                errors.append(
                    f"soar-web/templates/business-app/package.json files allowlist is missing {required_entry}"
                )

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Environment layer governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
