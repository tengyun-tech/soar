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

    protocol_doc = repo_root / "docs/architecture/module-federation-protocol.md"
    new_app_doc = repo_root / "docs/getting-started/new-app.md"
    template_remotes = repo_root / "soar-web/templates/business-app/remotes.js"
    template_vite = repo_root / "soar-web/templates/business-app/vite.config.js"
    template_remote_manifest = repo_root / "soar-web/templates/business-app/src/federation/remotes.json"
    main_remotes = repo_root / "soar-web/apps/main/remotes.js"
    main_vite = repo_root / "soar-web/apps/main/vite.config.js"
    main_federation = repo_root / "soar-web/apps/main/src/federation/index.ts"
    main_remote_manifest = repo_root / "soar-web/apps/main/src/federation/remotes.json"
    build_federation = repo_root / "soar-web/packages/build/src/federation.js"
    build_shared = repo_root / "soar-web/packages/build/src/federation.shared.js"
    build_federation_test = repo_root / "soar-web/packages/build/src/federation.test.ts"

    for path in (
        protocol_doc,
        new_app_doc,
        template_remotes,
        template_vite,
        template_remote_manifest,
        main_remotes,
        main_vite,
        main_federation,
        main_remote_manifest,
        build_federation,
        build_shared,
        build_federation_test,
    ):
        if not path.exists():
            errors.append(f"missing required frontend federation governance file: {path.relative_to(repo_root)}")

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    require_contains(repo_root, protocol_doc, "createFederationHostRemotes", errors)
    require_contains(repo_root, protocol_doc, "createFederationRuntimeRemotes", errors)
    require_contains(repo_root, protocol_doc, "createFederationRemoteRegistry", errors)
    require_contains(repo_root, protocol_doc, "createFederationInitModulePath", errors)
    require_contains(repo_root, protocol_doc, "templates/business-app/src/federation/remotes.json", errors)
    require_contains(repo_root, protocol_doc, "apps/main/src/federation/index.ts", errors)
    require_contains(repo_root, protocol_doc, "sharedOverrides", errors)

    require_contains(repo_root, new_app_doc, "@soar/build/federation", errors)
    require_contains(repo_root, new_app_doc, "src/federation/remotes.json", errors)
    require_contains(repo_root, new_app_doc, "core/initData", errors)

    require_contains(repo_root, template_remotes, 'import remotes from "./src/federation/remotes.json";', errors)
    require_contains(repo_root, template_remotes, "createFederationHostRemotes", errors)
    require_contains(repo_root, template_remotes, "return createFederationHostRemotes(remotes, { isProd });", errors)
    require_contains(repo_root, template_vite, "createHostViteConfig", errors)
    require_contains(repo_root, template_vite, "remotes: createTemplateRemotes", errors)

    require_contains(repo_root, main_remotes, 'import remotes from "./src/federation/remotes.json";', errors)
    require_contains(repo_root, main_remotes, "createFederationHostRemotes", errors)
    require_contains(repo_root, main_remotes, "return createFederationHostRemotes(remotes, { isProd });", errors)
    require_contains(repo_root, main_vite, "createHostViteConfig", errors)
    require_contains(repo_root, main_vite, "remotes: createMainRemotes", errors)

    require_contains(repo_root, main_federation, 'import remotes from "./remotes.json";', errors)
    require_contains(repo_root, main_federation, "createFederationRuntimeRemotes", errors)
    require_contains(repo_root, main_federation, "createFederationRemoteRegistry", errors)
    require_contains(repo_root, main_federation, "createFederationInitModulePath(remote.name)", errors)
    require_contains(repo_root, main_federation, "window.FEDERATION_REMOTES = createFederationRemoteRegistry", errors)

    require_contains(repo_root, build_federation, 'return `${remoteName}/${exposedPath}`;', errors)
    require_contains(repo_root, build_federation, 'return `/${remote.name}${resolveEntryPath(remote.entry)}`;', errors)
    require_contains(repo_root, build_federation, 'return `${devProtocol}://${devHost}:${remote.port}${resolveEntryPath(remote.entry)}`;', errors)
    require_contains(repo_root, build_shared, 'export function createFederationShared', errors)
    require_contains(repo_root, build_shared, '"@soar/core/event/eventBus"', errors)
    require_contains(repo_root, build_shared, "shared[pkg] = config;", errors)

    require_contains(repo_root, build_federation_test, 'expect(createFederationInitModulePath("system")).toBe("system/core/initData");', errors)
    require_contains(repo_root, build_federation_test, 'entry: "/report/remoteEntry.js"', errors)
    require_contains(repo_root, build_federation_test, 'entry: "http://localhost:3001/entry.js"', errors)

    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        return 1

    print("Frontend federation governance check passed")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
