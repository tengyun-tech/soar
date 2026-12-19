#!/usr/bin/env bash

set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BOOT_DIR="${ROOT_DIR}/soar-boot"

if [[ -z "${DOCKER_HOST:-}" ]]; then
  if [[ -S "${HOME}/.docker/run/docker.sock" ]]; then
    export DOCKER_HOST="unix://${HOME}/.docker/run/docker.sock"
  elif [[ -S "/var/run/docker.sock" ]]; then
    export DOCKER_HOST="unix:///var/run/docker.sock"
  fi
fi

TEMP_DOCKER_CONFIG=""
if [[ -z "${DOCKER_CONFIG:-}" ]]; then
  TEMP_DOCKER_CONFIG="$(mktemp -d)"
  printf '{}\n' > "${TEMP_DOCKER_CONFIG}/config.json"
  export DOCKER_CONFIG="${TEMP_DOCKER_CONFIG}"
fi

cleanup() {
  if [[ -n "${TEMP_DOCKER_CONFIG}" && -d "${TEMP_DOCKER_CONFIG}" ]]; then
    rm -rf "${TEMP_DOCKER_CONFIG}"
  fi
}
trap cleanup EXIT

export SOAR_TESTCONTAINERS_PULL_PAUSE_TIMEOUT="${SOAR_TESTCONTAINERS_PULL_PAUSE_TIMEOUT:-180}"
export TESTCONTAINERS_PULL_PAUSE_TIMEOUT="${TESTCONTAINERS_PULL_PAUSE_TIMEOUT:-${SOAR_TESTCONTAINERS_PULL_PAUSE_TIMEOUT}}"
export TESTCONTAINERS_CHECKS_DISABLE="${TESTCONTAINERS_CHECKS_DISABLE:-true}"
export SOAR_TESTCONTAINERS_RYUK_DISABLED="${SOAR_TESTCONTAINERS_RYUK_DISABLED:-true}"
export TESTCONTAINERS_RYUK_DISABLED="${TESTCONTAINERS_RYUK_DISABLED:-${SOAR_TESTCONTAINERS_RYUK_DISABLED}}"

if [[ "${SOAR_TESTCONTAINERS_USE_MIRROR:-0}" == "1" ]]; then
  export TESTCONTAINERS_HUB_IMAGE_NAME_PREFIX="${TESTCONTAINERS_HUB_IMAGE_NAME_PREFIX:-docker.m.daocloud.io/}"
  export SOAR_TESTCONTAINERS_RYUK_IMAGE="${SOAR_TESTCONTAINERS_RYUK_IMAGE:-docker.m.daocloud.io/testcontainers/ryuk:0.9.0}"
  export SOAR_TESTCONTAINERS_REDIS_IMAGE="${SOAR_TESTCONTAINERS_REDIS_IMAGE:-docker.m.daocloud.io/library/redis:7.4-alpine}"
  export SOAR_TESTCONTAINERS_MINIO_IMAGE="${SOAR_TESTCONTAINERS_MINIO_IMAGE:-docker.m.daocloud.io/minio/minio:latest}"
fi

export TESTCONTAINERS_RYUK_CONTAINER_IMAGE="${TESTCONTAINERS_RYUK_CONTAINER_IMAGE:-${SOAR_TESTCONTAINERS_RYUK_IMAGE:-}}"

if [[ "$#" -eq 0 ]]; then
  set -- mvn -B -ntp -Denforcer.skip=true -Pframework-v2-skeleton \
    -pl starters/soar-starter-web,starters/soar-starter-auth,starters/soar-starter-cache,starters/soar-starter-db,starters/soar-starter-file,starters/soar-starter-observability \
    -am verify
fi

cd "${BOOT_DIR}"
"$@"
