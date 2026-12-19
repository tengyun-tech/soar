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

    usage_doc = repo_root / "docs/components/usage.md"
    new_app_doc = repo_root / "docs/getting-started/new-app.md"
    template_readme = repo_root / "soar-web/templates/business-app/README.md"

    required_paths = (
        usage_doc,
        new_app_doc,
        template_readme,
        repo_root / "soar-web/templates/business-app/src/main.ts",
        repo_root / "soar-web/templates/business-app/src/router/index.ts",
        repo_root / "soar-web/templates/business-app/src/views/FrameworkCapabilitiesView.vue",
        repo_root / "soar-web/templates/business-app/src/views/FrameworkAuditsView.vue",
        repo_root / "soar-web/templates/business-app/src/views/FrameworkTelemetryView.vue",
        repo_root / "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/SoarAdminApplication.java",
        repo_root / "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/web/SoarAdminAppController.java",
        repo_root / "soar-boot/apps/soar-admin-app/src/main/resources/application.yml",
        repo_root / "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/SoarExampleApplication.java",
        repo_root / "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java",
        repo_root / "soar-boot/apps/soar-example-app/src/main/resources/application.yml",
    )

    for path in required_paths:
        if not path.exists():
            errors.append(f"missing required docs/example governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(repo_root, usage_doc, "补文档或最小示例", errors)
    require_contains(repo_root, new_app_doc, "templates/business-app/README.md", errors)
    require_contains(repo_root, new_app_doc, "FrameworkCapabilitiesView.vue", errors)
    require_contains(repo_root, new_app_doc, "FrameworkTelemetryView.vue", errors)
    require_contains(repo_root, new_app_doc, "apps/soar-admin-app", errors)
    require_contains(repo_root, new_app_doc, "apps/soar-example-app", errors)
    require_contains(repo_root, new_app_doc, "make governance-check", errors)

    require_contains(repo_root, template_readme, "@soar/config", errors)
    require_contains(repo_root, template_readme, "@soar/core/observability", errors)
    require_contains(repo_root, template_readme, "src/views/FrameworkCapabilitiesView.vue", errors)
    require_contains(repo_root, template_readme, "src/views/FrameworkAuditsView.vue", errors)
    require_contains(repo_root, template_readme, "src/views/FrameworkTelemetryView.vue", errors)
    require_contains(repo_root, template_readme, "src/router/index.ts", errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Docs and example governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
