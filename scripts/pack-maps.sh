#!/usr/bin/env bash
set -euo pipefail

# Packages your locally downloaded Lobby and PvP Arena maps (.schem/.schematic or .zip)
# together with `wilderness-bound-paper-26.3.zip` (optional) into ONE ready-to-upload zip
# for Altare / Pterodactyl — without uploading third-party maps to GitHub.
#
# Usage:
#   ./scripts/pack-maps.sh --lobby ~/Downloads/insanecraft-hub.zip --pvp ~/Downloads/pvp-arena.schem
#   ./scripts/pack-maps.sh --bundle ~/Downloads/wilderness-bound-paper-26.3.zip \
#     --lobby ~/Downloads/lobby.zip --pvp ~/Downloads/pvp.zip \
#     --out wilderness-bound-with-maps.zip
#
# Options:
#   --bundle <zip>      Base server zip from GitHub Actions (auto-unwraps GitHub's outer artifact zip)
#   --lobby <file>      Lobby .schem/.schematic file OR .zip containing it (or a world folder)
#   --pvp <file>        PvP .schem/.schematic file OR .zip containing it (or a world folder)
#   --world-mode        For a .zip containing a world folder (`region/`), place it directly into
#                       `survival/dimensions/minecraft/{lobby,pvp}/` instead of schematics/
#   --out <zip>         Output zip path (default: wilderness-bound-with-maps.zip)

BUNDLE=""
LOBBY=""
PVP=""
WORLD_MODE=false
OUT="wilderness-bound-with-maps.zip"

usage() {
  sed -n '3,20p' "$0" | sed 's/^# \{0,1\}//'
}

while [[ $# -gt 0 ]]; do
  case "$1" in
    --bundle) BUNDLE="${2:?Missing value for --bundle}"; shift 2 ;;
    --lobby) LOBBY="${2:?Missing value for --lobby}"; shift 2 ;;
    --pvp) PVP="${2:?Missing value for --pvp}"; shift 2 ;;
    --world-mode) WORLD_MODE=true; shift ;;
    --out) OUT="${2:?Missing value for --out}"; shift 2 ;;
    -h|--help) usage; exit 0 ;;
    *) echo "Unknown option: $1" >&2; usage >&2; exit 2 ;;
  esac
done

if [[ -z "$LOBBY" && -z "$PVP" ]]; then
  echo "Error: provide at least --lobby or --pvp." >&2
  usage >&2
  exit 2
fi

for cmd in zip unzip; do
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "Error: '$cmd' is required." >&2
    exit 1
  fi
done

WORK="$(mktemp -d)"
STAGE="${WORK}/stage"
mkdir -p "${STAGE}/plugins/WorldEdit/schematics"
trap 'rm -rf "$WORK"' EXIT

if [[ -n "$BUNDLE" ]]; then
  [[ -f "$BUNDLE" ]] || { echo "Error: bundle not found: $BUNDLE" >&2; exit 1; }
  echo "==> Unpacking base bundle: $BUNDLE"
  B_TMP="${WORK}/bundle"
  mkdir -p "$B_TMP"
  unzip -q "$BUNDLE" -d "$B_TMP"
  if [[ -f "${B_TMP}/wilderness-bound-paper-26.3.zip" ]]; then
    echo "    (Detected outer GitHub Actions artifact zip — unwrapping inner zip)"
    unzip -q -o "${B_TMP}/wilderness-bound-paper-26.3.zip" -d "$STAGE"
  else
    cp -a "${B_TMP}/." "$STAGE/"
  fi
fi

add_map() {
  local role="$1" src="$2"
  [[ -z "$src" ]] && return 0
  [[ -e "$src" ]] || { echo "Error: ${role} map not found: $src" >&2; exit 1; }

  echo "==> Processing ${role} map: $src"
  case "${src,,}" in
    *.schem|*.schematic)
      local ext="${src##*.}"
      cp -f "$src" "${STAGE}/plugins/WorldEdit/schematics/${role}.${ext,,}"
      echo "    [ok] plugins/WorldEdit/schematics/${role}.${ext,,}"
      ;;
    *.zip)
      local m_tmp="${WORK}/map_${role}"
      mkdir -p "$m_tmp"
      unzip -q "$src" -d "$m_tmp"
      # Look for schematic first (unless --world-mode requested)
      local schem=""
      if [[ "$WORLD_MODE" == false ]]; then
        schem="$(find "$m_tmp" -type f \( -iname '*.schem' -o -iname '*.schematic' \) ! -path '*/__MACOSX/*' | head -n 1 || true)"
      fi
      if [[ -n "$schem" ]]; then
        local ext="${schem##*.}"
        cp -f "$schem" "${STAGE}/plugins/WorldEdit/schematics/${role}.${ext,,}"
        echo "    [ok] extracted $(basename "$schem") -> plugins/WorldEdit/schematics/${role}.${ext,,}"
        return 0
      fi
      # Fall back to world folder (contains `region/`)
      local region_dir
      region_dir="$(find "$m_tmp" -type d -name 'region' ! -path '*/__MACOSX/*' | head -n 1 || true)"
      if [[ -n "$region_dir" ]]; then
        local world_root dim_dst
        world_root="$(dirname "$region_dir")"
        dim_dst="${STAGE}/survival/dimensions/minecraft/${role}"
        mkdir -p "$dim_dst"
        for sub in region entities poi; do
          if [[ -d "${world_root}/${sub}" ]]; then
            rm -rf "${dim_dst}/${sub}"
            cp -a "${world_root}/${sub}" "${dim_dst}/${sub}"
          fi
        done
        echo "    [ok] extracted world data -> survival/dimensions/minecraft/${role}/{region,entities,poi}"
        return 0
      fi
      echo "Error: no .schem/.schematic file or region/ world folder found inside $src" >&2
      exit 1
      ;;
    *)
      if [[ -d "$src/region" ]]; then
        local dim_dst="${STAGE}/survival/dimensions/minecraft/${role}"
        mkdir -p "$dim_dst"
        for sub in region entities poi; do
          [[ -d "${src}/${sub}" ]] && cp -a "${src}/${sub}" "${dim_dst}/${sub}"
        done
        echo "    [ok] copied world folder -> survival/dimensions/minecraft/${role}/"
      else
        echo "Error: unsupported ${role} input: $src (expected .schem, .schematic, .zip, or world folder)" >&2
        exit 1
      fi
      ;;
  esac
}

add_map "lobby" "$LOBBY"
add_map "pvp" "$PVP"

OUT_ABS="$(cd "$(dirname "$OUT")" && pwd)/$(basename "$OUT")"
rm -f "$OUT_ABS"
echo "==> Creating $OUT_ABS"
(cd "$STAGE" && zip -r -q "$OUT_ABS" .)
echo "Done! Saved $OUT_ABS ($(du -h "$OUT_ABS" | awk '{print $1}'))"
echo "Upload this zip to Altare -> Files (or SFTP) and click Unarchive, then follow scripts/paste-maps-commands.txt."
