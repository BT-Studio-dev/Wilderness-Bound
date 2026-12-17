#!/usr/bin/env bash
set -euo pipefail

# Sends scripts/world-setup-commands.txt (or a custom command file) to a running
# server over Source RCON using Python 3 stdlib (no external packages required).
#
# Usage:
#   RCON_PASSWORD=secret ./scripts/apply-world-setup.sh
#   ./scripts/apply-world-setup.sh scripts/world-setup-commands.txt

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "${SCRIPT_DIR}/.." && pwd)"
CMD_FILE="${1:-${SCRIPT_DIR}/world-setup-commands.txt}"
PROPS="${ROOT_DIR}/server.properties"

if ! command -v python3 >/dev/null 2>&1; then
  echo "Error: python3 is required." >&2
  exit 1
fi

if [[ ! -f "$CMD_FILE" ]]; then
  echo "Error: command file not found: $CMD_FILE" >&2
  exit 1
fi

read_prop() {
  local key="$1" default="$2"
  if [[ -f "$PROPS" ]]; then
    local val
    val="$(grep -E "^${key}=" "$PROPS" | tail -n 1 | cut -d= -f2- | tr -d '\r' || true)"
    [[ -n "$val" ]] && { echo "$val"; return; }
  fi
  echo "$default"
}

RCON_HOST="${RCON_HOST:-127.0.0.1}"
RCON_PORT="${RCON_PORT:-$(read_prop rcon.port 25575)}"
RCON_PASSWORD="${RCON_PASSWORD:-$(read_prop rcon.password '')}"
COMMAND_DELAY="${COMMAND_DELAY:-0.35}"
CREATE_DELAY="${CREATE_DELAY:-4.0}"

if [[ -z "$RCON_PASSWORD" ]]; then
  echo "Error: RCON password is empty. Enable enable-rcon=true and set rcon.password in server.properties, or pass RCON_PASSWORD." >&2
  exit 1
fi

python3 - "$RCON_HOST" "$RCON_PORT" "$RCON_PASSWORD" "$CMD_FILE" "$COMMAND_DELAY" "$CREATE_DELAY" <<'PY'
import socket
import struct
import sys
import time

host, port_s, password, cmd_file, delay_s, create_delay_s = sys.argv[1:7]
port = int(port_s)
delay = float(delay_s)
create_delay = float(create_delay_s)

def send_packet(sock, req_id, ptype, payload):
    data = payload.encode("utf-8") + b"\x00\x00"
    pkt = struct.pack("<iii", 8 + len(data), req_id, ptype) + data
    sock.sendall(pkt)

def recv_exact(sock, n):
    buf = bytearray()
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk:
            raise EOFError("RCON connection closed unexpectedly")
        buf.extend(chunk)
    return bytes(buf)

def recv_packet(sock):
    (length,) = struct.unpack("<i", recv_exact(sock, 4))
    body = recv_exact(sock, length)
    req_id, ptype = struct.unpack("<ii", body[:8])
    return req_id, ptype, body[8:-2].decode("utf-8", errors="replace")

with open(cmd_file, "r", encoding="utf-8") as f:
    commands = [line.strip() for line in f if line.strip() and not line.strip().startswith("#")]

with socket.create_connection((host, port), timeout=15) as sock:
    send_packet(sock, 1, 3, password)
    req_id, _, _ = recv_packet(sock)
    if req_id == -1:
        sys.exit("Error: RCON authentication failed.")

    for i, cmd in enumerate(commands, start=2):
        print(f"> {cmd}")
        send_packet(sock, i, 2, cmd)
        _, _, resp = recv_packet(sock)
        if resp.strip():
            print(f"  {resp.strip()}")
        time.sleep(create_delay if cmd.startswith("mv create ") else delay)

print(f"\nSent {len(commands)} commands successfully.")
PY
