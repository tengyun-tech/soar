#!/usr/bin/env python3

from __future__ import annotations

import re
import sys
from pathlib import Path


PRINT_STACK_TRACE = re.compile(r"\bprintStackTrace\s*\(")
STD_PRINT = re.compile(r"\bSystem\.(?:out|err)\.print(?:ln)?\s*\(")


def is_comment_line(line: str, in_block_comment: bool) -> tuple[bool, bool]:
    stripped = line.strip()
    if in_block_comment:
        if "*/" in stripped:
            return True, False
        return True, True
    if stripped.startswith("/*"):
        return True, "*/" not in stripped
    if stripped.startswith("//") or stripped.startswith("*"):
        return True, False
    return False, False


def main() -> int:
    repo_root = Path(__file__).resolve().parents[2]
    java_roots = sorted((repo_root / "soar-boot").glob("*/src/main/java"))
    errors: list[str] = []

    for java_root in java_roots:
        for path in sorted(java_root.rglob("*.java")):
            in_block_comment = False
            for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), start=1):
                is_comment, in_block_comment = is_comment_line(line, in_block_comment)
                if is_comment:
                    continue
                if PRINT_STACK_TRACE.search(line):
                    errors.append(
                        f"{path.relative_to(repo_root)}:{lineno} should not use printStackTrace; route failures through structured logging instead"
                    )
                if STD_PRINT.search(line):
                    errors.append(
                        f"{path.relative_to(repo_root)}:{lineno} should not use System.out/System.err print in src/main/java; use structured logging instead"
                    )

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Backend logging governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
