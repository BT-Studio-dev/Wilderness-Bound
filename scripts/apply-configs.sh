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

# Copy any WorldEdit schematics (.schem / .schematic) from ./schematics/ -> ./plugins/WorldEdit/schematics/
if [ -d "schematics" ]; then
  mkdir -p "plugins/WorldEdit/schematics"
  for f in schematics/*; do
    base="$(basename "$f")"
    if [[ "$base" == *.schem || "$base" == *.schematic ]]; then
      cp "$f" "plugins/WorldEdit/schematics/${base}"
      echo "  [OK] schematic -> plugins/WorldEdit/schematics/${base}"
    elif [[ "$base" == *.scheme ]]; then
      fixed="${base%.scheme}.schem"
      cp "$f" "plugins/WorldEdit/schematics/${fixed}"
      echo "  [OK] schematic (renamed .scheme -> .schem) -> plugins/WorldEdit/schematics/${fixed}"
    fi
  done
fi

echo "[Wilderness Bound] All Wilderness Bound plugin configs deployed!"
