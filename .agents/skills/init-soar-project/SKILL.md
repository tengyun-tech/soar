---
name: init-soar-project
description: Initialize and verify Soar projects with the locally installed `soar` CLI, falling back to the npm package @soar/cli through npx when needed. Use when Codex needs to create a complete Soar workspace, a frontend business or host app, a microservice backend project, a backend app, a backend service unit, or database initialization files with `soar init` or `soar create`.
---

# Initialize a Soar project

Use the locally installed `soar` executable by default. Run commands from the directory that should contain the generated target.

## Select the operation

- Create a complete workspace: `soar init <project-name>`.
- Initialize a microservice backend project: `soar init <project-name> --kind backend`.
- Initialize a standalone backend application: `soar init <project-name> --kind backend-app`.
- Create a frontend business app: `soar create <app-name> --kind business`.
- Create a frontend host app: `soar create <app-name> --kind host`.
- Add a service unit inside an existing backend project: run there with `soar create <service-name> --kind backend`.
- Initialize database SQL in an existing backend project: run there with `soar init --kind db`.

Treat an unspecified `init <name>` as a complete workspace. Ask only when the requested output type cannot be inferred safely.

## Execute

1. Inspect the destination and avoid overwriting unrelated existing files.
2. Check for `soar` on `PATH` and use it when available. If it is unavailable, confirm Node.js and npm are available and fall back to `npx --yes @soar/cli`.
3. Build the command from the user's requirements. Use kebab-case names unless the user supplied a valid name.
4. Run the same command with `--dry-run` first. Review the reported target, kind, names, and paths.
5. If the dry run matches the request, run the command without `--dry-run`.
6. Inspect the generated top-level files and report the destination and project kind. Run install, build, database execution, or version-control commands only when requested or clearly part of the user's request.

If the local executable is unavailable and package download requires network access or npm registry authentication, request the required permission rather than replacing the package with a locally guessed implementation.

## Options

Pass only options relevant to the selected kind:

- Common: `--target-dir`, `--title`, `--framework-version`, `--dry-run`.
- Business: `--framework-base-path`, `--company`.
- Backend: `--slug`, `--module`, `--framework-base-path`, `--owner`, `--java-package`, `--group-id`, `--app-version`.
- Backend app: `--artifact-id`, `--module`, `--framework-base-path`, `--owner`, `--java-package`, `--group-id`, `--app-version`, `--multi-module` or `--no-multi-module`, `--auto-register` or `--no-auto-register`.
- Database: `--target-dir`, `--profile`, `--url`, `--username`, `--password`, `--driver-class-name`, `--with-data`, `--schema-only`.

Never echo, persist, or include database passwords in the final response. Prefer datasource configuration already present in `application-dev.yml` or `application.yml`; pass credentials on the command line only when the user explicitly provides and requests them.

## Resolve failures

- Run `soar --help` when installed CLI behavior differs from these instructions. If `soar` is unavailable, run `npx --yes @soar/cli --help`.
- For unsupported option errors, remove options not valid for the chosen kind.
- Run backend service creation inside an initialized backend project.
- Run database initialization inside a backend/backend-app project or provide `--target-dir`.
- Do not use `create --kind db`; use `init --kind db`.
- Do not use `create --kind backend-app`; use `init --kind backend-app`.
