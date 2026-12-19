# Changesets Workflow

`soar-web` uses [Changesets](https://github.com/changesets/changesets) as the versioning baseline for workspace packages and templates.

Scope:

- `packages/*` public framework-facing packages must carry a changeset when their externally visible behavior changes.
- `templates/*` should also carry a changeset when the generated business-app scaffold changes in a user-visible way.
- `apps/main` and `apps/system` are host applications, so they are excluded from release versioning in `.changeset/config.json`.

Common commands:

```bash
pnpm changeset
pnpm changeset:status
pnpm changeset:version
pnpm release:prepare
```

Recommended workflow:

1. Make your package or template change.
2. Run `pnpm changeset` and select the affected package(s).
3. Describe the externally visible change in plain language.
4. Before release, run `pnpm release:prepare` to execute quality checks and materialize version/changelog updates.

When a pull request only changes docs, CI config, or application-only code under `apps/*`, no changeset file is required.
