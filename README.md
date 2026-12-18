# Wilderness-Bound — Paper 26.3 (Java + Bedrock)

Ready-to-deploy **Paper 26.3** Minecraft server configuration with **Java + Bedrock crossplay** (GeyserMC + Floodgate + ViaVersion) and three isolated worlds (**Survival**, **PvP**, **Lobby**), tuned for:

| Resource | Target Plan | Server Tuning |
| --- | --- | --- |
| **CPU** | **125%** (1.25 vCPU) | `io-threads: 1`, `worker-threads: 1`, `netty-threads: 2`, `simulation-distance=3`, `player-max-chunk-generate-rate: 12`, `ALTERNATE_CURRENT` redstone + `AntiRedstoneClock-Remastered`, tight mob/activation/despawn limits |
| **RAM** | **4 GB** (4096 MB) | `-Xms3072M -Xmx3072M` (~1 GB headroom for metaspace, Netty, Geyser & OS/OOM safety), Java 25 `-XX:+UseCompactObjectHeaders`, `view-distance=5`, `delay-chunk-unloads-by: 3s`, `region-file-cache-size: 128` |
| **Disk** | **15 GB** | `region-file-compression=deflate`, void `lobby` & `pvp` (VoidGen), bounded worlds (~4–7.5 GB live total, leaving ~7.5–11 GB headroom for backups & logs) |
| **Java** | **Java 25 (LTS)** | Required by Paper 26.3 (`ghcr.io/pterodactyl/yolks:java_25` or Eclipse Temurin 25) |
| **Players** | Up to **20** | Comfortably fits 4 GB RAM & 1.25 vCPU with Geyser active (for ≤10 players you may raise `view-distance=7`, `simulation-distance=5`) |

> **New to this server?** Open **[`GUIDE.md`](GUIDE.md)** for the complete all-in-one notebook (step-by-step setup, how to check everything works, every command, all 8 roles, all 32 plugins, every file, and quick fixes).

> **Why are `.jar` files not committed to Git?**
> Server and plugin binaries (`server.jar`, `plugins/*.jar`) are kept out of Git and fetched directly from official upstream APIs (PaperMC Fill v3, GeyserMC v2, GitHub Releases, Modrinth, LuckPerms, EssentialsX CI) with checksum verification via `scripts/install.sh` / `scripts/install.ps1`, Docker, or the one-click **Build server bundle** GitHub Action.

---

## 1. Quick Start

### Option A — Pterodactyl / Game Panel (Recommended)

1. **Build a ready-to-upload zip** (no terminal needed):
   - Open the **Actions** tab in GitHub → **Build server bundle** → latest green run (or click **Run workflow**).
   - Download the split single-`.zip` artifacts (each **< 100 MiB**): extract `2-server-and-configs.zip` into `/` and `3-plugins-part1.zip`..`5-plugins-part3.zip` inside `/plugins/` *(for config-only updates on an existing server, download only `1-configs-only.zip` and overwrite via SFTP)*.
   - *(Alternatively, run `./scripts/install.sh` on a PC/VPS and upload the resulting folder via SFTP.)*
2. **Select Java 25**:
   - Under **Startup → Docker Image**, choose **Java 25** (`ghcr.io/pterodactyl/yolks:java_25`).
3. **Set Startup Command** (4 GB plan — leaves ~1 GB headroom to avoid OOM kills; remove `-XX:+AlwaysPreTouch` on strict containers):
   ```text
   java -Xms3072M -Xmx3072M -XX:+UseCompactObjectHeaders -XX:+DisableExplicitGC -XX:+PerfDisableSharedMem -XX:+UnlockExperimentalVMOptions -XX:+UseG1GC -XX:G1HeapRegionSize=8M -XX:G1MaxNewSizePercent=40 -XX:G1MixedGCCountTarget=4 -XX:G1MixedGCLiveThresholdPercent=90 -XX:G1NewSizePercent=30 -XX:G1RSetUpdatingPauseTimePercent=5 -XX:G1ReservePercent=20 -XX:InitiatingHeapOccupancyPercent=15 -XX:MaxTenuringThreshold=1 -XX:SurvivorRatio=32 -Dusing.aikars.flags=https://mcflags.emc.gs -Daikars.new.flags=true -Dpaper.playerconnection.keepalive=60 -Dterminal.jline=false -Dterminal.ansi=true -jar {{SERVER_JARFILE}} --nogui
   ```
   *(If your panel locks the heap to `-Xmx{{SERVER_MEMORY}}M` with 4096 MB and you see OOM kills, drop to `2560M–3072M` or keep optional plugins disabled.)*
4. **Create a Bedrock port (NetherNet — TCP + UDP)**:
   - Bedrock 26.60+ uses **NetherNet** (RakNet-only mode was removed in Geyser). The Bedrock port needs **both TCP (signaling) and UDP (game traffic)** and **cannot** share the Java port (`25565`).
   - In your panel's **Network** tab, click **Create Allocation** and note the assigned port.
   - Open `plugins/Geyser-Spigot/config.yml`, set `bedrock.port` to that allocation, and keep `clone-remote-port: false` and `transport: nethernet`.
5. **Accept the EULA**:
   - Read [Mojang's EULA](https://aka.ms/MinecraftEULA) and change `eula=false` to `eula=true` in `eula.txt`.
6. **Start the server** and proceed to [First-Boot World Setup](#2-first-boot-world-setup).

### Option B — Linux / VPS

Requirements: **Java 25**, `curl`, `jq`.

```bash
chmod +x start.sh scripts/*.sh
./scripts/install.sh              # Add --with-optional for ChunkyBorder
nano eula.txt                     # Set eula=true
./start.sh
```

Open firewall ports:
- `25565/tcp` — Java Edition
- `19132/tcp` — Bedrock Edition (NetherNet signaling)
- `19132/udp` — Bedrock Edition (NetherNet game traffic)

### Option C — Windows

Requirements: **Java 25** (e.g., Eclipse Temurin 25).

```powershell
powershell -ExecutionPolicy Bypass -File scripts\install.ps1
# Edit eula.txt -> eula=true
.\start.bat
```

### Option D — Docker Compose

Edit `docker-compose.yml` to set `EULA: 'true'` after reading Mojang's EULA, then:

```bash
docker compose up -d --build
docker attach wilderness-bound    # Detach safely with Ctrl+P, Ctrl+Q
```

---

## 2. First-Boot World Setup

On the first boot, Paper 26.3 generates `survival` (along with `survival_nether` and `survival_the_end`). On Paper 26.1+, **all dimensions live inside `survival/dimensions/minecraft/`** (not separate top-level folders).

Once the console prints `Done (...)! For help, type "help"`:

1. Paste the non-comment lines from **`scripts/world-setup-commands.txt`** into the server console (or enable RCON temporarily and run `RCON_PASSWORD=... ./scripts/apply-world-setup.sh`).
   This creates and configures:
   - **`lobby`** — `VoidGen` void world with a starter 9×9 stone-brick platform at `(0, 64, 0)`, adventure mode, peaceful, locked noon/clear weather, no mobs/PvP/hunger/damage, `500×500` border, set as first-join & login destination.
   - **`pvp`** — `VoidGen` void world with a starter 9×9 stone-brick platform at `(0, 64, 0)` (ready for your custom PvP Arena `.schem`), survival mode, locked noon/clear weather, `random_tick_speed 0`, no mobs/explosions/fire, `600×600` border, instant respawn, and a protected `spawn` safezone (`-6,-64,-6` to `6,320,6`).
   - **`survival`** (+ Nether & End) — Normal survival with `50%` player sleep, `8000×8000` overworld border, `2000×2000` Nether border, `4000×4000` End border.
2. **Optional — Pre-generate chunks** (strongly recommended on 125% CPU while the server is empty):
   - Follow **`scripts/pregen-commands.txt`** (one world at a time).
3. **Optional — Protect Survival spawn**:
   - In-game as an OP in `survival`, stand at your spawn, select corners with `//wand`, then run:
     ```text
     //expand vert
     /rg define spawn
     /rg flag spawn pvp deny
     /rg flag spawn invincible allow
     /rg flag spawn mob-spawning deny
     /rg flag spawn tnt deny
     /rg flag spawn creeper-explosion deny
     ```
4. **Optional — Build Lobby portals**:
   - With `Multiverse-Portals`, select a portal frame with `//wand` and run `/mvp create to_survival w:survival` (and `/mvp create to_pvp w:pvp`).
5. **Custom Lobby & PvP Maps** *(pre-tuned for InsaneCraft Lobby/Hub #20 by iTzMyGreeN [CC BY-NC-ND 4.0] and PG21's 300×300 PvP Arena)*:
   - Third-party maps are not committed to Git. Download them directly from their creators, then either upload `.schem` files to `plugins/WorldEdit/schematics/` as `lobby.schem` and `pvp.schem`, **or** bundle them with your GitHub Actions zip locally into one zip using:
     ```bash
     # Linux / macOS:
     ./scripts/pack-maps.sh --bundle wilderness-bound-paper-26.3.zip --lobby lobby.zip --pvp pvp.schem
     # Windows PowerShell:
     powershell -ExecutionPolicy Bypass -File scripts\pack-maps.ps1 -Bundle wilderness-bound-paper-26.3.zip -Lobby lobby.zip -Pvp pvp.schem
     ```
   - Then follow **`scripts/paste-maps-commands.txt`** in-game (add `--world-mode` / `-WorldMode` if you prefer extracting a world folder directly into `survival/dimensions/minecraft/{lobby,pvp}/`).

---

## 3. World Isolation & Disk Budget

- **Inventories (`Multiverse-Inventories`)**:
  - `survival`, `survival_nether`, and `survival_the_end` share everything (vanilla behavior).
  - `lobby` and `pvp` are **completely isolated** (separate inventory, armor, ender chest, XP, health, hunger, potion effects).
  - `enable-bypass-permissions` is `false` so admins do not accidentally carry items between worlds.
- **Estimated disk usage (15 GB limit)**:

| Component | Border | Est. Size |
| --- | --- | --- |
| Paper 26.3 + libraries + plugins | — | 0.5 – 0.8 GB |
| `survival` (overworld) | 8000 × 8000 (r=4000) | 2.0 – 4.5 GB |
| `survival_nether` | 2000 × 2000 (r=1000) | 0.4 – 0.9 GB |
| `survival_the_end` | 4000 × 4000 (r=2000) | 0.4 – 0.8 GB |
| `lobby` (VoidGen) | 500 × 500 (r=250) | 0.01 – 0.05 GB |
| `pvp` (superflat) | 600 × 600 (r=300) | 0.02 – 0.08 GB |
| Logs, databases & caches | — | 0.2 – 0.5 GB |
| **Total live usage** | — | **~3.5 – 7.6 GB** |

---

## 4. Plugins Included

All plugins are defined in **`plugins.json`** (32 core + 1 optional; **spark** is built into Paper 26.3):

- **Crossplay**: `Geyser-Spigot`, `Floodgate-Spigot`, `ViaVersion` *(newer Java clients)*, `ViaBackwards` *(older Java clients)*
- **Offline Auth & Skins**: `AuthMeReloaded` *(Paper build — `/register` & `/login` with BCrypt, SQLite, 15m same-IP session)*, `SkinsRestorer` *(restores offline skins, `/skin` & `/skins`, native Floodgate hook)*
- **Anti-Cheat, Moderation & Command Hiding**: `GrimAC` *(async movement/combat anti-cheat, auto-exempts Bedrock/Floodgate, tuned for high-ping tolerance)*, `LibertyBans` *(UUID/IP bans, mutes, warns, history, alt detection; `MIXED` UUID resolution for offline-mode + Floodgate)*, `CoreProtect` *(block/chest inspect & rollback; run `/co purge t:30d` periodically)*, `AntiRedstoneClock-Remastered` *(stops laggy redstone/observer/piston/comparator/hopper clocks in survival)*, `CommandWhitelist` *(hides & blocks admin/plugin commands and tab-completion from members)*
- **Worlds**: `Multiverse-Core` 5, `Multiverse-Inventories` 5, `Multiverse-Portals` 5, `VoidGen`
- **Permissions & APIs**: `LuckPerms` (YAML storage), `VaultUnlocked`, `PlaceholderAPI`
- **Protection**: `WorldEdit`, `WorldGuard`, `GriefPrevention` *(enabled only in `survival`)*
- **Economy**: `EconomyShopGUI` *(`/shop` GUI with Bedrock forms; blocked in `lobby` & `pvp`)*, `QuickShop-Hikari` *(player chest shops in `survival`)*
- **Gameplay, PvP & Social**: `PvPManager`, `EssentialsX`, `EssentialsXChat` *(no `EssentialsXSpawn` — Multiverse-Core owns spawning/respawning)*, `GSit` *(`/sit`, `/lay`, `/crawl`; blocked in `pvp`)*, `DiscordSRV` *(Minecraft ↔ Discord chat bridge)*
- **UI & Performance**: `TAB`, `FancyNpcs` *(clickable NPCs)*, `DecentHolograms` *(floating text signs)*, `Chunky`, plus built-in `spark`
- **Optional** (`--with-optional`): `ChunkyBorder`

---

## 5. Commands, Kits & Ranks

### Player Commands
- `/register <password> <password>` — Create your account on first join *(do not reuse a real password)*
- `/login <password>` — Log in *(auto-remembered for 15 min from the same IP; `/changepassword` to update)*
- `/skin <name>` / `/skins` / `/skin clear` — Change or reset your skin (works for offline accounts)
- `/lobby` (or `/hub`) — Teleport to the Lobby
- `/survival` (or `/smp`) — Teleport to Survival
- `/pvp` (or `/arena`) — Teleport to the PvP Arena
- `/spawn` — Teleport to the current world's spawn
- `/kit starter` — Survival only (24h cooldown; stone tools + golden claim shovel + food)
- `/kit pvp` — PvP arena only (60s cooldown; fair iron gear for all ranks)
- `/sethome`, `/home`, `/delhome`, `/tpa`, `/tpr`, `/back` — Survival *(up to 3 homes for default, 5 VIP, 10 staff)*
- `/pvptoggle`, `/pvpstatus`, `/pvptag`, `/newbie disable` — PvP toggle in Survival *(PvP is always forced ON in `/pvp`)*
- **Land claiming (Survival)**: Use a **Golden Shovel** and right-click two opposite corners (`/trust`, `/untrust`, `/abandonclaim`).

### LuckPerms Ranks (`plugins/LuckPerms/yaml-storage/groups/`)
- `default` — `[Member]` (3 survival homes, strict command whitelist — `/pl`, `/ver`, `/?`, `/lp`, `/mv`, etc. are hidden & blocked)
- `vip` — `[VIP]` (5 survival homes, `/kit vip` in survival, `/workbench`, `/hat`, `/nick`, join full server; no PvP advantage)
- `mvp` — `[MVP]` (8 survival homes, `/enderchest`, `/disposal` in survival; no PvP advantage)
- `builder` — `[Builder]` (Creative mode, `/fly`, and WorldEdit strictly in `lobby` only)
- `helper` — `[Helper]` (`/mute`, `/kick`, `/tp`, `/seen`, `/checkban`, `/socialspy`, GrimAC alerts & `/grim profile`)
- `mod` — `[Mod]` (10 survival homes, `/tempban`, `/ban`, `/unban`, `/tphere`, `/vanish`, `/invsee`, lobby `/fly`, claim moderation, AntiRedstoneClock admin alerts)
- `admin` — `[Admin]` (`*` — full access, bypasses CommandWhitelist)
- `owner` — `[Owner]` (`*` — highest tab/group priority)

Assign a rank from console:
```text
lp user <username> parent set admin
```
*(Bedrock players have a `.` prefix, e.g. `lp user .Steve parent set vip`, and spaces become `_`. Whitelist Bedrock players with `fwhitelist add Steve` without the dot.)*

---

## 6. Maintenance & Troubleshooting

- **Updating Paper / plugins**: Stop the server and re-run `./scripts/install.sh`. Your configs and worlds are untouched.
- **Backups**: Stop the server (or run `save-off` + `save-all flush`), then run `./scripts/backup.sh` (checks that at least 2 GB are free and keeps the newest 2 backups). Always download important backups off the server.
- **Performance profiling & 500ms+ lag/ping**:
  - Run `spark tps` and `spark health --memory` in console to tell **server tick lag (MSPT)** apart from **network ping**:
    - **High MSPT (> 50ms) / TPS < 20**: Usually ungenerated chunk exploration on 1.25 vCPU (run `scripts/pregen-commands.txt` with `Chunky` while empty), redstone clocks (auto-broken by `AntiRedstoneClock-Remastered`), or mob farms. Run `spark profiler start --timeout 60` during lag to see the exact cause.
    - **High ping (~500ms+) while TPS is 20**: Mostly caused by physical distance/ISP routing between players and the host datacenter (no plugin can change geographic latency). If your players are in MENA/North Africa, pick a closer EU host (e.g., Germany/Frankfurt, France, or Italy) rather than US/Asia. `-Dpaper.playerconnection.keepalive=60` and GrimAC's 1500ms ping thresholds prevent false kicks/bans during spikes.
- **Bedrock players cannot connect**:
  1. Run `geyser version` and `geyser connectiontest <YOUR_IP> <BEDROCK_PORT>` in console.
  2. Verify `<BEDROCK_PORT>` is open for **both TCP and UDP** and is **different** from `server-port` (`25565`).
  3. If Bedrock just updated, stop the server and run `./scripts/install.sh --only Geyser-Spigot` (or full `./scripts/install.sh`).
- **Bedrock players asked for a Java login**: Confirm `plugins/floodgate-spigot.jar` loaded in `/plugins` and `plugins/Geyser-Spigot/config.yml` has `java.auth-type: floodgate`. Never delete or share `plugins/floodgate/key.pem`.
- **Offline mode & AuthMe notes**:
  - `server.properties` has `online-mode=false`, protected by `AuthMeReloaded` (BCrypt passwords in `plugins/AuthMe/authme.db` — backed up by `scripts/backup.sh`, gitignored).
  - Do **not** toggle `online-mode` back to `true` after players join without migrating player UUIDs, or players will lose inventories/claims.
  - `plugins/floodgate/config.yml` disables `player-link` (`enable-global-linking: false`) because global linking returns online-mode UUIDs that do not match offline Java accounts.
  - Bedrock players (prefixed with `.`) are allowed by `AuthMe` (`allowedNicknameCharacters: '[a-zA-Z0-9_.]*'`) and also `/register` + `/login` once (AuthMe 6.0.1 does not yet include built-in Floodgate auto-login; sessions stay active for 15 minutes from the same IP).
  - Reset a forgotten password from console with `authme password <player> <newpass>` or remove an account with `authme unregister <player>`.
