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
    bootstrap_script = repo_root / "soar-boot/scripts/bootstrap-business-app.mjs"
    makefile = repo_root / "Makefile"
    new_app_doc = repo_root / "docs/getting-started/new-app.md"
    readme = repo_root / "README.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    workflow_doc = repo_root / "docs/engineering/collaboration-workflows.md"
    status_doc = repo_root / "docs/migration/blueprint-status.md"
    example_pom = repo_root / "soar-boot/apps/soar-example-app/pom.xml"
    example_app = repo_root / "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/SoarExampleApplication.java"
    example_controller = repo_root / "soar-boot/apps/soar-example-app/src/main/java/com/yzkf/framework/example/web/SoarExampleAppController.java"
    example_test = repo_root / "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java"

    errors: list[str] = []
    for path in (
        bootstrap_script,
        makefile,
        new_app_doc,
        readme,
        standards_doc,
        workflow_doc,
        status_doc,
        example_pom,
        example_app,
        example_controller,
        example_test,
    ):
        if not path.exists():
            errors.append(f"missing required backend bootstrap governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(bootstrap_script, "TEMPLATE_ENTRIES", repo_root, errors)
    require_contains(bootstrap_script, "APP_NAME", repo_root, errors)
    require_contains(bootstrap_script, "APP_ARTIFACT_ID", repo_root, errors)
    require_contains(bootstrap_script, "APP_AUTO_REGISTER", repo_root, errors)
    require_contains(bootstrap_script, "APP_JAVA_PACKAGE", repo_root, errors)
    require_contains(bootstrap_script, "apps/soar-example-app", repo_root, errors)
    require_contains(bootstrap_script, "Auto-registered", repo_root, errors)
    require_contains(makefile, "boot-new-app-bootstrap", repo_root, errors)
    require_contains(makefile, 'APP_AUTO_REGISTER="$(APP_AUTO_REGISTER)"', repo_root, errors)
    require_contains(makefile, "soar-boot && APP_NAME", repo_root, errors)
    require_contains(new_app_doc, "make boot-new-app-bootstrap APP_NAME=crm-sales", repo_root, errors)
    require_contains(new_app_doc, "APP_AUTO_REGISTER=false", repo_root, errors)
    require_contains(new_app_doc, "boot-app-contract-test", repo_root, errors)
    require_contains(new_app_doc, "APP_JAVA_PACKAGE", repo_root, errors)
    require_contains(new_app_doc, "apps/soar-example-app", repo_root, errors)
    require_contains(readme, "make boot-new-app-bootstrap APP_NAME=crm-sales", repo_root, errors)
    require_contains(readme, "APP_AUTO_REGISTER=false", repo_root, errors)
    require_contains(standards_doc, "boot-new-app-bootstrap", repo_root, errors)
    require_contains(standards_doc, "boot-app-contract-test", repo_root, errors)
    require_contains(standards_doc, "check-backend-template-bootstrap-governance.py", repo_root, errors)
    require_contains(workflow_doc, "公共 CLI / bootstrap 脚本", repo_root, errors)
    require_contains(workflow_doc, "check-backend-template-bootstrap-governance.py", repo_root, errors)
    require_contains(status_doc, "boot-new-app-bootstrap", repo_root, errors)
    require_contains(status_doc, "boot-app-image", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Backend template bootstrap governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
