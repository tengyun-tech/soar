#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(
            f"missing required pilot adoption governance file: {path.relative_to(repo_root)}"
        )


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    playbook = repo_root / "docs/migration/pilot-adoption-playbook.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    release_doc = repo_root / "docs/engineering/release.md"
    blueprint_status = repo_root / "docs/migration/blueprint-status.md"
    readme = repo_root / "README.md"
    makefile = repo_root / "Makefile"

    required_paths = (
        playbook,
        standards_doc,
        release_doc,
        blueprint_status,
        readme,
        makefile,
        repo_root / "docs/migration/crm-sales-pilot.md",
        repo_root / "docs/getting-started/new-app.md",
        repo_root / "soar-web/scripts/bootstrap-business-app.mjs",
        repo_root / "soar-web/templates/business-app/README.md",
        repo_root / "soar-web/templates/business-app/src/views/FrameworkCapabilitiesView.vue",
        repo_root / "soar-web/templates/business-app/src/views/FrameworkAuditsView.vue",
        repo_root / "soar-web/templates/business-app/src/views/FrameworkTelemetryView.vue",
        repo_root / "soar-web/apps/crm-sales/src/views/FrameworkCapabilitiesView.vue",
        repo_root / "soar-web/apps/crm-sales/src/views/FrameworkAuditsView.vue",
        repo_root / "soar-web/apps/crm-sales/src/views/FrameworkTelemetryView.vue",
        repo_root
        / "soar-boot/apps/soar-admin-app/src/main/java/com/yzkf/framework/admin/web/SoarAdminAppController.java",
        repo_root
        / "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java",
        repo_root
        / "soar-boot/apps/soar-crm-sales-app/src/main/java/com/yzkf/framework/crm/sales/web/SoarCrmSalesAppController.java",
    )

    errors: list[str] = []
    for path in required_paths:
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "## 试点选择标准",
        "## 前端试点路径",
        "## 后端试点路径",
        "## 试点验收证据",
        "## 试点完成定义",
        "make web-new-app-bootstrap",
        "templates/business-app",
        "FrameworkCapabilitiesView.vue",
        "FrameworkAuditsView.vue",
        "FrameworkTelemetryView.vue",
        "crm-sales",
        "soar-crm-sales-app",
        "soar-admin-app",
        "soar-example-app",
        "/framework/.../capabilities",
        "/framework/.../audits",
        "/framework/.../telemetry",
        "make governance-check",
        "make release-artifacts-check",
        "至少一个业务系统按标准方式完成接入",
        "crm-sales",
        "已补上一套可验证的内部业务试点",
    ):
        require_contains(playbook, snippet, repo_root, errors)

    require_contains(standards_doc, "check-pilot-adoption-governance.py", repo_root, errors)
    require_contains(standards_doc, "pilot-adoption-playbook.md", repo_root, errors)
    require_contains(release_doc, "pilot-adoption-playbook.md", repo_root, errors)
    require_contains(release_doc, "试点", repo_root, errors)
    require_contains(blueprint_status, "pilot-adoption-playbook.md", repo_root, errors)
    require_contains(blueprint_status, "试点接入", repo_root, errors)
    require_contains(blueprint_status, "crm-sales", repo_root, errors)
    require_contains(readme, "pilot-adoption-playbook.md", repo_root, errors)
    require_contains(makefile, "python3 infra/scripts/check-pilot-adoption-governance.py", repo_root, errors)
    require_contains(makefile, "apps/soar-crm-sales-app", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Pilot adoption governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
