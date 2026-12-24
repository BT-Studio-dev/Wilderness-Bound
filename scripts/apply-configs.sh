#!/usr/bin/env bash
# ==========================================================
#  Wilderness Bound — Deploy Pre-Built Plugin Configs
#  Usage:
#    ./scripts/apply-configs.sh             (overwrite configs with Wilderness Bound presets)
#    ./scripts/apply-configs.sh --if-missing (only deploy configs that don't exist yet)
# ==========================================================
set -euo pipefail
cd "$(dirname "$0")/.."

MODE="${1:-}"
mkdir -p plugins

echo "[Wilderness Bound] Applying plugin configs from ./configs/ -> ./plugins/ ..."

for dir in configs/*/; do
  plugin_name="$(basename "$dir")"
  target="plugins/${plugin_name}"
  mkdir -p "${target}"
  if [ "${MODE}" = "--if-missing" ]; then
    # Copy individual files only when missing so user edits are preserved on restart
    (cd "${dir}" && find . -type f) | while read -r rel; do
      rel="${rel#./}"
      dest="${target}/${rel}"
      if [ ! -f "${dest}" ]; then
        mkdir -p "$(dirname "${dest}")"
        cp "${dir}${rel}" "${dest}"
      fi
    done
    echo "  [OK] ${plugin_name} (checked missing configs)"
  else
    cp -r "${dir}." "${target}/"
    echo "  [OK] ${plugin_name} -> ${target}/"
  fi
done

echo "[Wilderness Bound] All Wilderness Bound plugin configs deployed!"
