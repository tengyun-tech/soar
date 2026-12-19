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

    admin_controller = repo_root / "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/web/SoarAdminAppController.java"
    example_controller = repo_root / "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java"
    admin_test = repo_root / "soar-boot/apps/soar-admin-app/src/test/java/com/yzkf/framework/admin/web/SoarAdminAppControllerIT.java"
    example_test = repo_root / "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java"

    for path in (admin_controller, example_controller, admin_test, example_test):
        if not path.exists():
            errors.append(f"missing required backend app contract governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(repo_root, admin_controller, '@RequestMapping("/framework/admin")', errors)
    require_contains(repo_root, admin_controller, '@GetMapping("/health")', errors)
    require_contains(repo_root, admin_controller, "SoarApiResponse<SoarAppDescriptor> health()", errors)
    require_contains(repo_root, admin_controller, '@GetMapping("/capabilities")', errors)
    require_contains(repo_root, admin_controller, "SoarApiResponse<SoarPageResult<SoarCapabilityDescriptor>> capabilities(", errors)
    require_contains(repo_root, admin_controller, "SoarCapabilityCatalogFactory", errors)
    require_contains(repo_root, admin_controller, '@RequestParam(defaultValue = "all") String type', errors)

    require_contains(repo_root, example_controller, '@RequestMapping("/framework/example")', errors)
    require_contains(repo_root, example_controller, '@GetMapping("/health")', errors)
    require_contains(repo_root, example_controller, "SoarApiResponse<SoarAppDescriptor> health()", errors)
    require_contains(repo_root, example_controller, '@GetMapping("/capabilities")', errors)
    require_contains(repo_root, example_controller, "SoarApiResponse<SoarPageResult<SoarCapabilityDescriptor>> capabilities(", errors)
    require_contains(repo_root, example_controller, "SoarCapabilityCatalogFactory", errors)
    require_contains(repo_root, example_controller, '@RequestParam(defaultValue = "all") String type', errors)

    require_contains(repo_root, admin_test, 'ResponseEntity<String> healthResponse = response("/framework/admin/health");', errors)
    require_contains(repo_root, admin_test, 'assertThat(health.path("data").path("app").asText()).isEqualTo("soar-admin-app");', errors)
    require_contains(repo_root, admin_test, 'JsonNode capabilities = body("/framework/admin/capabilities?pageNum=1&pageSize=5&type=all");', errors)
    require_contains(repo_root, admin_test, 'assertThat(capabilities.path("data").path("items")).anyMatch(node -> node.path("kind").asText().equals("starter"));', errors)
    require_contains(repo_root, admin_test, 'assertThat(capabilities.path("data").path("items")).anyMatch(node -> node.path("kind").asText().equals("module"));', errors)
    require_contains(repo_root, admin_test, 'ResponseEntity<String> capabilitiesResponse = response("/framework/admin/capabilities?pageNum=0&pageSize=5&type=all");', errors)
    require_contains(repo_root, admin_test, 'assertThat(capabilities.path("msg").asText()).contains("pageNum");', errors)
    require_contains(repo_root, admin_test, 'assertThat(capabilitiesResponse.getHeaders().getFirst("X-Trace-Id")).isNotBlank();', errors)

    require_contains(repo_root, example_test, 'ResponseEntity<String> healthResponse = response("/framework/example/health");', errors)
    require_contains(repo_root, example_test, 'assertThat(health.path("data").path("app").asText()).isEqualTo("soar-example-app");', errors)
    require_contains(repo_root, example_test, 'JsonNode capabilities = body("/framework/example/capabilities?pageNum=1&pageSize=5&type=module");', errors)
    require_contains(repo_root, example_test, 'assertThat(capabilities.path("data").path("items")).allMatch(node -> node.path("kind").asText().equals("module"));', errors)
    require_contains(repo_root, example_test, 'assertThat(capabilities.path("data").path("items")).anyMatch(node -> node.path("id").asText().equals("soar-module-system"));', errors)
    require_contains(repo_root, example_test, 'ResponseEntity<String> capabilitiesResponse = response("/framework/example/capabilities?pageNum=1&pageSize=201&type=module");', errors)
    require_contains(repo_root, example_test, 'assertThat(capabilities.path("msg").asText()).contains("pageSize");', errors)
    require_contains(repo_root, example_test, 'assertThat(capabilitiesResponse.getHeaders().getFirst("X-Trace-Id")).isNotBlank();', errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Backend app contract governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
