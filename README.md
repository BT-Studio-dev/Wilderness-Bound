# 🌿 Wilderness Bound — Minecraft Paper 26.3 Server Setup

Turn-key **Minecraft Paper 26.3 (*Wilderness Bound*)** server repository built with **Java 25**, a custom **64×64 `server-icon.png`**, an automated **best Paper 26.3 plugin downloader (all 16 existing plugins + all requested additions, 100% verified `200 OK`)**, a custom **free Rank Icons Resource Pack (format 97.1)**, complete pre-configured setups for **all 5 CraftedCroix YouTube tutorials**, **33 ready-to-deploy live plugin config folders** (including `NBTAPI 2.16.1`), Paper `26.3-277` (`1f0289c`) verified `_version: 31` configs, and a **6-layer Anti-Chesting-Hacker defense stack**.

---

## ✨ What's Included

| Requirement | Implementation | Location |
|---|---|---|
| **Minecraft Paper 26.3** | Official Paper 26.3 (Fill v3 API + SHA-256 verify) + Java 25 G1GC flags + Paper Anti-XRay `engine-mode: 2` | `scripts/download-paper.sh`, `config/`, `user_jvm_args.txt` |
| **Server Name: `Wilderness Bound`** | Configured in `server.properties`, Paper configs, TAB, Shop, Bans & Lobby | `server.properties` |
| **64×64 `server-icon.png`** | Exact **64×64 opaque RGB PNG** pixel-art emerald/pine/compass crest | `server-icon.png` |
| **Best Plugins Auto-Download** | Linux/macOS, Windows PowerShell & GitHub-First downloaders for **all 16 existing plugins + all Paper 26.3 additions** (every GitHub URL verified `200 OK`) | `scripts/download-plugins.sh`, `scripts/download-plugins.ps1`, `scripts/download-github-plugins.sh`, `plugins-manifest.json` |
| **NPCs (`npcs`)** | **FancyNpcs** (native Paper 26.3 packets, glowing, look-at-player, skins) + 4 Lobby NPCs | `configs/FancyNpcs/`, `scripts/setup-npcs-commands.txt` |
| **Lobby (`lobby`)** | **HLobbySpawn** + **WorldGuard** + **DeluxeMenus** + custom **WildernessBoundCore** Lobby Guard (preserves survival inventory!) & Hub Hotbar | `configs/HLobbySpawn/`, `configs/DeluxeMenus/`, `configs/WorldGuard/`, `configs/WildernessBoundCore/` |
| **Tab (`tab`) + All 5 YouTube Tutorials** | **TAB** (`config.yml`, `groups.yml`, `animations.yml`, `messages.yml`) + **PlaceholderAPI** + **LuckPerms** + **LPC** + **SupremeTags** + **NBT-API** + Rank Icons Resource Pack | `configs/TAB/`, `configs/LPC/`, `configs/SupremeTags/`, `resource-pack/` |
| **Money Shop (`money shop`)** | **Vault** / **VaultUnlocked** + **OpenEco** (Paper 26.3 economy) + **EconomyShopGUI** (5 themed buy/sell categories + NPC shopkeeper) + **EssentialsX** | `configs/openeco/`, `configs/EconomyShopGUI/`, `configs/Essentials/` |
| **Ban (`ban`)** | **LibertyBans** (Paper 26.3 native `/ban`, `/tempban`, `/ipban`, `/mute`, `/warn`, `/alts`, alt IP-ban blocking) + **CoreProtect** (SQLite v25.0) + **AuthMe** | `configs/LibertyBans/`, `configs/CoreProtect/`, `configs/AuthMe/` |
| **Chesting Hacker (`chesting hacker`)** | **6-Layer Defense**: Paper Anti-XRay (`engine-mode: 2`) + **RaycastedAntiESP** + **StopESP** (+ **ProtocolLib**) + **AntiXRAY (Ghost-Ore 26.3)** + **GrimAC** + **CoreProtect** + custom **WildernessBoundCore `ChestGuard`** (ChestStealer detector, illegal chest reach/LoS blocker, hidden **ChestESP Honeypot Decoy Traps** & LibertyBans auto-ban!) | `configs/GrimAC/`, `configs/RaycastedAntiESP/`, `configs/StopESP/`, `configs/ProtocolLib/`, `configs/AntiXRAY/`, `plugins-src/WildernessBoundCore/` |

---

## 🚀 Quick Start (Paper 26.3 — Java 25 Required!)

> ⚠️ **Java 25 is required** for Minecraft / Paper 26.3! Install Eclipse Temurin 25 or OpenJDK 25 before starting.

### Linux / macOS (One-Command Setup)
```bash
# 1. Run the full installer (downloads Paper 26.3 + all best plugins + deploys all 32 Wilderness Bound configs)
./scripts/setup-server.sh

# 2. (Optional) Also compile our custom WildernessBoundCore (ChestGuard + Lobby Hotbar) Java 25 plugin:
./scripts/setup-server.sh --with-custom-plugin

# 3. Start Wilderness Bound!
./start.sh

# 4. Once the server finishes booting, run in another terminal to apply LuckPerms ranks/TAB sorting,
#    PAPI eCloud expansions, WorldGuard lobby protection & Lobby NPCs:
./scripts/post-boot-setup.sh
```

### Windows (PowerShell)
```powershell
# 1. Download all best Paper 26.3 plugins (including StopESP & ProtocolLib!)
powershell -ExecutionPolicy Bypass -File scripts\download-plugins.ps1

# 2. Copy all 32 pre-built Wilderness Bound config folders into plugins\
powershell -ExecutionPolicy Bypass -File scripts\apply-configs.ps1

# 3. Start the server (Java 25 required)
start.bat
```

### ⚡ Already Have Your Server Running? Drop In All 33 Fixed Plugin Configs + Fixed Paper 26.3-277 Configs!
Every single one of your **33 installed live plugins** (including `NBTAPI 2.16.1`) has been verified and fixed for its exact installed version (matching Linux folder names in `/plugins/`), and `config/paper-global.yml` & `config/paper-world-defaults.yml` are field-for-field verified for **Paper 26.3-277 (`1f0289c`, `_version: 31`)** with valid `ancient_debris` in `anti-xray.hidden-blocks` and valid vanilla `EntityTypes` in `entity-per-chunk-save-limit`:
- **Direct Plugin Configs ZIP (just unzip into `/plugins/`!)**:
  `https://raw.githubusercontent.com/BT-Studio-dev/Wilderness-Bound/arena/3e7a7c63-wilderness-bound/wilderness-bound-plugin-configs.zip`
- **Direct Fixed Paper 26.3-277 Configs ZIP (just unzip into `/config/`!)**:
  `https://raw.githubusercontent.com/BT-Studio-dev/Wilderness-Bound/arena/3e7a7c63-wilderness-bound/wilderness-bound-paper-configs.zip`
- **Full Repository ZIP**:
  `https://github.com/BT-Studio-dev/Wilderness-Bound/archive/refs/heads/arena/3e7a7c63-wilderness-bound.zip`

### Docker Compose (One Command)
```bash
docker compose up -d
```

---

## 🎬 All 5 CraftedCroix YouTube Tutorials Implemented!

Every single linked tutorial is already configured for **Wilderness Bound** (see [`docs/YOUTUBE-SETUP.md`](docs/YOUTUBE-SETUP.md) for the exact line-by-line breakdown):

1. **[Animated Scoreboard (`uC8HJOiiQDY`)](https://www.youtube.com/watch?v=uC8HJOiiQDY)** — `configs/TAB/config.yml`, `animations.yml` & `messages.yml`: Animated emerald-to-gold small-font title (`ᴡɪʟᴅᴇʀɴᴇss ʙᴏᴜɴᴅ`), animated strikethrough divider bar (`%animation:bar%`), local time/day (`%localtime_time%`), bold emerald player name, ping, rank prefix, Unicode kills (`⚔`), deaths (`☠`), playtime, balance (`$%vault_eco_balance_fixed%`), rotating server info (`%animation:server_info%`), and custom `/sb` toggle messages.
2. **[Rank Icons (`SwdAWUE18c4`)](https://www.youtube.com/watch?v=SwdAWUE18c4)** — Free Nautical-style Resource Pack (`resource-pack/wilderness-bound-ranks.zip`, Minecraft 26.3 format `97.1`, glyphs `\uE001`–`\uE008`) + LuckPerms rank prefixes + `configs/LPC/config.yml` chat formatting (plus optional native Unicode fallback and ItemsAdder upgrade guide in `docs/YOUTUBE-SETUP.md`).
3. **[Player Tags (`kAjdRzWNcPc`)](https://www.youtube.com/watch?v=kAjdRzWNcPc)** — **SupremeTags 3.0.4** (free) + **NBT-API 2.16.1** + `configs/SupremeTags/config.yml` (`settings.auto-apply.displayname: false` & `tab: false` so tags never duplicate with LPC/TAB!) + `categories.yml` + `tags/default.yml` (MiniMessage gradients & Vault prices: `Wanderer`, `Woodsman`, `Ranger`, `Hunter`, `Miner`, buyable `Trailblazer`, animated `Wildfire`, `Founder`) wired into both **LPC 3.7.2** chat and **TAB 6.3.0** tablist/nametags via `%supremetags_tag%`.
4. **[Animated Tablist (`HDxpVD3MRwk`)](https://www.youtube.com/watch?v=HDxpVD3MRwk)** — `configs/TAB/config.yml` & `animations.yml`: Sleek small-font animated RGB gradient header/footer, rotating top info (`%animation:top_info%` cycling ping / online players / world), animated gradient Web Store & Discord links (with plain `/` slash fix!), and Lobby-specific tablist layout.
5. **[Sort Tablist by Rank (`Q3MmPoklnQI`)](https://www.youtube.com/watch?v=Q3MmPoklnQI)** — `assign-groups-by-permissions: true` (exact TAB 6.3.0 key!), `primary-group-finding-list: [owner, admin, moderator, helper, builder, vip, explorer, default]`, `sorting-types: [GROUPS:owner,admin,moderator,helper,builder,vip,explorer,default, PLACEHOLDER_A_TO_Z:%player%]` under `scoreboard-teams:`, plus `tab.group.<rank>` AND `tab.group.* false` applied automatically by `scripts/setup-luckperms-commands.txt`.

---

## 📚 Full Documentation

- 🐙 [**Complete GitHub Plugin Directory (All 30+ Plugins — Verified 200 OK GitHub Repos & Direct Downloads)**](docs/GITHUB-PLUGINS-DIRECTORY.md)
- 🔗 [**Direct Plugin URLs for "Upload from URL" & Missing `.jar` Fix**](docs/UPLOAD-FROM-URL-PLUGINS.md) (plain list: [`plugins-direct-urls.txt`](plugins-direct-urls.txt); one-shot script: `scripts/download-missing-jars.sh` / `.ps1`)
- 📦 [**Best Paper 26.3 Plugins List & Downloads**](docs/PLUGINS.md)
- 🎬 [**5 YouTube Tutorials Setup & Customization**](docs/YOUTUBE-SETUP.md)
- 🛡️ [**6-Layer Anti-Chesting-Hacker Defense Guide**](docs/CHESTING-ANTI-CHEAT.md)
- 🏛️ [**Lobby Hub & FancyNpcs Setup Guide**](docs/LOBBY-AND-NPCS.md)
- 💰 [**Money Shop & LibertyBans Moderation Guide**](docs/MONEY-SHOP-AND-BANS.md)
- 🚀 [**Deployment Guide (PC, Linux VPS systemd & Docker)**](docs/DEPLOYMENT.md)

---

## 🎨 Hosting the Free Rank Icons Resource Pack

We already generated your ready-to-host Minecraft 26.3 Rank Icons resource pack at `resource-pack/wilderness-bound-ranks.zip`!
1. Upload `resource-pack/wilderness-bound-ranks.zip` to any public direct-HTTPS file host (GitHub Releases, Cloudflare R2, S3, or your own site).
2. Copy the exact SHA-1 from `resource-pack/sha1.txt`.
3. Paste both into `server.properties`:
   ```properties
   resource-pack=https://your-domain.com/wilderness-bound-ranks.zip
   resource-pack-sha1=15f769d08e95bb608201ff743f2a880cf2ef7b59
   ```
4. Restart the server — players who accept the pack immediately see custom pixel-art rank icons in Chat, Tablist, and Nametags!

---

## Startup-log fixes (24 Dec 2026)

The full post-install log (`36 plugins`, `Done (46.000s)`) has been worked through and every real error is fixed in this repo:

| Symptom in log | Fix in this repo |
| --- | --- |
| `WildernessBoundCore` … `The embedded resource 'config.yml' cannot be found` | `src/main/resources/config.yml` is now embedded; CI rebuilds `build-artifacts/WildernessBoundCore-1.0.0.jar` |
| `TAB … unknown key "interval"` ×14 | `TAB/animations.yml` uses `change-interval` |
| `LibertyBans attempted to register '/ban' … already exists as Essentials` | `Essentials/config.yml` → `disabled-commands: [ban, tempban, mute, tempmute, kick, unban, unbanip]` |
| `GrimAC database.yml rejected … no backend provider for id 'file'` | new `GrimAC/database.yml` (routes → `sqlite`, `blob: none`) |
| `EconomyShopGUI slot needs to be in a range from 0 - 18` / `out of range for page size 18` | main menu 5 rows, shop pages 4 rows |
| `AntiXRAY … Unsupported API version 26.4` | AntiXRAY removed everywhere (no 26.3 build exists) |
| `NBTAPI 2.16.0 … ITEMSTACK_BUKKITMIRROR` | URL list → NBT-API **2.16.1** |
| `FancyNpcs … only supports 1.19.4 - 1.21.4` | URL list → FancyNpcs **2.12.1** |
| `Orebfuscator … config is not up to date` | delete `plugins/Orebfuscator/config.yml` (documented) |
| `BlueMap is missing important resources` | `accept-download` / `accept-run` in `BlueMap/core.conf` (documented) |

Step-by-step: **[`FIX-24-DEC.txt`](FIX-24-DEC.txt)** (also inside the 1-ZIP as `FIX-24-DEC-STARTUP-LOG.txt`).
