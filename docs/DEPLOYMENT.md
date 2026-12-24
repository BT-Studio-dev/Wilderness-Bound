# 🚀 Deployment Guide — Wilderness Bound (Paper 26.3)

Minecraft **Paper 26.3** requires **Java 25**! Below are the 3 easiest ways to deploy **Wilderness Bound**.

---

## Option 1: Linux VPS (Ubuntu / Debian + systemd) — *Recommended*

1. **Install Java 25 & tools:**
   ```bash
   sudo apt update && sudo apt install -y curl jq git unzip
   # Install Eclipse Temurin 25 (Adoptium) — see https://adoptium.net/temurin/releases/?version=25
   java -version   # Should show 25.x
   ```
2. **Clone & run the automated installer:**
   ```bash
   git clone https://github.com/BT-Studio-dev/Wilderness-Bound.git /opt/minecraft/wilderness-bound
   cd /opt/minecraft/wilderness-bound
   chmod +x start.sh scripts/*.sh
   ./scripts/setup-server.sh --with-custom-plugin
   ```
3. **Configure `server.properties`:**
   - Change `rcon.password=CHANGE_ME_WILDERNESS_RCON` to a strong secret password.
   - Upload `resource-pack/wilderness-bound-ranks.zip` to an HTTPS host and paste the URL + SHA-1 (`resource-pack/sha1.txt`).
4. **Start & run post-boot setup:**
   ```bash
   ./start.sh
   # Once booted, in a second terminal:
   ./scripts/post-boot-setup.sh
   ```
5. **(Optional) Run 24/7 with systemd:**
   ```bash
   sudo cp wilderness-bound.service /etc/systemd/system/
   # Edit User= and WorkingDirectory= if needed
   sudo systemctl daemon-reload
   sudo systemctl enable --now wilderness-bound
   ```

---

## Option 2: Docker Compose (Fastest Clean Container)

1. Ensure Docker + Docker Compose are installed.
2. Clone this repo, edit `RCON_PASSWORD` in `docker-compose.yml` (and `server.properties`).
3. Start the server:
   ```bash
   docker compose up -d
   docker logs -f wilderness-bound-paper263
   ```
4. Accept EULA in `eula.txt` (already set to `true` for quick setup; review https://aka.ms/MinecraftEULA).

---

## Option 3: Local Windows PC (Java 25)

1. Install **Eclipse Temurin 25 (JDK / JRE)** on Windows.
2. Double-check Java version in PowerShell: `java -version` (must show `25`).
3. Run our PowerShell plugin downloader & copy configs:
   ```powershell
   powershell -ExecutionPolicy Bypass -File scripts\download-plugins.ps1
   xcopy /E /I configs\* plugins\
   ```
4. Download **Paper 26.3** from https://papermc.io/downloads/paper and save it in the server root as `paper.jar`.
5. Double-click `start.bat`! Once online, paste `scripts\setup-luckperms-commands.txt`, `scripts\setup-lobby-commands.txt`, and `scripts\setup-npcs-commands.txt` into the server console.

---

## Firewall Ports to Open

| Port | Protocol | Purpose |
|---|---|---|
| `25565` | TCP & UDP | Minecraft Java Edition Players |
| `25575` | Localhost ONLY (`127.0.0.1`) | Local RCON for `post-boot-setup.sh` (DO NOT expose publicly!) |
| `22` | TCP | SSH administration (Linux VPS) |
