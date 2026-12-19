#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")/../.."

report_path=""
root_nvmrc_path=".nvmrc"
web_nvmrc_path="soar-web/.nvmrc"
web_package_json_path="soar-web/package.json"
root_java_version_path=".java-version"
required_node_exact="20.19.0"
required_node_range="20.19.x"
required_pnpm_range="9.x"
required_java_major="17"
required_maven_range="3.9.x"
required_web_package_manager="pnpm@9.0.0"
required_web_engines_node="20.19.0"
required_web_engines_pnpm=">=9 <10"

while [[ $# -gt 0 ]]; do
  case "$1" in
    --report)
      if [[ $# -lt 2 ]]; then
        echo "Missing value for --report" >&2
        exit 2
      fi
      report_path="$2"
      shift 2
      ;;
    *)
      echo "Unknown argument: $1" >&2
      exit 2
      ;;
  esac
done

node_raw="$(node --version)"
pnpm_raw="$(pnpm --version)"
java_raw="$(java -version 2>&1 | head -n 1)"
maven_raw="$(mvn -version | head -n 1)"
root_nvmrc_value=""
web_nvmrc_value=""
web_package_manager_value=""
web_engines_node_value=""
web_engines_pnpm_value=""
root_java_version_value=""

if [[ -f "${root_nvmrc_path}" ]]; then
  root_nvmrc_value="$(tr -d '\r' < "${root_nvmrc_path}" | head -n 1)"
fi
if [[ -f "${web_nvmrc_path}" ]]; then
  web_nvmrc_value="$(tr -d '\r' < "${web_nvmrc_path}" | head -n 1)"
fi
if [[ -f "${root_java_version_path}" ]]; then
  root_java_version_value="$(tr -d '\r' < "${root_java_version_path}" | head -n 1)"
fi
if [[ -f "${web_package_json_path}" ]]; then
  web_package_fields_raw="$(
    python3 - "${web_package_json_path}" <<'PY'
import json
import sys
from pathlib import Path

package = json.loads(Path(sys.argv[1]).read_text(encoding="utf-8"))
engines = package.get("engines") or {}
print(
    "\t".join(
        [
            package.get("packageManager", ""),
            engines.get("node", ""),
            engines.get("pnpm", ""),
        ]
    )
)
PY
  )"
  IFS=$'\t' read -r web_package_manager_value web_engines_node_value web_engines_pnpm_value <<EOF
${web_package_fields_raw}
EOF
fi

echo "Node: ${node_raw}"
echo "pnpm: ${pnpm_raw}"
echo "Java: ${java_raw}"
echo "Maven: ${maven_raw}"
echo "Root .nvmrc: ${root_nvmrc_value:-<missing>}"
echo "Web .nvmrc: ${web_nvmrc_value:-<missing>}"
echo "Web packageManager: ${web_package_manager_value:-<missing>}"
echo "Web engines.node: ${web_engines_node_value:-<missing>}"
echo "Web engines.pnpm: ${web_engines_pnpm_value:-<missing>}"
echo "Root .java-version: ${root_java_version_value:-<missing>}"

node_version="${node_raw#v}"
pnpm_version="${pnpm_raw}"
java_version="${java_raw}"
maven_version="${maven_raw}"
errors=()
report_errors=()
status=0

case "${node_version}" in
  20.19.*) ;;
  *)
    errors+=("Node.js: expected ${required_node_range}, got ${node_version}. Suggested fix: install/use Node.js ${required_node_exact} (for example via 'nvm use' from the repo root) and rerun 'make doctor'.")
    report_errors+=("Node.js expected ${required_node_range} but got ${node_version}")
    ;;
esac

case "${pnpm_version}" in
  9.*) ;;
  *)
    errors+=("pnpm: expected ${required_pnpm_range}, got ${pnpm_version}. Suggested fix: enable Corepack and activate pnpm 9 (for example 'corepack prepare pnpm@9 --activate').")
    report_errors+=("pnpm expected ${required_pnpm_range} but got ${pnpm_version}")
    ;;
esac

if ! printf '%s' "${java_version}" | grep -E 'version "17(\.|")' >/dev/null; then
  errors+=("JDK: expected ${required_java_major}, got '${java_version}'. Suggested fix: install JDK ${required_java_major}, use the repo root .java-version, and point JAVA_HOME to it before running Maven or 'make boot-*'.")
  report_errors+=("JDK expected ${required_java_major} but got ${java_version}")
fi

if ! printf '%s' "${maven_version}" | grep -E 'Apache Maven 3\.9' >/dev/null; then
  errors+=("Maven: expected ${required_maven_range}, got '${maven_version}'. Suggested fix: install Maven 3.9+ and ensure 'mvn -version' resolves to that binary.")
  report_errors+=("Maven expected ${required_maven_range} but got ${maven_version}")
fi

if [[ -z "${root_nvmrc_value}" ]]; then
  errors+=("Root version file: expected ${root_nvmrc_path} to exist with Node.js ${required_node_exact}. Suggested fix: restore the tracked version file and rerun 'make doctor'.")
  report_errors+=("Missing ${root_nvmrc_path} version file")
elif [[ "${root_nvmrc_value}" != "${required_node_exact}" ]]; then
  errors+=("Root version file: expected ${root_nvmrc_path} to contain ${required_node_exact}, got ${root_nvmrc_value}. Suggested fix: sync the file with the documented Node baseline.")
  report_errors+=("${root_nvmrc_path} expected ${required_node_exact} but got ${root_nvmrc_value}")
fi

if [[ -z "${web_nvmrc_value}" ]]; then
  errors+=("Frontend version file: expected ${web_nvmrc_path} to exist with Node.js ${required_node_exact}. Suggested fix: restore the tracked version file and rerun 'make doctor'.")
  report_errors+=("Missing ${web_nvmrc_path} version file")
elif [[ "${web_nvmrc_value}" != "${required_node_exact}" ]]; then
  errors+=("Frontend version file: expected ${web_nvmrc_path} to contain ${required_node_exact}, got ${web_nvmrc_value}. Suggested fix: sync the file with the documented Node baseline.")
  report_errors+=("${web_nvmrc_path} expected ${required_node_exact} but got ${web_nvmrc_value}")
elif [[ "${web_nvmrc_value}" != "${root_nvmrc_value}" ]]; then
  errors+=("Node version files: expected ${web_nvmrc_path} to stay aligned with ${root_nvmrc_path}, but got ${web_nvmrc_value} vs ${root_nvmrc_value}. Suggested fix: keep both files on the same Node baseline.")
  report_errors+=("${web_nvmrc_path} does not match ${root_nvmrc_path}")
fi

if [[ -z "${root_java_version_value}" ]]; then
  errors+=("Root version file: expected ${root_java_version_path} to exist with JDK ${required_java_major}. Suggested fix: restore the tracked version file and rerun 'make doctor'.")
  report_errors+=("Missing ${root_java_version_path} version file")
elif [[ "${root_java_version_value}" != "${required_java_major}" ]]; then
  errors+=("Root version file: expected ${root_java_version_path} to contain ${required_java_major}, got ${root_java_version_value}. Suggested fix: sync the file with the documented JDK baseline.")
  report_errors+=("${root_java_version_path} expected ${required_java_major} but got ${root_java_version_value}")
fi

if [[ ! -f "${web_package_json_path}" ]]; then
  errors+=("Frontend workspace metadata: expected ${web_package_json_path} to exist with the documented packageManager and engines fields. Suggested fix: restore the tracked package manifest and rerun 'make doctor'.")
  report_errors+=("Missing ${web_package_json_path} workspace metadata file")
else
  if [[ -z "${web_package_manager_value}" ]]; then
    errors+=("Frontend workspace metadata: expected ${web_package_json_path} packageManager to be ${required_web_package_manager}, but it is missing. Suggested fix: restore the workspace packageManager baseline.")
    report_errors+=("${web_package_json_path} packageManager is missing")
  elif [[ "${web_package_manager_value}" != "${required_web_package_manager}" ]]; then
    errors+=("Frontend workspace metadata: expected ${web_package_json_path} packageManager to be ${required_web_package_manager}, got ${web_package_manager_value}. Suggested fix: sync the workspace packageManager baseline.")
    report_errors+=("${web_package_json_path} packageManager expected ${required_web_package_manager} but got ${web_package_manager_value}")
  fi

  if [[ -z "${web_engines_node_value}" ]]; then
    errors+=("Frontend workspace metadata: expected ${web_package_json_path} engines.node to be ${required_web_engines_node}, but it is missing. Suggested fix: restore the workspace Node engine baseline.")
    report_errors+=("${web_package_json_path} engines.node is missing")
  elif [[ "${web_engines_node_value}" != "${required_web_engines_node}" ]]; then
    errors+=("Frontend workspace metadata: expected ${web_package_json_path} engines.node to be ${required_web_engines_node}, got ${web_engines_node_value}. Suggested fix: sync the workspace Node engine baseline.")
    report_errors+=("${web_package_json_path} engines.node expected ${required_web_engines_node} but got ${web_engines_node_value}")
  fi

  if [[ -z "${web_engines_pnpm_value}" ]]; then
    errors+=("Frontend workspace metadata: expected ${web_package_json_path} engines.pnpm to be ${required_web_engines_pnpm}, but it is missing. Suggested fix: restore the workspace pnpm engine baseline.")
    report_errors+=("${web_package_json_path} engines.pnpm is missing")
  elif [[ "${web_engines_pnpm_value}" != "${required_web_engines_pnpm}" ]]; then
    errors+=("Frontend workspace metadata: expected ${web_package_json_path} engines.pnpm to be ${required_web_engines_pnpm}, got ${web_engines_pnpm_value}. Suggested fix: sync the workspace pnpm engine baseline.")
    report_errors+=("${web_package_json_path} engines.pnpm expected ${required_web_engines_pnpm} but got ${web_engines_pnpm_value}")
  fi
fi

if (( ${#errors[@]} > 0 )); then
  status=1
fi

if [[ -n "${report_path}" ]]; then
  report_ready="false"
  if (( status == 0 )); then
    report_ready="true"
  fi
  report_errors_json="[]"
  if (( ${#report_errors[@]} > 0 )); then
    report_errors_json="$(
      python3 - "${report_errors[@]}" <<'PY'
import json
import sys
print(json.dumps(sys.argv[1:], ensure_ascii=False))
PY
    )"
  fi
  REPORT_PATH="${report_path}" \
  SOAR_ENV_READY="${report_ready}" \
  SOAR_NODE_VERSION="${node_version}" \
  SOAR_PNPM_VERSION="${pnpm_version}" \
  SOAR_JAVA_VERSION="${java_version}" \
  SOAR_MAVEN_VERSION="${maven_version}" \
  SOAR_ROOT_NVMRC_VALUE="${root_nvmrc_value}" \
  SOAR_WEB_NVMRC_VALUE="${web_nvmrc_value}" \
  SOAR_WEB_PACKAGE_MANAGER_VALUE="${web_package_manager_value}" \
  SOAR_WEB_ENGINES_NODE_VALUE="${web_engines_node_value}" \
  SOAR_WEB_ENGINES_PNPM_VALUE="${web_engines_pnpm_value}" \
  SOAR_ROOT_JAVA_VERSION_VALUE="${root_java_version_value}" \
  SOAR_ENV_ERRORS_JSON="${report_errors_json}" \
  python3 - <<'PY'
import json
import os
from pathlib import Path

report_path = Path(os.environ["REPORT_PATH"])
report = {
    "ready": os.environ["SOAR_ENV_READY"] == "true",
    "requirements": {
        "node": "20.19.x",
        "pnpm": "9.x",
        "jdk": "17",
        "maven": "3.9.x",
    },
    "actual": {
        "node": os.environ["SOAR_NODE_VERSION"],
        "pnpm": os.environ["SOAR_PNPM_VERSION"],
        "jdk": os.environ["SOAR_JAVA_VERSION"],
        "maven": os.environ["SOAR_MAVEN_VERSION"],
    },
    "versionFiles": {
        "node": {
            "path": ".nvmrc",
            "value": os.environ.get("SOAR_ROOT_NVMRC_VALUE", ""),
        },
        "frontendNode": {
            "path": "soar-web/.nvmrc",
            "value": os.environ.get("SOAR_WEB_NVMRC_VALUE", ""),
        },
        "jdk": {
            "path": ".java-version",
            "value": os.environ.get("SOAR_ROOT_JAVA_VERSION_VALUE", ""),
        },
    },
    "workspaceMetadata": {
        "frontend": {
            "path": "soar-web/package.json",
            "packageManager": os.environ.get("SOAR_WEB_PACKAGE_MANAGER_VALUE", ""),
            "engines": {
                "node": os.environ.get("SOAR_WEB_ENGINES_NODE_VALUE", ""),
                "pnpm": os.environ.get("SOAR_WEB_ENGINES_PNPM_VALUE", ""),
            },
        },
    },
    "errors": json.loads(os.environ["SOAR_ENV_ERRORS_JSON"]),
}
report_path.parent.mkdir(parents=True, exist_ok=True)
report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(f"Environment report written to {report_path}")
PY
fi

if (( status != 0 )); then
  echo ""
  echo "Environment baseline check failed:"
  for error in "${errors[@]}"; do
    echo "- ${error}" >&2
  done
  exit 1
fi

echo "Environment baseline check passed"
