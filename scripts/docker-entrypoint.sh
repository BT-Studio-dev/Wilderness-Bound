#!/usr/bin/env bash
set -euo pipefail

TEMPLATE_DIR="/opt/wilderness-bound"
DATA_DIR="${DATA_DIR:-/data}"

mkdir -p "${DATA_DIR}/plugins" "${DATA_DIR}/config" "${DATA_DIR}/scripts"

# Always refresh server.jar, managed plugin JARs, scripts, and start.sh from the image
# while preserving existing config files, worlds, Floodgate key.pem, and player data.
cp -f "${TEMPLATE_DIR}/server.jar" "${DATA_DIR}/server.jar"
cp -f "${TEMPLATE_DIR}/start.sh" "${DATA_DIR}/start.sh"
cp -f "${TEMPLATE_DIR}/plugins.json" "${DATA_DIR}/plugins.json"
cp -f "${TEMPLATE_DIR}/plugins/"*.jar "${DATA_DIR}/plugins/"
cp -f "${TEMPLATE_DIR}/scripts/"* "${DATA_DIR}/scripts/"
chmod +x "${DATA_DIR}/start.sh" "${DATA_DIR}/scripts/"*.sh

copy_if_missing() {
  local src="$1" dst="$2"
  if [[ -d "$src" ]]; then
    mkdir -p "$dst"
    local item
    for item in "$src"/*; do
      [[ -e "$item" ]] || continue
      copy_if_missing "$item" "${dst}/$(basename "$item")"
    done
  elif [[ ! -e "$dst" ]]; then
    cp -p "$src" "$dst"
  fi
}

for f in eula.txt server.properties bukkit.yml spigot.yml commands.yml; do
  copy_if_missing "${TEMPLATE_DIR}/${f}" "${DATA_DIR}/${f}"
done
copy_if_missing "${TEMPLATE_DIR}/config" "${DATA_DIR}/config"

for entry in "${TEMPLATE_DIR}/plugins/"*; do
  [[ -d "$entry" ]] || continue
  copy_if_missing "$entry" "${DATA_DIR}/plugins/$(basename "$entry")"
done

if [[ "${EULA:-}" =~ ^[Tt][Rr][Uu][Ee]$ ]]; then
  printf 'eula=true\n' > "${DATA_DIR}/eula.txt"
fi

if [[ "${BEDROCK_PORT:-}" =~ ^[0-9]+$ && -f "${DATA_DIR}/plugins/Geyser-Spigot/config.yml" ]]; then
  awk -v p="$BEDROCK_PORT" '
    /^bedrock:/ { in_bedrock=1 }
    in_bedrock && /^[^[:space:]#]/ && !/^bedrock:/ { in_bedrock=0 }
    in_bedrock && !done && /^[[:space:]]*port:[[:space:]]*[0-9]+/ {
      sub(/[0-9]+/, p); done=1
    }
    { print }
  ' "${DATA_DIR}/plugins/Geyser-Spigot/config.yml" > "${DATA_DIR}/plugins/Geyser-Spigot/config.yml.tmp"
  mv -f "${DATA_DIR}/plugins/Geyser-Spigot/config.yml.tmp" "${DATA_DIR}/plugins/Geyser-Spigot/config.yml"
fi

cd "$DATA_DIR"
exec "${DATA_DIR}/start.sh"
