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

    properties = repo_root / "soar-boot/kernel/soar-kernel-core/src/main/java/com/yzkf/kernel/core/app/SoarAppProperties.java"
    admin_config = repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application.yml"
    example_config = repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application.yml"
    admin_controller = repo_root / "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/web/SoarAdminAppController.java"
    example_controller = repo_root / "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java"
    admin_test = repo_root / "soar-boot/apps/soar-admin-app/src/test/java/com/yzkf/framework/admin/web/SoarAdminAppControllerIT.java"
    example_test = repo_root / "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java"
    starter_auto_test = repo_root / "soar-boot/starters/soar-starter-web/src/test/java/com/yzkf/starter/web/SoarWebAutoConfigurationTest.java"
    starter_invalid_test = repo_root / "soar-boot/starters/soar-starter-web/src/test/java/com/yzkf/starter/web/SoarWebInvalidPropertiesTest.java"

    for path in (
        properties,
        admin_config,
        example_config,
        admin_controller,
        example_controller,
        admin_test,
        example_test,
        starter_auto_test,
        starter_invalid_test,
    ):
        if not path.exists():
            errors.append(f"missing required backend config governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(repo_root, properties, "@Validated", errors)
    require_contains(repo_root, properties, '@ConfigurationProperties(prefix = "soar.app")', errors)
    require_contains(repo_root, properties, "@NotBlank", errors)
    require_contains(repo_root, properties, '@Pattern(regexp = "^[a-z0-9-]+$"', errors)
    require_contains(repo_root, properties, "private String displayName", errors)
    require_contains(repo_root, properties, "private String owner", errors)

    for path, display_name in (
        (admin_config, "display-name: Soar Admin App"),
        (example_config, "display-name: Soar Example App"),
    ):
        require_contains(repo_root, path, "soar:", errors)
        require_contains(repo_root, path, "app:", errors)
        require_contains(repo_root, path, "name:", errors)
        require_contains(repo_root, path, display_name, errors)
        require_contains(repo_root, path, "owner: framework-team", errors)

    require_contains(repo_root, admin_controller, '@RequestMapping("/framework/admin")', errors)
    require_contains(repo_root, admin_controller, '@GetMapping("/config")', errors)
    require_contains(repo_root, admin_controller, "SoarApiResponse<SoarAppConfigSnapshot> config()", errors)
    require_contains(repo_root, example_controller, '@RequestMapping("/framework/example")', errors)
    require_contains(repo_root, example_controller, '@GetMapping("/config")', errors)
    require_contains(repo_root, example_controller, "SoarApiResponse<SoarAppConfigSnapshot> config()", errors)

    require_contains(repo_root, admin_test, 'JsonNode config = body("/framework/admin/config");', errors)
    require_contains(repo_root, admin_test, 'assertThat(config.path("data").path("displayName").asText()).isEqualTo("Soar Admin App");', errors)
    require_contains(repo_root, admin_test, 'assertThat(config.path("data").path("owner").asText()).isEqualTo("framework-team");', errors)
    require_contains(repo_root, example_test, 'JsonNode config = body("/framework/example/config");', errors)
    require_contains(repo_root, example_test, 'assertThat(config.path("data").path("displayName").asText()).isEqualTo("Soar Example App");', errors)
    require_contains(repo_root, example_test, 'assertThat(config.path("data").path("owner").asText()).isEqualTo("framework-team");', errors)

    require_contains(repo_root, starter_auto_test, 'assertThat(context).hasSingleBean(SoarAppProperties.class);', errors)
    require_contains(repo_root, starter_auto_test, 'assertThat(snapshot.getDisplayName()).isEqualTo("Soar Test App");', errors)
    require_contains(repo_root, starter_auto_test, 'assertThat(snapshot.getOwner()).isEqualTo("framework-team");', errors)
    require_contains(repo_root, starter_invalid_test, 'void failsWhenAppNameDoesNotMatchSchema()', errors)
    require_contains(repo_root, starter_invalid_test, '.hasMessageContaining("soar.app.name")', errors)
    require_contains(repo_root, starter_invalid_test, '.hasMessageContaining("lowercase letters, numbers and hyphen");', errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Backend config governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
