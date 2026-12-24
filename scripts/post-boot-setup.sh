#!/usr/bin/env bash
# ==========================================================
#  Wilderness Bound — Automated Post-Boot Setup via RCON
#  Run this AFTER applying configs & starting Paper 26.3!
#  Automatically configures:
#   1. PlaceholderAPI eCloud expansions (Vault, LuckPerms, Statistic, Server, LocalTime, Player)
#   2. LuckPerms Ranks + Rank Icons + LPC 3.7.2 Colors + TAB 6.3.0 Sorting
#   3. WorldGuard Lobby Protection & Survival Warps
#   4. FancyNpcs 2.13.0 Lobby NPCs (Survival, Shopkeeper, Tags, Guide)
#   5. Reloads ALL plugins cleanly!
# ==========================================================
set -euo pipefail
cd "$(dirname "$0")/.."

RCON_HOST="${RCON_HOST:-127.0.0.1}"
RCON_PORT="${RCON_PORT:-25575}"
RCON_PASS="${RCON_PASS:-CHANGE_ME_WILDERNESS_RCON}"

send_rcon() {
  local cmd="$1"
  if command -v mcrcon >/dev/null 2>&1; then
    mcrcon -H "${RCON_HOST}" -P "${RCON_PORT}" -p "${RCON_PASS}" "${cmd}" >/dev/null 2>&1 || true
  elif command -v python3 >/dev/null 2>&1; then
    python3 - "${RCON_HOST}" "${RCON_PORT}" "${RCON_PASS}" "${cmd}" <<'PY' || true
import socket, struct, sys
host, port, pwd, cmd = sys.argv[1], int(sys.argv[2]), sys.argv[3], sys.argv[4]
def pkt(req_id, ptype, payload):
    data = struct.pack('<ii', req_id, ptype) + payload.encode('utf-8') + b'\x00\x00'
    return struct.pack('<i', len(data)) + data
with socket.create_connection((host, port), timeout=3) as s:
    s.sendall(pkt(1, 3, pwd))
    s.recv(4096)
    s.sendall(pkt(2, 2, cmd))
    s.recv(4096)
PY
  else
    echo "  [SKIP] Install 'mcrcon' to auto-send RCON commands: ${cmd}"
  fi
}

echo "[Wilderness Bound] Running Post-Boot Setup via RCON (${RCON_HOST}:${RCON_PORT})..."

echo "  -> Installing PlaceholderAPI 2.12.3 eCloud expansions (Videos 1, 2, 3, 4)..."
for exp in Vault LuckPerms Statistic Server LocalTime Player; do
  send_rcon "papi ecloud download ${exp}"
done
send_rcon "papi reload"

echo "  -> Applying LuckPerms 5.5.98 Ranks, Rank Icons, LPC Colors & TAB Sorting..."
while IFS= read -r line || [ -n "$line" ]; do
  [[ -z "$line" || "$line" =~ ^# ]] && continue
  send_rcon "$line"
done < scripts/setup-luckperms-commands.txt

echo "  -> Applying Lobby World & WorldGuard 7.0.22 protections..."
while IFS= read -r line || [ -n "$line" ]; do
  [[ -z "$line" || "$line" =~ ^# ]] && continue
  send_rcon "$line"
done < scripts/setup-lobby-commands.txt

echo "  -> Spawning Wilderness Bound Lobby NPCs (FancyNpcs 2.13.0)..."
while IFS= read -r line || [ -n "$line" ]; do
  [[ -z "$line" || "$line" =~ ^# ]] && continue
  send_rcon "$line"
done < scripts/setup-npcs-commands.txt

echo "  -> Reloading ALL Wilderness Bound plugins..."
send_rcon "lpc reload"
send_rcon "tab reload"
send_rcon "tags reload"
send_rcon "dm reload"
send_rcon "esgreload"
send_rcon "hls reload"
send_rcon "grim reload"
send_rcon "libertybans reload"
send_rcon "wb reload"

echo "[Wilderness Bound] Post-Boot Setup Complete! Join your server and type /op YourName."
