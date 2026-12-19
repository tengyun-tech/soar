#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
WEB_DIR="${ROOT_DIR}/soar-web"
REQUESTED_BASE_REF="${CHANGESET_BASE_REF:-}"
CONFIG_BASE_BRANCH="$(
  WEB_DIR="${WEB_DIR}" python3 - <<'PY' 2>/dev/null
import json
import os
from pathlib import Path
config_path = Path(os.environ["WEB_DIR"]) / ".changeset" / "config.json"
if config_path.exists():
    print(json.loads(config_path.read_text(encoding="utf-8")).get("baseBranch", ""))
PY
)"

resolve_repo_context() {
  if git -C "${ROOT_DIR}" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    REPO_DIR="${ROOT_DIR}"
    RELEASE_PATHS=('soar-web/packages/**' 'soar-web/templates/**')
    return 0
  fi

  if git -C "${WEB_DIR}" rev-parse --is-inside-work-tree >/dev/null 2>&1; then
    REPO_DIR="${WEB_DIR}"
    RELEASE_PATHS=('packages/**' 'templates/**')
    return 0
  fi

  return 1
}

resolve_base_ref() {
  if [[ -n "${REQUESTED_BASE_REF}" ]] && git -C "${REPO_DIR}" rev-parse --verify "${REQUESTED_BASE_REF}" >/dev/null 2>&1; then
    BASE_REF="${REQUESTED_BASE_REF}"
    return 0
  fi

  local candidate
  for candidate in \
    "${CONFIG_BASE_BRANCH:+origin/${CONFIG_BASE_BRANCH}}" \
    "${CONFIG_BASE_BRANCH}" \
    origin/main \
    origin/master \
    main \
    master; do
    [[ -z "${candidate}" ]] && continue
    if git -C "${REPO_DIR}" rev-parse --verify "${candidate}" >/dev/null 2>&1; then
      BASE_REF="${candidate}"
      return 0
    fi
  done

  return 1
}

if ! command -v git >/dev/null 2>&1; then
  echo "Skipping changeset check because git is unavailable."
  exit 0
fi

if ! resolve_repo_context; then
  echo "Skipping changeset check because neither the root workspace nor soar-web is a git repository."
  exit 0
fi

if ! resolve_base_ref; then
  if [[ -n "${REQUESTED_BASE_REF}" ]]; then
    echo "Skipping changeset check because requested base ref '${REQUESTED_BASE_REF}' is unavailable locally."
  else
    echo "Skipping changeset check because no suitable base ref was found locally."
  fi
  exit 0
fi

if [[ -n "${CONFIG_BASE_BRANCH}" ]] && [[ "${BASE_REF}" != "${CONFIG_BASE_BRANCH}" ]] && [[ "${BASE_REF}" != "origin/${CONFIG_BASE_BRANCH}" ]]; then
  echo "Changeset base ref note: configured baseBranch '${CONFIG_BASE_BRANCH}' is unavailable locally; using '${BASE_REF}' instead."
fi

branch_release_files="$(
  git -C "${REPO_DIR}" diff --name-only "${BASE_REF}"...HEAD -- \
    "${RELEASE_PATHS[@]}"
)"

worktree_release_files="$(
  git -C "${REPO_DIR}" status --porcelain --untracked-files=all -- \
    "${RELEASE_PATHS[@]}" \
    | sed -E 's/^.. //' \
    | sed -E 's/^.* -> //'
)"

changed_release_files="$(
  printf '%s\n%s\n' "${branch_release_files}" "${worktree_release_files}" \
    | sed '/^$/d' \
    | sort -u
)"

if [[ -z "${changed_release_files}" ]]; then
  echo "No release-tracked frontend package or template changes detected."
  exit 0
fi

if find "${WEB_DIR}/.changeset" -maxdepth 1 -name '*.md' ! -name 'README.md' -print -quit | grep -q .; then
  echo "Changeset file detected for release-tracked frontend changes."
  exit 0
fi

echo "Release-tracked frontend files changed, but no changeset file was found in soar-web/.changeset/."
echo "Run 'cd soar-web && pnpm changeset' and commit the generated markdown file."
exit 1
