# Wilderness Bound (Paper 26.3) — Upload from URL Plugin List & Missing `.jar` Fix

> **Important:** Uploading/extracting the repo only installs **config folders** (`plugins/StopESP/`, `plugins/ProtocolLib/`, etc.). Minecraft Paper **will not load a plugin unless its `.jar` file is also inside `plugins/`**.
>
> Every URL below points directly to a verified **`200 OK` `.jar` file**.

---

## ⚡ Quick Fix for Missing `.jar` Files (The 7 Folders in `plugins/`)

If your `plugins/` folder currently shows empty config folders (`Orebfuscator/`, `PacketEvents/`, `ProtocolLib/`, `StopESP/`, `ViaBackwards/`, `ViaVersion/`, `WildernessBoundCore/`), you are **missing the actual `.jar` files**. Download each `.jar` below and put it directly inside `plugins/` (next to the folders, **not** inside the folders!):

| Folder in `plugins/` | Status | Paste this URL into **🔗 Upload from URL** (Save as `.jar` directly in `plugins/`) |
|---|---|---|
| **StopESP/** | Missing `.jar` | `https://github.com/TejasLamba2006/StopESP/releases/download/v1.0.0/StopESP-1.0.0.jar` |
| **ProtocolLib/** | Missing `.jar` *(use 26.3 `dev-build`, NOT 5.4.0!)* | `https://github.com/dmulloy2/ProtocolLib/releases/download/dev-build/ProtocolLib.jar` |
| **PacketEvents/** | Missing `.jar` | `https://github.com/retrooper/packetevents/releases/download/v2.15.1/packetevents-spigot-2.15.1.jar` |
| **Orebfuscator/** | Missing `.jar` *(5.6.2 supports Paper 26.3!)* | `https://github.com/Imprex-Development/orebfuscator/releases/download/5.6.2/orebfuscator-bukkit-5.6.2.jar` |
| **ViaVersion/** | Missing `.jar` *(5.13.2)* | `https://github.com/ViaVersion/ViaVersion/releases/download/5.13.2/ViaVersion-5.13.2.jar` |
| **ViaBackwards/** | Missing `.jar` *(5.13.2)* | `https://github.com/ViaVersion/ViaBackwards/releases/download/5.13.2/ViaBackwards-5.13.2.jar` |
| **WildernessBoundCore/** | **Custom source code — needs Java 25 build!** | *Not a prebuilt public `.jar`!* Compile locally with `./scripts/build-core-plugin.sh` (requires JDK 25 + Gradle), upload `plugins-src/WildernessBoundCore/build/libs/WildernessBoundCore-1.0.0.jar` into `plugins/`, **OR delete the empty `plugins/WildernessBoundCore/` folder** until you build it. |

> **Why `Upload from URL` sometimes fails on hosting panels:**
> 1. Some server hosts block `github.com` redirects inside `Upload from URL`. If `Upload from URL` shows an error or 404/403, **click the URL in your browser first** (it downloads the `.jar` straight to your PC/phone), then click **`File`** (next to `Upload from URL`) to upload the `.jar` directly into `plugins/`.
> 2. Make sure you are inside the **`plugins/`** folder before uploading! The `.jar` files must sit right next to `Orebfuscator/`, `PacketEvents/`, `ProtocolLib/`, etc. — NOT inside those subfolders!

---

## All Verified `200 OK` `.jar` Direct Links (Upload from URL)

### 1. Essential Dependencies & Anti-Chesting-Hacker Stack (Paper 26.3)

| Plugin | Direct `.jar` URL (200 OK) | Notes |
|---|---|---|
| **ProtocolLib** *(Paper 26.3)* | `https://github.com/dmulloy2/ProtocolLib/releases/download/dev-build/ProtocolLib.jar` | Required by StopESP & Orebfuscator; `dev-build` includes Paper 26.3 packet mappings |
| **PacketEvents** | `https://github.com/retrooper/packetevents/releases/download/v2.15.1/packetevents-spigot-2.15.1.jar` | Required by RaycastedAntiESP & GrimAC |
| **StopESP** | `https://github.com/TejasLamba2006/StopESP/releases/download/v1.0.0/StopESP-1.0.0.jar` | Anti-ESP + Anti-XRay for MC 26.1.2+ (needs ProtocolLib) |
| **Orebfuscator** *(5.6.2, MC 26.3)* | `https://github.com/Imprex-Development/orebfuscator/releases/download/5.6.2/orebfuscator-bukkit-5.6.2.jar` | High-performance Anti-XRay (needs ProtocolLib 26.3) |
| **AntiXRAY** *(2.2.0, MC 26.4)* | `https://github.com/henriquescrrrr/carrageis-antixray/releases/download/v2.2.0-mc26.4/antixray-2.2.0%2Bmc26.4.jar` | Complementary anti-xray (needs PacketEvents) |
| **ViaVersion** *(5.13.2)* | `https://github.com/ViaVersion/ViaVersion/releases/download/5.13.2/ViaVersion-5.13.2.jar` | Allows older MC clients to join Paper 26.3 |
| **ViaBackwards** *(5.13.2)* | `https://github.com/ViaVersion/ViaBackwards/releases/download/5.13.2/ViaBackwards-5.13.2.jar` | Allows older MC versions to connect (needs ViaVersion) |
| **ViaRewind** *(4.2.1)* | `https://github.com/ViaVersion/ViaRewind/releases/download/4.2.1/ViaRewind-4.2.1.jar` | Optional: allows 1.8.x & 1.7.x clients |

### 2. TAB, Scoreboard, Ranks, NPCs, Lobby, Money Shop, Bans

| Plugin | Direct `.jar` URL (200 OK) | Notes |
|---|---|---|
| **PlaceholderAPI** | `https://github.com/PlaceholderAPI/PlaceholderAPI/releases/download/2.12.3/PlaceholderAPI-2.12.3.jar` | Required by TAB, DeluxeMenus, EconomyShopGUI |
| **NBT-API** *(REQUIRED for SupremeTags!)* | `https://github.com/tr7zw/Item-NBT-API/releases/download/2.16.0/item-nbt-api-plugin-2.16.0.jar` | SupremeTags 3.0.4 will not enable without NBT-API (268 KB, MC 26.3 OK; latest 2.16.2 also on Modrinth / SpigotMC `7939`) |
| **TAB v6.3.0** | `https://github.com/NEZNAMY/TAB/releases/download/6.3.0/TAB.v6.3.0.jar` | CraftedCroix Tutorial #1 (TAB & Scoreboard) |
| **SupremeTags 3.0.4** | `https://github.com/ScapeCodes/SupremeTags/releases/download/3.0.4/SupremeTags-3.0.4.jar` | CraftedCroix Tutorial #2 (Animated Rank Icons) |
| **OpenEco** | `https://github.com/Alexteens24/OpenEco/releases/download/dev-snapshot/OpenEco-1.8.0-snapshot.jar` | Economy backend for Money Shop |
| **LibertyBans 1.1.4** | `https://github.com/A248/LibertyBans/releases/download/1.1.4/LibertyBans_Release-1.1.4.jar` | Modern ban plugin (`1.2.0-M1` also available) |
| **FancyNpcs** *(GitHub Release)* | `https://github.com/FancyMcPlugins/FancyNpcs/releases/download/v2.4.4/FancyNpcs-2.4.4.jar` | Or install newer Paper 26.3 build via host's Modrinth plugin installer |

### 3. Your Existing 16 Plugins (GitHub Direct `.jar` URLs)

| Plugin | Direct `.jar` URL (200 OK) |
|---|---|
| **EssentialsX 2.22.1** | `https://github.com/EssentialsX/Essentials/releases/download/2.22.1/EssentialsX-2.22.1.jar` |
| **Vault 1.7.3** | `https://github.com/MilkBowl/Vault/releases/download/1.7.3/Vault.jar` |
| **AuthMe 6.1.0** | `https://github.com/AuthMe/AuthMeReloaded/releases/download/6.1.0/AuthMe-6.1.0-Paper.jar` |
| **BlueMap 5.31** | `https://github.com/BlueMap-Minecraft/BlueMap/releases/download/v5.31/bluemap-5.31-paper.jar` |
| **SkinsRestorer 15.12.7** | `https://github.com/SkinsRestorer/SkinsRestorer/releases/download/15.12.7/SkinsRestorer.jar` |
| **Geyser-Spigot** | `https://download.geysermc.org/v2/projects/geyser/versions/latest/builds/latest/downloads/spigot` |
| **Floodgate-Spigot** | `https://download.geysermc.org/v2/projects/floodgate/versions/latest/builds/latest/downloads/spigot` |

---

## Plugins Best Installed via Your Host's Built-In Plugin Installer (Modrinth / Hangar / SpigotMC)

These plugins publish `.jar` files on **Modrinth / Hangar / SpigotMC** (not direct GitHub release `.jar`s). Most server panels have a **Plugins → Browse Modrinth** tab where clicking **Install** drops the `.jar` directly into `plugins/` for Paper 26.3:

- **LuckPerms** (`https://download.luckperms.net/1683/bukkit/loader/LuckPerms-Bukkit-5.5.96.jar`)
- **FancyNpcs** (Modrinth — `EeyAn23L`, Paper 26.3 build `2.12.1+`)
- **HLobbySpawn** (Modrinth — `hlobbyspawn`, Paper 26.3 build)
- **DeluxeMenus** (Modrinth — `deluxemenus`)
- **EconomyShopGUI** (Modrinth — `economyshopgui`)
- **GrimAC** (Modrinth — `grimac`, Paper 26.3 build)
- **RaycastedAntiESP** (Modrinth — `raycasted-anti-esp`, Paper 26.3 build)
- **CoreProtect** (Modrinth / SpigotMC — `coreprotect`)
- **GriefPrevention** (Modrinth — `griefprevention`, MC 26.3 `16.18.8`)
- **Chunky** (Modrinth / SpigotMC — `chunky`)
- **LPC** (SpigotMC — LuckPerms Chat)
- **WorldEdit** (Modrinth — `worldedit`, MC 26.3 `7.4.6`)
- **WorldGuard** (Modrinth — `worldguard`, MC 26.3 `7.0.22`)
