#!/usr/bin/env python3

from __future__ import annotations

import sys
import re
from pathlib import Path


FRONTEND_SENSITIVE_COLUMN_HELPERS = {
    "email": "maskEmailAddress",
    "phoneNumber": "maskPhoneNumber",
    "recipientPhone": "maskPhoneNumber",
}

FRONTEND_SENSITIVE_INTERPOLATION_ALLOWLIST = {
    "email": ("maskEmailAddress", "maskedEmail"),
    "phoneNumber": ("maskPhoneNumber", "maskedPhoneNumber"),
    "recipientPhone": ("maskPhoneNumber", "maskedPhoneNumber", "maskedRecipientPhone"),
}


def require_file(path: Path, repo_root: Path, errors: list[str]) -> None:
    if not path.exists():
        errors.append(f"missing required data masking governance file: {path.relative_to(repo_root)}")


def require_contains(path: Path, snippet: str, repo_root: Path, errors: list[str]) -> None:
    content = path.read_text(encoding="utf-8")
    if snippet not in content:
        errors.append(f"{path.relative_to(repo_root)} is missing required snippet: {snippet}")


def scan_backend_runtime_sources(repo_root: Path, errors: list[str]) -> None:
    source_root = repo_root / "soar-boot"
    phone_log_pattern = re.compile(r"log\.(info|warn|error)\([^;\n]*phones?=\{\}")
    email_log_pattern = re.compile(r"log\.(info|warn|error)\([^;\n]*email=\{\}")
    raw_email_exception_pattern = re.compile(r'throw new RuntimeException\("邮箱\[[^"]*"\s*\+\s*email')
    raw_phone_exception_pattern = re.compile(r'throw new RuntimeException\("手机号\[[^"]*"\s*\+\s*(phone|phoneNumber)')

    for path in source_root.rglob("src/main/java/**/*.java"):
        content = path.read_text(encoding="utf-8")
        relative = path.relative_to(repo_root)
        for line_number, line in enumerate(content.splitlines(), start=1):
            stripped = line.strip()
            if phone_log_pattern.search(stripped) and "maskPhone" not in stripped:
                errors.append(f"{relative}:{line_number} should mask phone values before logging")
            if email_log_pattern.search(stripped) and "maskEmail" not in stripped:
                errors.append(f"{relative}:{line_number} should mask email values before logging")
            if raw_email_exception_pattern.search(stripped) and "maskEmailAddress" not in stripped:
                errors.append(f"{relative}:{line_number} should not expose raw email values in runtime exceptions")
            if raw_phone_exception_pattern.search(stripped) and "maskPhoneNumber" not in stripped:
                errors.append(f"{relative}:{line_number} should not expose raw phone values in runtime exceptions")


def find_matching_brace(content: str, start_index: int) -> int:
    depth = 0
    for index in range(start_index, len(content)):
        char = content[index]
        if char == "{":
            depth += 1
        elif char == "}":
            depth -= 1
            if depth == 0:
                return index
    return -1


def scan_frontend_display_columns(repo_root: Path, errors: list[str]) -> None:
    apps_root = repo_root / "soar-web" / "apps"

    for path in apps_root.rglob("*.vue"):
        content = path.read_text(encoding="utf-8")
        relative = path.relative_to(repo_root)

        for prop_name, helper_name in FRONTEND_SENSITIVE_COLUMN_HELPERS.items():
            needle = f'prop: "{prop_name}"'
            start = 0
            while True:
                match_index = content.find(needle, start)
                if match_index == -1:
                    break

                block_start = content.rfind("{", 0, match_index)
                block_end = find_matching_brace(content, block_start) if block_start != -1 else -1
                start = match_index + len(needle)

                if block_start == -1 or block_end == -1:
                    errors.append(
                        f"{relative} contains {prop_name} display column but the masking governance parser could not locate its object block"
                    )
                    continue

                block = content[block_start : block_end + 1]
                if "formatter" not in block and "render" not in block:
                    errors.append(
                        f"{relative} should mask {prop_name} display column values before rendering table output"
                    )
                    continue

                if helper_name not in block:
                    errors.append(
                        f"{relative} should use {helper_name} for {prop_name} display column output"
                    )


def scan_frontend_template_interpolations(repo_root: Path, errors: list[str]) -> None:
    apps_root = repo_root / "soar-web" / "apps"
    interpolation_pattern = re.compile(r"\{\{\s*(.*?)\s*\}\}")

    for path in apps_root.rglob("*.vue"):
        content = path.read_text(encoding="utf-8")
        relative = path.relative_to(repo_root)

        for line_number, line in enumerate(content.splitlines(), start=1):
            for match in interpolation_pattern.finditer(line):
                expression = match.group(1)
                for field_name, allowed_tokens in FRONTEND_SENSITIVE_INTERPOLATION_ALLOWLIST.items():
                    if not re.search(rf"\b{re.escape(field_name)}\b", expression):
                        continue
                    if any(token in expression for token in allowed_tokens):
                        continue
                    errors.append(
                        f"{relative}:{line_number} should mask {field_name} before rendering template interpolation output"
                    )


def scan_frontend_template_table_columns(repo_root: Path, errors: list[str]) -> None:
    apps_root = repo_root / "soar-web" / "apps"

    for path in apps_root.rglob("*.vue"):
        content = path.read_text(encoding="utf-8")
        relative = path.relative_to(repo_root)

        for prop_name, helper_name in FRONTEND_SENSITIVE_COLUMN_HELPERS.items():
            block_pattern = re.compile(
                rf"<el-table-column\b[^>]*\bprop=\"{re.escape(prop_name)}\"[^>]*>(.*?)</el-table-column>",
                re.DOTALL,
            )
            for match in block_pattern.finditer(content):
                block = match.group(1)
                if helper_name not in block:
                    errors.append(
                        f"{relative} should use {helper_name} for {prop_name} el-table-column output"
                    )


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    masking_doc = repo_root / "docs/architecture/data-masking-governance.md"
    security_doc = repo_root / "docs/architecture/security-governance.md"
    standards_doc = repo_root / "docs/engineering/standards.md"
    status_doc = repo_root / "docs/migration/blueprint-status.md"
    readme = repo_root / "README.md"
    frontend_index = repo_root / "soar-web/packages/shared/src/index.ts"
    frontend_utils_index = repo_root / "soar-web/packages/shared/src/utils/index.ts"
    frontend_mask = repo_root / "soar-web/packages/shared/src/utils/mask.ts"
    frontend_mask_test = repo_root / "soar-web/packages/shared/src/utils/mask.test.ts"
    frontend_idcard = repo_root / "soar-web/packages/shared/src/utils/idCard.ts"
    frontend_package = repo_root / "soar-web/packages/shared/package.json"
    frontend_profile = repo_root / "soar-web/apps/main/src/views/user/UserProfile.vue"
    frontend_user_list = repo_root / "soar-web/apps/system/src/views/system/User.vue"
    frontend_user_choose = repo_root / "soar-web/apps/system/src/views/system/UserChoose.vue"
    frontend_sms_task_detail = repo_root / "soar-web/apps/system/src/views/sms/SmsTaskDetail.vue"
    backend_mask = repo_root / "soar-boot/kernel/soar-kernel-common/src/main/java/com/yzkf/kernel/common/security/SoarSensitiveMasking.java"
    backend_mask_test = repo_root / "soar-boot/kernel/soar-kernel-common/src/test/java/com/yzkf/kernel/common/security/SoarSensitiveMaskingTest.java"
    backend_system_mask = repo_root / "soar-boot/soar-impl-system-api/src/main/java/com/yzkf/system/consts/SystemSensitiveMasking.java"
    backend_user_export = repo_root / "soar-boot/soar-impl-system-api/src/main/java/com/yzkf/system/vo/UserExportVo.java"
    backend_sms_task = repo_root / "soar-boot/soar-impl-system-api/src/main/java/com/yzkf/system/domain/SysSmsTask.java"
    backend_sms_records = repo_root / "soar-boot/soar-impl-system-api/src/main/java/com/yzkf/system/domain/SysSmsRecords.java"
    sys_user = repo_root / "soar-boot/soar-impl-system-api/src/main/java/com/yzkf/system/domain/SysUser.java"
    sys_user_controller = repo_root / "soar-boot/soar-impl-system/src/main/java/com/yzkf/system/controller/SysUserController.java"
    sys_sms_task_controller = repo_root / "soar-boot/soar-impl-system/src/main/java/com/yzkf/system/controller/SysSmsTaskController.java"
    sys_sms_records_controller = repo_root / "soar-boot/soar-impl-system/src/main/java/com/yzkf/system/controller/SysSmsRecordsController.java"
    sys_user_mapper = repo_root / "soar-boot/soar-impl-system/src/main/resources/mapper/SysUserMapper.xml"

    errors: list[str] = []
    for path in (
        masking_doc,
        security_doc,
        standards_doc,
        status_doc,
        readme,
        frontend_index,
        frontend_utils_index,
        frontend_mask,
        frontend_mask_test,
        frontend_idcard,
        frontend_package,
        frontend_profile,
        frontend_user_list,
        frontend_user_choose,
        frontend_sms_task_detail,
        backend_mask,
        backend_mask_test,
        backend_system_mask,
        backend_user_export,
        backend_sms_task,
        backend_sms_records,
        sys_user,
        sys_user_controller,
        sys_sms_task_controller,
        sys_sms_records_controller,
        sys_user_mapper,
    ):
        require_file(path, repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    for snippet in (
        "## 公共 helper",
        "maskPhoneNumber",
        "maskEmailAddress",
        "maskIdCardNumber",
        "SoarSensitiveMasking",
        "EncryptHandler",
        "SysUser.clearSecret()",
        "后端运行态日志里直接打印原始手机号 / 邮箱",
        "UserProfile.vue",
        "User.vue",
        "UserChoose.vue",
        "SmsTaskDetail.vue",
        "SystemSensitiveMasking",
        "UserExportVo",
        "SysSmsTask",
        "SysSmsRecords",
        "check-data-masking-governance.py",
    ):
        require_contains(masking_doc, snippet, repo_root, errors)

    for snippet in (
        "数据脱敏现状",
        "data-masking-governance.md",
        "maskPhoneNumber",
    ):
        require_contains(security_doc, snippet, repo_root, errors)

    for snippet in (
        "check-data-masking-governance.py",
        "data-masking-governance.md",
        "SoarSensitiveMasking",
    ):
        require_contains(standards_doc, snippet, repo_root, errors)

    for snippet in (
        "数据脱敏",
        "check-data-masking-governance.py",
        "SoarSensitiveMasking",
    ):
        require_contains(status_doc, snippet, repo_root, errors)

    require_contains(readme, "data-masking-governance.md", repo_root, errors)

    for snippet in (
        'export * from "./utils/mask";',
    ):
        require_contains(frontend_index, snippet, repo_root, errors)

    for snippet in (
        "export * from './mask';",
    ):
        require_contains(frontend_utils_index, snippet, repo_root, errors)

    for snippet in (
        "export function maskPhoneNumber",
        "export function maskEmailAddress",
        "export function maskIdCardNumber",
        "export function maskMiddle",
    ):
        require_contains(frontend_mask, snippet, repo_root, errors)

    for snippet in (
        "maskPhoneNumber(\"13812345678\")",
        "maskEmailAddress(\"coder@example.com\")",
        "maskIdCardNumber(\"110101199901011234\")",
    ):
        require_contains(frontend_mask_test, snippet, repo_root, errors)

    require_contains(frontend_idcard, "return maskIdCardNumber(iden);", repo_root, errors)
    require_contains(frontend_package, '"./utils/mask"', repo_root, errors)
    for snippet in (
        'import { maskEmailAddress, maskPhoneNumber } from "@soar/shared/utils/mask";',
        'const maskedPhoneNumber = computed(() => maskPhoneNumber(userModel.phoneNumber || ""));',
        'const maskedEmail = computed(() => maskEmailAddress(userModel.email || ""));',
        "{{ maskedPhoneNumber }}",
        "{{ maskedEmail }}",
    ):
        require_contains(frontend_profile, snippet, repo_root, errors)

    for snippet in (
        'import { maskPhoneNumber } from "@soar/shared/utils/mask";',
        'prop: "phoneNumber",',
        'return maskPhoneNumber(row?.phoneNumber || "");',
    ):
        require_contains(frontend_user_list, snippet, repo_root, errors)

    for snippet in (
        'import { maskEmailAddress, maskPhoneNumber } from "@soar/shared/utils/mask";',
        'prop: "email",',
        'return maskEmailAddress(row?.email || "");',
        'prop: "phoneNumber",',
        'return maskPhoneNumber(row?.phoneNumber || "");',
    ):
        require_contains(frontend_user_choose, snippet, repo_root, errors)

    for snippet in (
        "import { maskPhoneNumber } from '@soar/shared/utils/mask';",
        '<el-table-column prop="recipientPhone" label="接收手机号码" width="120" align="center">',
        '{{ maskPhoneNumber(scope.row.recipientPhone || "") }}',
    ):
        require_contains(frontend_sms_task_detail, snippet, repo_root, errors)

    for snippet in (
        "public static String maskPhoneNumber",
        "public static String maskEmailAddress",
        "public static String maskIdCardNumber",
        "public static String maskMiddle",
    ):
        require_contains(backend_mask, snippet, repo_root, errors)

    for snippet in (
        'assertEquals("138****5678", SoarSensitiveMasking.maskPhoneNumber("13812345678"))',
        'assertEquals("c***r@example.com", SoarSensitiveMasking.maskEmailAddress("coder@example.com"))',
        'assertEquals("1101**********34", SoarSensitiveMasking.maskIdCardNumber("110101199901011234"))',
    ):
        require_contains(backend_mask_test, snippet, repo_root, errors)

    for snippet in (
        "public static String maskPhoneNumber",
        "public static String maskEmailAddress",
        'return phoneNumber.substring(0, 3) + "****" + phoneNumber.substring(phoneNumber.length() - 4);',
        'String[] parts = email.split("@", 2);',
    ):
        require_contains(backend_system_mask, snippet, repo_root, errors)

    for snippet in (
        "SystemSensitiveMasking.maskEmailAddress",
        "SystemSensitiveMasking.maskPhoneNumber",
        "exportVo.setEmail(SystemSensitiveMasking.maskEmailAddress(user.getEmail()));",
        "exportVo.setPhoneNumber(SystemSensitiveMasking.maskPhoneNumber(user.getPhoneNumber()));",
        '@Excel(name = "邮箱", width = 15)',
        '@Excel(name = "手机号码", width = 15)',
        "public static UserExportVo from(SysUser user)",
    ):
        require_contains(backend_user_export, snippet, repo_root, errors)

    for path in (backend_sms_task, backend_sms_records):
        for snippet in (
            "public",
            "maskSensitive()",
            "SystemSensitiveMasking.maskPhoneNumber",
        ):
            require_contains(path, snippet, repo_root, errors)

    require_contains(sys_user, "public void clearSecret()", repo_root, errors)
    require_contains(sys_user_controller, "ExcelUtils.exportExcelToFile(exportList, \"用户信息\", UserExportVo.class);", repo_root, errors)
    require_contains(sys_sms_task_controller, "list.forEach(SysSmsTask::maskSensitive);", repo_root, errors)
    require_contains(sys_sms_task_controller, "task.maskSensitive();", repo_root, errors)
    require_contains(sys_sms_records_controller, "list.forEach(SysSmsRecords::maskSensitive);", repo_root, errors)
    require_contains(sys_sms_records_controller, "record.maskSensitive();", repo_root, errors)
    require_contains(sys_user_mapper, 'property="email" typeHandler="EncryptHandler"', repo_root, errors)
    require_contains(sys_user_mapper, 'property="phoneNumber" typeHandler="EncryptHandler"', repo_root, errors)

    scan_backend_runtime_sources(repo_root, errors)
    scan_frontend_display_columns(repo_root, errors)
    scan_frontend_template_interpolations(repo_root, errors)
    scan_frontend_template_table_columns(repo_root, errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Data masking governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
