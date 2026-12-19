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

    root_pom = repo_root / "soar-boot/pom.xml"
    starter_root = repo_root / "soar-boot/starters"
    starter_poms = sorted(starter_root.glob("soar-starter-*/pom.xml"))

    expected_starter_tests = (
        repo_root / "soar-boot/starters/soar-starter-auth/src/test/java/com/yzkf/starter/auth/SoarAuthAutoConfigurationTest.java",
        repo_root / "soar-boot/starters/soar-starter-auth/src/test/java/com/yzkf/starter/auth/SoarAuthStarterIT.java",
        repo_root / "soar-boot/starters/soar-starter-cache/src/test/java/com/yzkf/starter/cache/SoarCacheAutoConfigurationTest.java",
        repo_root / "soar-boot/starters/soar-starter-cache/src/test/java/com/yzkf/starter/cache/SoarCacheStarterIT.java",
        repo_root / "soar-boot/starters/soar-starter-db/src/test/java/com/yzkf/starter/db/SoarDbAutoConfigurationTest.java",
        repo_root / "soar-boot/starters/soar-starter-db/src/test/java/com/yzkf/starter/db/SoarDbStarterIT.java",
        repo_root / "soar-boot/starters/soar-starter-db/src/test/java/com/yzkf/starter/db/SoarDbMysqlStarterIT.java",
        repo_root / "soar-boot/starters/soar-starter-file/src/test/java/com/yzkf/starter/file/SoarFileAutoConfigurationTest.java",
        repo_root / "soar-boot/starters/soar-starter-file/src/test/java/com/yzkf/starter/file/SoarFileStarterIT.java",
        repo_root / "soar-boot/starters/soar-starter-file/src/test/java/com/yzkf/starter/file/SoarFileMinioStarterIT.java",
        repo_root / "soar-boot/starters/soar-starter-observability/src/test/java/com/yzkf/starter/observability/SoarObservabilityAutoConfigurationTest.java",
        repo_root / "soar-boot/starters/soar-starter-web/src/test/java/com/yzkf/starter/web/SoarWebAutoConfigurationTest.java",
        repo_root / "soar-boot/starters/soar-starter-web/src/test/java/com/yzkf/starter/web/SoarWebInvalidPropertiesTest.java",
        repo_root / "soar-boot/starters/soar-starter-web/src/test/java/com/yzkf/starter/web/SoarWebStarterIT.java",
    )

    if not root_pom.exists():
        errors.append(f"missing required backend jacoco governance file: {root_pom.relative_to(repo_root)}")

    if len(starter_poms) < 6:
        errors.append("expected at least six soar-starter-* pom.xml files under soar-boot/starters")

    for path in (*starter_poms, *expected_starter_tests):
        if not path.exists():
            errors.append(f"missing required backend jacoco governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(repo_root, root_pom, "<jacoco.version>0.8.14</jacoco.version>", errors)
    require_contains(repo_root, root_pom, "<jacoco.skip>true</jacoco.skip>", errors)
    require_contains(repo_root, root_pom, "<jacoco.minimum.class.coverage>0.95</jacoco.minimum.class.coverage>", errors)
    require_contains(repo_root, root_pom, "<artifactId>jacoco-maven-plugin</artifactId>", errors)
    require_contains(repo_root, root_pom, "<skip>${jacoco.skip}</skip>", errors)
    require_contains(repo_root, root_pom, "<id>prepare-agent</id>", errors)
    require_contains(repo_root, root_pom, "<goal>prepare-agent</goal>", errors)
    require_contains(repo_root, root_pom, "<id>report</id>", errors)
    require_contains(repo_root, root_pom, "<goal>report</goal>", errors)
    require_contains(repo_root, root_pom, "<id>check</id>", errors)
    require_contains(repo_root, root_pom, "<goal>check</goal>", errors)
    require_contains(repo_root, root_pom, "<element>BUNDLE</element>", errors)
    require_contains(repo_root, root_pom, "<counter>CLASS</counter>", errors)
    require_contains(repo_root, root_pom, "<value>COVEREDRATIO</value>", errors)
    require_contains(repo_root, root_pom, "<minimum>${jacoco.minimum.class.coverage}</minimum>", errors)

    for starter_pom in starter_poms:
        require_contains(repo_root, starter_pom, "<jacoco.skip>false</jacoco.skip>", errors)

    require_contains(repo_root, expected_starter_tests[0], "class SoarAuthAutoConfigurationTest", errors)
    require_contains(repo_root, expected_starter_tests[1], "class SoarAuthStarterIT", errors)
    require_contains(repo_root, expected_starter_tests[2], "class SoarCacheAutoConfigurationTest", errors)
    require_contains(repo_root, expected_starter_tests[3], "class SoarCacheStarterIT", errors)
    require_contains(repo_root, expected_starter_tests[4], "class SoarDbAutoConfigurationTest", errors)
    require_contains(repo_root, expected_starter_tests[5], "class SoarDbStarterIT", errors)
    require_contains(repo_root, expected_starter_tests[6], "class SoarDbMysqlStarterIT", errors)
    require_contains(repo_root, expected_starter_tests[7], "class SoarFileAutoConfigurationTest", errors)
    require_contains(repo_root, expected_starter_tests[8], "class SoarFileStarterIT", errors)
    require_contains(repo_root, expected_starter_tests[9], "class SoarFileMinioStarterIT", errors)
    require_contains(repo_root, expected_starter_tests[10], "class SoarObservabilityAutoConfigurationTest", errors)
    require_contains(repo_root, expected_starter_tests[11], "class SoarWebAutoConfigurationTest", errors)
    require_contains(repo_root, expected_starter_tests[12], "class SoarWebInvalidPropertiesTest", errors)
    require_contains(repo_root, expected_starter_tests[13], "class SoarWebStarterIT", errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Backend jacoco governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
