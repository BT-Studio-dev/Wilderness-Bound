#!/usr/bin/env bash
set -euo pipefail

# Disk-aware backup script for Wilderness-Bound (designed for 15 GB disk limits).
# Stop the server (or run `save-off` + `save-all flush` before and `save-on` after)
# before running this script to ensure consistent world saves.
#
# On Paper 26.1+, ALL dimensions (survival, nether, end, lobby, pvp) live inside `survival/`.
# Tip: If using CoreProtect, periodically run `co purge t:30d` to keep its database within 15 GB.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
BACKUP_DIR="${BACKUP_DIR:-${ROOT_DIR}/backups}"
KEEP_COUNT="${KEEP_COUNT:-2}"
MIN_FREE_MB="${MIN_FREE_MB:-2048}"

mkdir -p "$BACKUP_DIR"

free_mb="$(df -Pm "$BACKUP_DIR" | awk 'NR==2 {print $4}')"
if (( free_mb < MIN_FREE_MB )); then
  echo "Error: only ${free_mb} MB free on disk (minimum required: ${MIN_FREE_MB} MB)." >&2
  echo "Delete old backups or logs before backing up to avoid filling the 15 GB disk." >&2
  exit 1
fi

timestamp="$(date -u +%Y%m%d-%H%M%S)"
archive="${BACKUP_DIR}/wilderness-bound-${timestamp}.tar.gz"

items=()
for path in survival config plugins server.properties bukkit.yml spigot.yml commands.yml ops.json whitelist.json; do
  [[ -e "${ROOT_DIR}/${path}" ]] && items+=("$path")
done

if [[ ${#items[@]} -eq 0 ]]; then
  echo "Error: nothing to back up in ${ROOT_DIR}." >&2
  exit 1
fi

echo "Creating ${archive} (${free_mb} MB free)..."
tar -C "$ROOT_DIR" -czf "$archive" \
  --exclude='plugins/*.jar' \
  --exclude='plugins/update' \
  --exclude='plugins/spark' \
  --exclude='plugins/bStats' \
  --exclude='plugins/FancyAnalytics' \
  --exclude='plugins/faststats' \
  --exclude='plugins/Geyser-Spigot/cache' \
  --exclude='plugins/SkinsRestorer/cache' \
  --exclude='plugins/SkinsRestorer/skins' \
  --exclude='plugins/LuckPerms/libs' \
  --exclude='plugins/LuckPerms/yaml-storage/actions.log' \
  --exclude='plugins/GrimAC/logs' \
  --exclude='plugins/GrimAC/grimac.db*' \
  --exclude='plugins/AntiRedstoneClock-Remastered/debug-logs' \
  --exclude='plugins/CoreProtect/*.log' \
  --exclude='plugins/QuickShop-Hikari/logs' \
  --exclude='plugins/QuickShop-Hikari/cache' \
  --exclude='plugins/QuickShop-Hikari/qs.log*' \
  --exclude='plugins/EconomyShopGUI/logs' \
  --exclude='plugins/DiscordSRV/debug*' \
  --exclude='plugins/LibertyBans/logs' \
  --exclude='plugins/FancyNpcs/logs' \
  --exclude='*/session.lock' \
  "${items[@]}"

echo "Backup created: ${archive} ($(du -h "$archive" | awk '{print $1}'))"

# Prune older backups, keeping the newest KEEP_COUNT archives.
mapfile -t old_backups < <(ls -1t "${BACKUP_DIR}"/wilderness-bound-*.tar.gz 2>/dev/null | tail -n +"$((KEEP_COUNT + 1))")
if [[ ${#old_backups[@]} -gt 0 ]]; then
  echo "Pruning ${#old_backups[@]} older backup(s)..."
  rm -f "${old_backups[@]}"
fi
