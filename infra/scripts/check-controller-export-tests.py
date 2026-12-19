#!/usr/bin/env python3

from __future__ import annotations

import re
import sys
from pathlib import Path


EXPORT_MAPPING_PATTERNS = (
    '@GetMapping("/export")',
    '@GetMapping("export")',
    '@PostMapping("/export")',
)


def find_export_controllers(boot_root: Path) -> list[Path]:
    controllers: list[Path] = []
    for source in boot_root.rglob("*Controller.java"):
        text = source.read_text(encoding="utf-8")
        if any(pattern in text for pattern in EXPORT_MAPPING_PATTERNS):
            controllers.append(source)
    return sorted(controllers)


def infer_test_path(source: Path) -> Path:
    return Path(str(source).replace("/src/main/java/", "/src/test/java/").replace(".java", "Test.java"))


def validate_export_test(source: Path, test_path: Path) -> list[str]:
    errors: list[str] = []
    source_text = source.read_text(encoding="utf-8")

    if "TypedResult<Map<String, Object>>" not in source_text:
        return errors

    if not test_path.exists():
        errors.append(f"{source.relative_to(source.parents[3])}: missing export controller test {test_path.name}")
        return errors

    test_text = test_path.read_text(encoding="utf-8")
    controller_name = source.stem

    if "export(" not in test_text and "exportAsync(" not in test_text:
        errors.append(f"{test_path.relative_to(test_path.parents[3])}: missing export invocation coverage for {controller_name}")

    is_async_export = "workId" in source_text and 'data.put("workId"' in source_text
    if is_async_export:
        if "workId" not in test_text:
            errors.append(f"{test_path.relative_to(test_path.parents[3])}: missing workId assertion for async export in {controller_name}")
    else:
        if "fileName" not in test_text:
            errors.append(f"{test_path.relative_to(test_path.parents[3])}: missing fileName assertion for export in {controller_name}")

    return errors


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    boot_root = repo_root / "soar-boot"
    errors: list[str] = []

    for source in find_export_controllers(boot_root):
        errors.extend(validate_export_test(source, infer_test_path(source)))

    if errors:
        print("Controller export test check failed: missing typed export response coverage.")
        for error in errors:
            print(f"- {error}")
        return 1

    print("Controller export test check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
