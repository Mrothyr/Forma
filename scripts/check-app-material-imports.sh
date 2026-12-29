#!/usr/bin/env bash
# Fails if an app module imports Material 3 directly.
#
# Apps use the Forma components and types only (goal: complete abstraction from Material). The check
# covers the app modules listed in APP_MODULES; the library modules are allowed to use Material.
#
# Usage:   bash scripts/check-app-material-imports.sh
# Requires: bash, grep
set -euo pipefail

readonly APP_MODULES=(sample)
readonly MATERIAL_IMPORT='^import androidx\.compose\.material3\.'

main() {
    local repo_root violations=0 module matches
    repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

    for module in "${APP_MODULES[@]}"; do
        if [[ ! -d "${repo_root}/${module}/src" ]]; then
            echo "error: app module '${module}' not found under ${repo_root}" >&2
            return 2
        fi
        matches="$(grep -rnE --include='*.kt' "${MATERIAL_IMPORT}" "${repo_root}/${module}/src" || true)"
        if [[ -n "${matches}" ]]; then
            echo "Direct Material 3 imports in app module '${module}':" >&2
            echo "${matches}" >&2
            violations=1
        fi
    done

    if [[ "${violations}" -ne 0 ]]; then
        echo "Use the Forma components and types instead (see API-KONSISTENZ.md)." >&2
        return 1
    fi
    echo "OK: no direct Material 3 imports in: ${APP_MODULES[*]}"
}

main "$@"
