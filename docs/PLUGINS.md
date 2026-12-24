# 📦 Best Paper 26.3 Plugins Download Guide — Wilderness Bound

All plugins below are selected and verified for **Minecraft Paper 26.3 (*Wilderness Bound*, Java 25)**. Run `./scripts/download-plugins.sh` (Linux/macOS), `./scripts/download-github-plugins.sh` (GitHub-first), or `scripts\download-plugins.ps1` (Windows) to download them all automatically!

---

## ⬇️ One-Command Automated Download

- **Linux / macOS (Full Stack):** `./scripts/download-plugins.sh`
- **GitHub-First Downloader:** `./scripts/download-github-plugins.sh`
- **Windows (PowerShell):** `powershell -ExecutionPolicy Bypass -File scripts\download-plugins.ps1`
- **Full JSON Manifest:** [`plugins-manifest.json`](../plugins-manifest.json)

---

## 🏆 Complete Paper 26.3 Plugin Stack (All 16 Existing + All Additions!)

### 1. Your Existing 16 Plugins + Core, Permissions & Libraries
| Plugin | Paper 26.3 Status | Download / Official Link | Config Folder | Why It's Essential |
|---|---|---|---|---|
| **Paper 26.3** | ✅ Build #277+ (Java 25) | `./scripts/download-paper.sh` / [papermc.io/downloads/paper](https://papermc.io/downloads/paper) | `config/`, `server.properties` | Official Paper 26.3 server jar, SHA-256 verified |
| **AuthMe** | ✅ 26.3 (6.1.0) | [GitHub](https://github.com/AuthMe/AuthMeReloaded) ([JAR](https://github.com/AuthMe/AuthMeReloaded/releases/download/6.1.0/AuthMe-6.1.0-Paper.jar)) | `configs/AuthMe/` | Secure login & registration (essential if `online-mode=false`) |
| **BlueMap** | ✅ 26.3 (v5.31) | [GitHub](https://github.com/BlueMap-Minecraft/BlueMap) ([JAR](https://github.com/BlueMap-Minecraft/BlueMap/releases/download/v5.31/bluemap-5.31-paper.jar)) | `configs/BlueMap/` | Live 3D web map on port 8100 |
| **Chunky** | ✅ 26.3 (1.5.123) | [GitHub](https://github.com/pop4959/Chunky) / [Modrinth](https://modrinth.com/plugin/chunky) | `configs/Chunky/` | Pre-generates Survival & Lobby chunks with zero lag |
| **Geyser + Floodgate** | ✅ 26.3 (2.12.0+) | [Geyser](https://download.geysermc.org/v2/projects/geyser/versions/latest/builds/latest/downloads/spigot) / [Floodgate](https://download.geysermc.org/v2/projects/floodgate/versions/latest/builds/latest/downloads/spigot) | `configs/Geyser-Spigot/`, `configs/floodgate/` | Bedrock Edition crossplay on port 19132 |
| **GriefPrevention** | ✅ 26.3 (16.18.8) | [GitHub](https://github.com/GriefPrevention/GriefPrevention) / [Modrinth](https://modrinth.com/plugin/griefprevention) | `configs/GriefPrevention/` | Golden shovel land claims & anti-griefing |
| **SkinsRestorer** | ✅ 26.3 (15.12.7) | [GitHub](https://github.com/SkinsRestorer/SkinsRestorer) ([JAR](https://github.com/SkinsRestorer/SkinsRestorer/releases/download/15.12.7/SkinsRestorer.jar)) | `configs/SkinsRestorer/` | Restores player skins in online & offline modes |
| **Vault** / **VaultUnlocked** | ✅ 26.3 | [Vault.jar](https://github.com/MilkBowl/Vault/releases/download/1.7.3/Vault.jar) / [VaultUnlocked](https://modrinth.com/project/ayRaM8J7) | *(use ONE, not both!)* | Economy & permissions bridge for OpenEco, EconomyShopGUI & TAB |
| **LuckPerms** | ✅ 26.3 (5.5.98+) | [Modrinth](https://modrinth.com/plugin/luckperms) / [luckperms.net](https://luckperms.net/download) | `configs/LuckPerms/` | #1 permissions, Rank Icons (Video 2) & TAB group sorting (Video 5) |
| **PlaceholderAPI** | ✅ 26.3 (2.12.3) | [GitHub](https://github.com/PlaceholderAPI/PlaceholderAPI) / [Modrinth](https://modrinth.com/plugin/placeholderapi) | `configs/PlaceholderAPI/` | Powers every scoreboard/tab/chat/tag placeholder (+ auto-installs 6 eCloud expansions) |
| **PacketEvents** | ✅ 26.3 (2.15.1) | [Direct JAR](https://github.com/retrooper/packetevents/releases/download/v2.15.1/packetevents-spigot-2.15.1.jar) / [GitHub](https://github.com/retrooper/packetevents) | `configs/packetevents/` | Required packet library for GrimAC & RaycastedAntiESP |
| **ProtocolLib** | ✅ 26.3 (`dev-build`!) | [Direct 26.3 JAR](https://github.com/dmulloy2/ProtocolLib/releases/download/dev-build/ProtocolLib.jar) / [Modrinth](https://modrinth.com/plugin/protocollib) | `configs/ProtocolLib/` | Required packet library for StopESP & Orebfuscator (`dev-build` includes MC 26.3 packet mappings & `api-version: 26.3`) |
| **ViaVersion + ViaBackwards** | ✅ 26.3 (5.13.2) | [ViaVersion JAR](https://github.com/ViaVersion/ViaVersion/releases/download/5.13.2/ViaVersion-5.13.2.jar) / [ViaBackwards JAR](https://github.com/ViaVersion/ViaBackwards/releases/download/5.13.2/ViaBackwards-5.13.2.jar) | `configs/ViaVersion/`, `configs/ViaBackwards/` | Lets 1.10–26.3 players join Paper 26.3 seamlessly |
| **WorldEdit + WorldGuard** | ✅ 26.3 (7.4.6 / 7.0.22) | [WorldEdit](https://modrinth.com/plugin/worldedit) / [WorldGuard](https://modrinth.com/plugin/worldguard) | `configs/WorldEdit/`, `configs/WorldGuard/` | Lobby region protection, flags & survival anti-griefing |

### 2. NPCs (`npcs`)
| Plugin | Paper 26.3 Status | Download / Official Link | Config Folder | Why It's the Best |
|---|---|---|---|---|
| **FancyNpcs** | ✅ 26.3 (2.12.1+) | [Modrinth](https://modrinth.com/plugin/fancynpcs) / [GitHub](https://github.com/FancyMcPlugins/FancyNpcs) | `configs/FancyNpcs/` | Zero-lag packet-based NPCs built natively for Paper 26.3! Real player skins, glowing colors, look-at-player, click commands (Survival Warp, Money Shopkeeper, Tags, Server Guide) |

### 3. Lobby (`lobby`)
| Plugin | Paper 26.3 Status | Download / Official Link | Config Folder | Why It's the Best |
|---|---|---|---|---|
| **HLobbySpawn** | ✅ 26.3 | [Modrinth](https://modrinth.com/plugin/hlobbyspawn) | `configs/HLobbySpawn/` | Dedicated Lobby spawn, welcome titles, actionbar, bossbar, join/quit & sounds |
| **DeluxeMenus** | ✅ 26.3 | [Modrinth](https://modrinth.com/plugin/deluxemenus) / [GitHub](https://github.com/HelpChat/DeluxeMenus) | `configs/DeluxeMenus/` | Powers Lobby Navigator (`/navigator`, `/warps`), Player Profile (`/profile`), and Staff Panel (`/staffpanel`) |
| **WildernessBoundCore (LobbyGuard)** | ✅ 26.3 (Java 25) | `plugins-src/WildernessBoundCore` | `configs/WildernessBoundCore/` | Void rescue, Adventure mode, damage/hunger protection, **survival inventory preservation** & custom Lobby Hotbar items |

### 4. TAB, Scoreboard, Rank Icons & Player Tags (`tab` + 5 YouTube Tutorials)
| Plugin | Paper 26.3 Status | Download / Official Link | Config Folder | Why It's the Best |
|---|---|---|---|---|
| **TAB** | ✅ 26.3 (6.3.0) | [GitHub](https://github.com/NEZNAMY/TAB) ([JAR](https://github.com/NEZNAMY/TAB/releases/download/6.3.0/TAB.v6.3.0.jar)) / [Modrinth](https://modrinth.com/plugin/tab-was-taken) | `configs/TAB/` | All-in-one Animated Tablist (Video 4) + Animated Scoreboard (Video 1) + Group Sorting (Video 5) + custom `/sb` messages |
| **LPC (LuckPermsChatFormatter)** | ✅ 26.x (3.7.2) | [Modrinth](https://modrinth.com/project/4o7Lp9aB) / [GitHub](https://github.com/naifabdullah7652-creator/LPC-Hover) | `configs/LPC/` | Crisp chat formatter for Rank Icons & SupremeTags (Videos 2 & 3) |
| **SupremeTags** | ✅ 26.x (3.0.4, 100% Free!) | [GitHub](https://github.com/ScapeCodes/SupremeTags) / [Modrinth](https://modrinth.com/plugin/supremetags) | `configs/SupremeTags/` | Free & full-featured GUI Player Tags plugin (`%supremetags_tag%`, animated & buyable tags — Video 3) |
| **NBT-API** | ✅ 26.x | [Modrinth](https://modrinth.com/plugin/nbtapi) | *(default)* | Required dependency for SupremeTags (Video 3) |

### 5. Money Shop (`money shop`)
| Plugin | Paper 26.3 Status | Download / Official Link | Config Folder | Why It's the Best |
|---|---|---|---|---|
| **OpenEco** | ✅ 26.3 (1.8.0) | [Modrinth](https://modrinth.com/plugin/openeco) / [GitHub](https://github.com/Alexteens24/OpenEco) | `configs/openeco/` | Fast, clean Apache-2.0 Vault/VaultUnlocked economy built for Paper 26.3 (zero Essentials breakage!) |
| **EconomyShopGUI** | ✅ 26.3 | [Modrinth](https://modrinth.com/plugin/economyshopgui) | `configs/EconomyShopGUI/` | Best free customizable GUI buy/sell shop for Paper 26.3 (5 categories, sell-all, VIP discounts, NPC shopkeeper hook!) |
| **EssentialsX** | ✅ 26.3 (2.22.1) | [GitHub](https://github.com/EssentialsX/Essentials) / [Modrinth](https://modrinth.com/plugin/essentialsx) | `configs/Essentials/` | Standard `/home`, `/tpa`, `/warp`, `/spawn`, `/back`, `/msg`, `/pay`, `/bal` |

### 6. Ban & Moderation (`ban`)
| Plugin | Paper 26.3 Status | Download / Official Link | Config Folder | Why It's the Best |
|---|---|---|---|---|
| **LibertyBans** | ✅ 26.3 (1.1.4 / 1.2.0-M1) | [GitHub](https://github.com/A248/LibertyBans) / [Modrinth](https://modrinth.com/plugin/libertybans) | `configs/LibertyBans/` | Best open-source Paper 26.3 punishment system: `/ban`, `/tempban`, `/ipban`, `/mute`, `/warn`, `/kick`, `/history`, `/alts`, automatic alt IP-ban blocking & staff hierarchy! |
| **CoreProtect** | ✅ 26.3 (v25.0 DuckDB) | [GitHub](https://github.com/PlayPro/CoreProtect) / [Modrinth](https://modrinth.com/plugin/coreprotect) | `configs/CoreProtect/` | Logs every chest transaction & block edit to embedded DuckDB so chest thieves & griefers can be rolled back in seconds |

### 7. Anti-Chesting-Hacker / Anti-Cheat (`chesting hacker`)
| Plugin | Paper 26.3 Status | Download / Official Link | Config Folder | What It Stops |
|---|---|---|---|---|
| **Paper Built-in Anti-XRay** | ✅ Native Paper 26.3 | `config/paper-world-defaults.yml` | `config/` | `engine-mode: 2` hides ALL ores + `ancient_debris` + `chest` + `ender_chest` right inside Paper |
| **ProtocolLib** | ✅ 26.3 (`dev-build`) | [Direct 26.3 JAR](https://github.com/dmulloy2/ProtocolLib/releases/download/dev-build/ProtocolLib.jar) / [GitHub](https://github.com/dmulloy2/ProtocolLib/releases) | `configs/ProtocolLib/` | Required dependency for StopESP & Orebfuscator (Paper 26.3 build!) |
| **GrimAC** | ✅ 26.3 | [Modrinth](https://modrinth.com/plugin/grimac) / [GitHub](https://github.com/GrimAnticheat/Grim) | `configs/GrimAC/` | Predictive packet anticheat (Reach, KillAura, Hitbox, Speed, Fly, Timer, Scaffold — Geyser exempt!) |
| **RaycastedAntiESP** | ✅ 26.3 | [Modrinth](https://modrinth.com/plugin/raycasted-anti-esp) / [GitHub](https://github.com/Cubicake/RaycastedAntiESP) | `configs/RaycastedAntiESP/` | Unbypassable packet-level hiding of chests, barrels, shulkers, signs & players behind solid walls |
| **StopESP** | ✅ 26.1–26.3 (Java 25) | [GitHub JAR](https://github.com/TejasLamba2006/StopESP/releases/download/v1.0.0/StopESP-1.0.0.jar) | `configs/StopESP/` | Server-side anti-XRay, anti-ChestESP & anti-PlayerESP (replaces removed ProjectAntiFreeCam) |
| **AntiXRAY** | ✅ 26.3–26.4 (Java 25) | [GitHub JAR](https://github.com/henriquescrrrr/carrageis-antixray/releases/download/v2.2.0-mc26.4/antixray-2.2.0%2Bmc26.4.jar) / [Modrinth](https://modrinth.com/project/AQCgejcI) | `configs/AntiXRAY/` | Zero-dependency ghost-ore decoy veins & fake amethyst geodes built for Paper 26.3/26.4 |
| **Orebfuscator** *(5.6.2)* | ✅ 26.3 (Native!) | [GitHub JAR](https://github.com/Imprex-Development/orebfuscator/releases/download/5.6.2/orebfuscator-bukkit-5.6.2.jar) / [Modrinth](https://modrinth.com/plugin/orebfuscator) | `configs/Orebfuscator/` | Packet-level ore & chest obfuscation layer (`5.6.2` adds native MC 26.3 support; requires ProtocolLib 26.3) |
| **WildernessBoundCore (`ChestGuard`)** | ✅ 26.3 (Java 25) | `plugins-src/WildernessBoundCore` | `configs/WildernessBoundCore/` | Custom ChestStealer fast-loot detector, illegal chest reach/LoS blocker, hidden **ChestESP Honeypot Decoy Traps** & auto-ban via LibertyBans! |

### Optional Bonus Plugins (If You Expand Later)
- **FancyHolograms** ([Modrinth](https://modrinth.com/plugin/fancyholograms) — floating text above NPCs & warps)
- **Graves** / **AxGraves** (player death chests so players can't lose loot unfairly)
