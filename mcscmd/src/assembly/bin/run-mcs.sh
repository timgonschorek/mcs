#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BASE_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"

BWMC_NATIVE_DIR="${BASE_DIR}/native/bwmc-native"
MCSOPTI_NATIVE_DIR="${BASE_DIR}/native/mcsopti-native"
MCSOPTI_LEGACY_DIR="${BASE_DIR}/native/mcsopti-lib"

find_mcsopti_so_dir() {
  local native_root="$1"
  local native_lib=""

  if [[ ! -d "${native_root}" ]]; then
    return 1
  fi

  native_lib="$(find "${native_root}" -type f -name 'libmcsopti.so*' -print 2>/dev/null | head -n 1 || true)"
  if [[ -z "${native_lib}" ]]; then
    return 1
  fi

  dirname "${native_lib}"
}

MCSOPTI_SO_DIR=""
if MCSOPTI_SO_DIR="$(find_mcsopti_so_dir "${MCSOPTI_NATIVE_DIR}")"; then
  :
elif MCSOPTI_SO_DIR="$(find_mcsopti_so_dir "${MCSOPTI_LEGACY_DIR}")"; then
  :
else
  MCSOPTI_SO_DIR="${MCSOPTI_NATIVE_DIR}"
fi

export LD_LIBRARY_PATH="${BWMC_NATIVE_DIR}:${MCSOPTI_SO_DIR}:${MCSOPTI_NATIVE_DIR}:${MCSOPTI_LEGACY_DIR}:${LD_LIBRARY_PATH:-}"

exec java \
  -Dbwmc.native.dir="${BWMC_NATIVE_DIR}" \
  -Dmcsopti.native.dir="${MCSOPTI_SO_DIR}" \
  -jar "${BASE_DIR}/mcs.jar" \
  "$@"
