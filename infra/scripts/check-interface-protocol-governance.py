#!/usr/bin/env python3

from __future__ import annotations

import sys
from pathlib import Path


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(f"missing required interface protocol governance file: {path.relative_to(repo_root)}")


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    architecture_doc = repo_root / "docs/architecture/interface-governance.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    status_doc = repo_root / "docs/migration/blueprint-status.md"
    shared_protocols = repo_root / "soar-web/packages/shared/src/protocols.ts"
    page_utils = repo_root / "soar-web/packages/shared/src/utils/page.ts"
    page_utils_test = repo_root / "soar-web/packages/shared/src/utils/page.test.ts"
    use_dict = repo_root / "soar-web/packages/core/src/composables/useDict.ts"
    dict_api = repo_root / "soar-web/apps/system/src/api/system/dict.ts"
    logs_api = repo_root / "soar-web/apps/system/src/api/system/logs.ts"
    framework_client = repo_root / "soar-web/packages/core/src/api/framework.ts"
    error_code = repo_root / "soar-boot/kernel/soar-kernel-common/src/main/java/com/yzkf/kernel/common/api/SoarErrorCode.java"
    api_response = repo_root / "soar-boot/kernel/soar-kernel-common/src/main/java/com/yzkf/kernel/common/api/SoarApiResponse.java"
    api_response_test = repo_root / "soar-boot/kernel/soar-kernel-common/src/test/java/com/yzkf/kernel/common/api/SoarApiResponseTest.java"
    page_query = repo_root / "soar-boot/kernel/soar-kernel-common/src/main/java/com/yzkf/kernel/common/api/SoarPageQuery.java"
    page_result = repo_root / "soar-boot/kernel/soar-kernel-common/src/main/java/com/yzkf/kernel/common/api/SoarPageResult.java"
    telemetry_event = repo_root / "soar-boot/kernel/soar-kernel-common/src/main/java/com/yzkf/kernel/common/telemetry/SoarFrontendTelemetryEvent.java"
    telemetry_query = repo_root / "soar-boot/kernel/soar-kernel-common/src/main/java/com/yzkf/kernel/common/telemetry/SoarFrontendTelemetryQuery.java"
    capability_catalog_test = repo_root / "soar-boot/kernel/soar-kernel-core/src/test/java/com/yzkf/kernel/core/app/SoarCapabilityCatalogFactoryTest.java"
    framework_advice = repo_root / "soar-boot/starters/soar-starter-observability/src/main/java/com/yzkf/starter/observability/SoarFrameworkExceptionAdvice.java"
    framework_advice_test = repo_root / "soar-boot/starters/soar-starter-observability/src/test/java/com/yzkf/starter/observability/SoarObservabilityAutoConfigurationTest.java"
    admin_it = repo_root / "soar-boot/apps/soar-admin-app/src/test/java/com/yzkf/framework/admin/web/SoarAdminAppControllerIT.java"
    example_it = repo_root / "soar-boot/apps/soar-example-app/src/test/java/com/yzkf/framework/example/web/SoarExampleAppControllerIT.java"

    errors: list[str] = []
    for path in (
        architecture_doc,
        standards_doc,
        status_doc,
        shared_protocols,
        page_utils,
        page_utils_test,
        use_dict,
        dict_api,
        logs_api,
        framework_client,
        error_code,
        api_response,
        api_response_test,
        page_query,
        page_result,
        telemetry_event,
        telemetry_query,
        capability_catalog_test,
        framework_advice,
        framework_advice_test,
        admin_it,
        example_it,
    ):
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "### 统一响应模型",
        "### 错误码体系",
        "SoarErrorCode",
        "SoarApiResponse",
        "@SoarFrameworkEndpoint",
        "### 分页、排序、筛选、字典",
        "PageQuery",
        "DictOption<T>",
        "FilterFields",
        "getPagedItems",
        "useDict",
        "SoarPageQuery",
        "SoarPageResult<T>",
        "SoarFrontendTelemetryEvent",
        "SoarFrontendTelemetryQuery",
        "HTTP 状态码承载传输层状态",
        "code` 承载业务层状态",
        "@soar/core/api/framework",
    ):
        require_contains(architecture_doc, snippet, repo_root, errors)

    for snippet in (
        "check-interface-protocol-governance.py",
        "SoarApiResponse",
        "SoarErrorCode",
        "PageQuery",
        "SoarPageResult<T>",
        "SoarFrontendTelemetryEvent",
    ):
        require_contains(standards_doc, snippet, repo_root, errors)

    for snippet in (
        "接口协议治理检查",
        "SoarApiResponse",
        "SoarErrorCode",
        "PageQuery",
        "SoarPageResult<T>",
        "SoarFrontendTelemetryEvent",
    ):
        require_contains(status_doc, snippet, repo_root, errors)

    for snippet in (
        "export interface SoarPageResult<T>",
        "export interface ApiResult<T = unknown>",
        "export interface PageQuery",
        "export interface DictOption<T = DictCode>",
        "export type FilterFields = Record<string, FilterValue | FilterValue[]>;",
    ):
        require_contains(shared_protocols, snippet, repo_root, errors)

    for snippet in (
        "export function getPagedItems<T>",
        "export function getPagedTotal<T>",
        "rows",
        "items",
    ):
        require_contains(page_utils, snippet, repo_root, errors)

    for snippet in (
        "supports legacy rows payloads",
        "supports new soar items payloads",
        "supports direct array payloads",
        "falls back to empty results for unknown payloads",
    ):
        require_contains(page_utils_test, snippet, repo_root, errors)

    for snippet in (
        "DictStoreMap",
        "DictOption",
        "dictOptions",
        "dictValue",
    ):
        require_contains(use_dict, snippet, repo_root, errors)

    for snippet in (
        "extends PageQuery",
        "Promise<ApiResult<PageResult<DictItem>>>",
    ):
        require_contains(dict_api, snippet, repo_root, errors)

    for snippet in (
        "extends PageQuery",
        "Promise<ApiResult<PageResult<LogsRecord>>>",
    ):
        require_contains(logs_api, snippet, repo_root, errors)

    for snippet in (
        "getFrameworkCapabilities",
        "getFrameworkAudits",
        "getFrameworkTelemetry",
        "ApiResult<SoarPageResult<FrameworkCapabilityRecord>>",
        "ApiResult<SoarPageResult<FrameworkAuditRecord>>",
        "ApiResult<SoarPageResult<FrameworkTelemetryRecord>>",
    ):
        require_contains(framework_client, snippet, repo_root, errors)

    for snippet in (
        "SUCCESS(0, \"success\")",
        "INVALID_REQUEST(400, \"invalid_request\")",
        "UNAUTHORIZED(401, \"unauthorized\")",
        "FORBIDDEN(403, \"forbidden\")",
        "INTERNAL_ERROR(500, \"internal_error\")",
    ):
        require_contains(error_code, snippet, repo_root, errors)

    for snippet in (
        "private final int code;",
        "private final String msg;",
        "private final T data;",
        "SoarErrorCode.SUCCESS.getCode()",
        "SoarApiResponse<T> error(SoarErrorCode errorCode, String msg, T data)",
    ):
        require_contains(api_response, snippet, repo_root, errors)

    for snippet in (
        "errorUsesProvidedErrorCode",
        "SoarErrorCode.INVALID_REQUEST",
        "assertEquals(400, response.getCode())",
    ):
        require_contains(api_response_test, snippet, repo_root, errors)

    for snippet in (
        "ResponseEntity<SoarApiResponse<Void>>",
        "SoarApiException",
        "SoarApiResponse.error(SoarErrorCode.INVALID_REQUEST",
        "SoarApiResponse.error(SoarErrorCode.INTERNAL_ERROR",
        "case FORBIDDEN -> HttpStatus.FORBIDDEN;",
    ):
        require_contains(framework_advice, snippet, repo_root, errors)

    for snippet in (
        "returnsTypedFrameworkErrorResponsesForAnnotatedControllers",
        "@SoarFrameworkEndpoint",
        "jsonPath(\"$.code\").value(400)",
        "jsonPath(\"$.code\").value(403)",
        "jsonPath(\"$.code\").value(500)",
    ):
        require_contains(framework_advice_test, snippet, repo_root, errors)

    for snippet in (
        "@Min(1)",
        "@Max(200)",
        'message = "sortOrder must be asc or desc"',
        "private String keyword;",
    ):
        require_contains(page_query, snippet, repo_root, errors)

    for snippet in (
        "private final List<T> items;",
        "private final long total;",
        "private final int pageNum;",
        "private final int pageSize;",
    ):
        require_contains(page_result, snippet, repo_root, errors)

    for snippet in (
        "class SoarFrontendTelemetryEvent",
        'regexp = "^(page_view|error|performance)$"',
        "private SoarFrontendTelemetryPageContext page;",
        "private Map<String, Object> payload;",
    ):
        require_contains(telemetry_event, snippet, repo_root, errors)

    for snippet in (
        "class SoarFrontendTelemetryQuery extends SoarPageQuery",
        'regexp = "^(timestamp|kind|appName|path)$"',
        'regexp = "^(page_view|error|performance)?$"',
    ):
        require_contains(telemetry_query, snippet, repo_root, errors)

    for snippet in (
        "filtersSortsAndPagesCapabilities",
        "query.setKeyword(\"support\")",
        "query.setSortBy(\"name\")",
        "query.setSortOrder(\"desc\")",
        "query.setPageNum(1)",
        "query.setPageSize(2)",
        "canRestrictToModulesOnly",
    ):
        require_contains(capability_catalog_test, snippet, repo_root, errors)

    for snippet in (
        "returnsTypedFrameworkErrorsForInvalidRequests",
        "getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST)",
        "path(\"code\").asInt()).isEqualTo(400)",
        "getHeaders().getFirst(\"X-Trace-Id\")",
    ):
        require_contains(admin_it, snippet, repo_root, errors)
        require_contains(example_it, snippet, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Interface protocol governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
