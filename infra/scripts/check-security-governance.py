#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(f"missing required security governance file: {path.relative_to(repo_root)}")


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    security_doc = repo_root / "docs/architecture/security-governance.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    status_doc = repo_root / "docs/migration/blueprint-status.md"
    config_guide = repo_root / "docs/configuration/guide.md"
    frontend_request = repo_root / "soar-web/apps/main/src/setup/request.ts"
    exception_advice = repo_root / "soar-boot/soar-impl-core/src/main/java/com/yzkf/core/exception/ExceptionAdvice.java"
    kaptcha_advice = repo_root / "soar-boot/soar-impl-kaptcha/src/main/java/com/yzkf/kaptcha/exception/KaptchaExceptionAdvice.java"
    project_config = repo_root / "soar-boot/soar-impl-core/src/main/java/com/yzkf/core/config/ProjectConfig.java"
    server_config = repo_root / "soar-boot/soar-impl-core/src/main/java/com/yzkf/core/config/ServerConfig.java"
    user_controller = repo_root / "soar-boot/soar-impl-system/src/main/java/com/yzkf/system/controller/SysUserController.java"
    mode_isolation = repo_root / "infra/scripts/check-mode-isolation-governance.py"
    export_tests = repo_root / "infra/scripts/check-controller-export-tests.py"

    errors: list[str] = []
    for path in (
        security_doc,
        standards_doc,
        status_doc,
        config_guide,
        frontend_request,
        exception_advice,
        kaptcha_advice,
        project_config,
        server_config,
        user_controller,
        mode_isolation,
        export_tests,
    ):
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "## 认证与鉴权边界",
        "## 文件访问与存储边界",
        "## 导入导出与审计边界",
        "## 环境隔离",
        "## 数据脱敏现状",
        "@soar/auth",
        "@soar/http",
        "SOAR_FILE_STORAGE",
        "fileName` 或 `workId`",
        "开发模式能力和生产能力必须隔离",
        "当前仓库还没有独立的数据脱敏公共模块",
        "check-security-governance.py",
    ):
        require_contains(security_doc, snippet, repo_root, errors)

    for snippet in (
        "check-security-governance.py",
        "security-governance.md",
        "数据脱敏",
    ):
        require_contains(standards_doc, snippet, repo_root, errors)

    for snippet in (
        "安全治理基线",
        "security-governance.md",
        "数据脱敏",
    ):
        require_contains(status_doc, snippet, repo_root, errors)

    for snippet in (
        "SOAR_FILE_STORAGE",
        "check-mode-isolation-governance.py",
        "更多接口与配置协议见",
    ):
        require_contains(config_guide, snippet, repo_root, errors)

    for snippet in (
        "configureHttpClient",
        "getAuthToken",
        "err.status === 401",
    ):
        require_contains(frontend_request, snippet, repo_root, errors)

    for snippet in (
        "AuthorizationDeniedException",
        "NoAuthException",
        "BindException",
        "TypedResult.error(ErrorCode.ERROR_NO_AUTH",
    ):
        require_contains(exception_advice, snippet, repo_root, errors)

    for snippet in (
        "KaptchaException",
        "ERROR_VALID_CODE",
    ):
        require_contains(kaptcha_advice, snippet, repo_root, errors)

    for snippet in (
        "private static String fileProxyPath;",
        "private static String profile = \"/files/\";",
        "public static String getFileProxyPath()",
        "public static String getDownloadPath()",
    ):
        require_contains(project_config, snippet, repo_root, errors)

    for snippet in (
        "getFilePreviewUrl",
        'proxyPath = "/file/view/";',
        'proxyPath = "/file/download/";',
    ):
        require_contains(server_config, snippet, repo_root, errors)

    for snippet in (
        '@PreAuthorize("hasAuthority(\'system:user:export\')")',
        '@PreAuthorize("hasAuthority(\'system:user:import\')")',
        '@GetMapping("/export")',
        '@PostMapping("/import")',
        '@GetMapping("/importTemplate")',
    ):
        require_contains(user_controller, snippet, repo_root, errors)

    require_contains(mode_isolation, "开发模式能力和生产能力必须隔离", repo_root, errors)
    require_contains(export_tests, "fileName assertion", repo_root, errors)
    require_contains(export_tests, "workId assertion", repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Security governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
