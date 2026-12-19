#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_contains(repo_root: Path, path: Path, snippet: str, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    errors: list[str] = []

    blueprint = repo_root / "FRAMEWORK_BLUEPRINT.md"
    config_guide = repo_root / "docs/configuration/guide.md"
    template_readme = repo_root / "soar-web/templates/business-app/README.md"

    main_env_dev = repo_root / "soar-web/apps/main/.env.development"
    main_env_test = repo_root / "soar-web/apps/main/.env.test"
    main_env_staging = repo_root / "soar-web/apps/main/.env.staging"
    main_env_prod = repo_root / "soar-web/apps/main/.env.production"

    template_env_dev = repo_root / "soar-web/templates/business-app/.env.development"
    template_env_test = repo_root / "soar-web/templates/business-app/.env.test"
    template_env_staging = repo_root / "soar-web/templates/business-app/.env.staging"
    template_env_prod = repo_root / "soar-web/templates/business-app/.env.production"

    admin_dev = repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-dev.yml"
    admin_test = repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-test.yml"
    admin_staging = repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-staging.yml"
    admin_prod = repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application-prod.yml"

    example_dev = repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-dev.yml"
    example_test = repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-test.yml"
    example_staging = repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-staging.yml"
    example_prod = repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application-prod.yml"

    for path in (
        blueprint,
        config_guide,
        template_readme,
        main_env_dev,
        main_env_test,
        main_env_staging,
        main_env_prod,
        template_env_dev,
        template_env_test,
        template_env_staging,
        template_env_prod,
        admin_dev,
        admin_test,
        admin_staging,
        admin_prod,
        example_dev,
        example_test,
        example_staging,
        example_prod,
    ):
        if not path.exists():
            errors.append(f"missing required mode isolation governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(repo_root, blueprint, "开发模式能力和生产能力必须隔离", errors)
    require_contains(repo_root, config_guide, "dev/test", errors)
    require_contains(repo_root, config_guide, "staging/prod", errors)
    require_contains(repo_root, template_readme, "VITE_APP_OBSERVABILITY", errors)

    for path in (main_env_dev, main_env_test, template_env_dev, template_env_test):
        require_contains(repo_root, path, "VITE_APP_OBSERVABILITY = 'false'", errors)

    for path in (main_env_staging, main_env_prod, template_env_staging, template_env_prod):
        require_contains(repo_root, path, "VITE_APP_OBSERVABILITY = 'true'", errors)

    require_contains(repo_root, main_env_staging, "https://staging-api.example.com", errors)
    require_contains(repo_root, main_env_prod, "VITE_APP_BASE_API = '/api'", errors)
    require_contains(repo_root, template_env_staging, "https://staging-api.example.com", errors)
    require_contains(repo_root, template_env_prod, "https://telemetry.example.com/events", errors)

    for path in (admin_dev, admin_test, example_dev, example_test):
        require_contains(repo_root, path, "enabled: false", errors)

    for path in (admin_staging, admin_prod, example_staging, example_prod):
        require_contains(repo_root, path, "enabled: ${SOAR_NACOS_CONFIG_ENABLED:true}", errors)
        require_contains(repo_root, path, "enabled: ${SOAR_NACOS_DISCOVERY_ENABLED:true}", errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Mode isolation governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
