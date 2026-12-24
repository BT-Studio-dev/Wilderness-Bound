# 🌲 Wilderness Bound — Paper 26.3 Server Pack

A ready-to-run **Paper 26.3** Minecraft server pack with a custom plugin (**WildernessBound**),
Java + Bedrock crossplay, offline skins & login, a full game-mode system, economy shop,
roles, rules/bans and built-in performance & backup tooling.

---

## 1. Requirements

| Component | Version | Notes |
|---|---|---|
| Java | **25** (JRE or JDK) | Paper 26.x requires Java 25 |
| Paper | **26.3 build 277** (2026-12-12) | https://papermc.io/downloads/paper — pick 26.3 (not 26.4.1 alpha) |
| OS | Linux / Windows / macOS | 2 GB RAM minimum, 4 GB recommended |

---

## 2. Server setup (Paper 26.3)

```bash
# 1. create a folder
mkdir wilderness-bound && cd wilderness-bound

# 2. put paper-26.3-277.jar in the folder, then accept the EULA
echo "eula=true" > eula.txt

# 3. drop in the pack files
#    server-icon.png   -> server root (exactly 64x64, already provided)
#    WildernessBound-1.0.3.jar -> plugins/   (from the repo root)

# 4. first run (generates worlds/configs — stop after it boots)
java -Xms2G -Xmx4G -jar paper-26.3-277.jar nogui

# 5. edit server.properties / configs, then run again
java -Xms2G -Xmx4G -jar paper-26.3-277.jar nogui
```

> **Note:** Paper 26.1+ changed the world-folder layout — do not downgrade a world from
> 26.3 to an older version.

Suggested `server.properties`:

```properties
motd=§aWilderness Bound §7— survival, pvp, duels & oneblock
max-players=80
online-mode=false        # required for offline skins/login + Floodgate link
view-distance=8
simulation-distance=6
spawn-protection=16
enable-rcon=false
allow-flight=true
```

---

## 3. The custom plugin — `WildernessBound`

**Jar:** `WildernessBound-1.0.3.jar` (repo root) → copy to `plugins/`
*(v1.0.3: `/play` can no longer land you in the main world — a mode config pointing at
`world`/`world_nether`/`world_the_end` is overridden back to `wb_<mode>` with a console
warning; boot logs a `Mode worlds: lobby=wb_lobby ...` mapping line; the welcome message
now shows the exact world name; void-world platforms/spawns re-asserted every boot.
v1.0.2: auto-pauses the native tab list when TAB is installed; `/role set` mirrors
roles into LuckPerms automatically; One Block placed blocks are breakable; duel pads
always seat both fighters; self-pay blocked.)*
**Sources:** `WildernessBound/` (full Gradle project: `src/main/java`, `plugin.yml`, `config.yml`)

### Commands

| Command | What it does |
|---|---|
| `/play <lobby\|survival\|pvp\|duel\|oneblock>` | switch game mode (own inventory per mode, auto-return) |
| `/shop`, `/sell` | economy shop (buy with money) / sell items |
| `/balance`, `/pay <player> <amt>` | wallet commands (Vault economy if present, built-in otherwise) |
| `/role <list\|set\|demote>` | roles: **player** (default), helper, moderator, admin — *no OWNER/BAN role* |
| `/hide`, `/unhide` | hide from tab for everyone (permission: `wildernessbound.hide`) |
| `/rules` | shows server rules |
| `/ban <player> <xray\|cheating\|hacking\|griefing\|spam> [days]`, `/unban` | preset rules & bans (0 days = permanent) |
| `/tps`, `/ping` | performance: TPS + ms/tick, player ping |
| `/duel <player>` | challenge to a duel (teleport to pads, winner returns) |
| `/wbackup` | manual backup (also automatic, see config) |

Permissions (LuckPerms): `wildernessbound.admin`, `wildernessbound.hide`,
`wildernessbound.mode.*`, `wildernessbound.ban` — default `player` has none of them.

### Tab list fix ("tab is emoji all")

* Every player row shows **hearts** (❤/♡, colour-coded by health) and the **role emoji**
  rendered with Adventure/MiniMessage — correct for **all viewers**, Java and Bedrock.
* Footer shows live **TPS + ping (ms)** per player.
* Prefer the full **TAB plugin** instead (sidebar scoreboard, animated gradients,
  LuckPerms group sorting)? Follow the **“TAB stack”** steps in section 4 — as of
  **v1.0.1+ the plugin detects TAB and pauses its own tab list automatically**
  (it logs one line saying so; no config change needed).

### Game modes

| Mode | World | Notes |
|---|---|---|
| `lobby` | void island | no damage, cosmetics/hub |
| `survival` | normal terrain | default world |
| `pvp` | void arena | forced PvP on, kit on join |
| `duel` | void arena | 1v1 pads, bed spawn, winner teleported back |
| `oneblock` | void island | single block → tier progression + rewards (`oneblock.yml`) |

Worlds and per-mode inventories are created automatically on first start.

### Shop & economy

* Built-in wallet (`data/economy.yml`) — works with **Vault** automatically if you install it.
* Shop GUI items configured in `plugins/WildernessBound/config.yml` (`shop.items`).
* **Bedrock note:** Geyser can't distinguish left/right click — *any click buys*, so prices
  must be safe for both platforms.

### Rules & bans (anti-xray / cheating / hacking)

* Presets in `config.yml` → `bans.presets`: **xray, cheating, hacking**, griefing, spam
  (each with duration in days; `0` = permanent).
* Bans stored in `bans.yml`, enforced at `PlayerLoginEvent` (works for offline & Floodgate players).
* Reports/rules flow: `/rules` shows the rulebook; `/ban` applies the preset.
* Recommended companions: **Anti-XRay** (Paper built-in: `anti-xray.enabled=true` in
  `paper-world-defaults.yml`), **Geyser** for Bedrock.

### Roles

`player` (default) → `helper` → `moderator` → `admin`. **There is deliberately no
"OWNER BAN" role** — admin rights are permission-based (`wildernessbound.ban`), not a rank.

### Backups

`/wbackup` or automatic: flushes world save → zips `world*` + plugin data into
`backups/` (keeps the newest `backup.keep` files, configured in `config.yml`).

---

## 4. Best plugin jars to download (recommended stack)

| Plugin | Version | Why | Download |
|---|---|---|---|
| **LuckPerms** | 5.5.88 (5.5.71+) | permissions/roles backbone | https://luckperms.net/download |
| **EssentialsX** | 2.22.1 | homes, warps, kits, /msg | https://essentialsx.net/downloads |
| **TAB** | 6.3+ (v6) | tablist header/footer, **sidebar scoreboard**, role sorting, nametags — configs ready in `configs/TAB/` | https://github.com/NEZNAMY/TAB/releases |
| **PlaceholderAPI** | latest | placeholders for TAB (wallet balance, hearts bar, stats) | https://www.spigotmc.org/resources/placeholderapi.6245/ |
| **LPC** | 1.7.10–1.21.x | LuckPerms chat formatting (optional alternative chat style) | https://www.spigotmc.org/resources/lpc-chat-formatter-1-7-10-1-20.68965/ |
| **WorldEdit** | 7.4.6 | building utility | https://enginehub.org/worldedit |
| **WorldGuard** | 7.0.20 | region protection | https://enginehub.org/worldguard |
| **GriefPrevention** | 16.18.8 | land claims, very simple | https://github.com/GriefPrevention/GriefPrevention |
| **CoreProtect** | 25.0 (CE) | block logging / rollback — **download from Modrinth** (GitHub releases have no jar files) | https://modrinth.com/plugin/coreprotect |
| **Chunky** | 1.5.3 | pre-generate chunks (fixes lag) | https://github.com/pop4959/Chunky |
| **BlueMap** | 5.31 | 3D web map | https://github.com/BlueMap-Minecraft/BlueMap |
| **spark** | latest | profiler for TPS/ping/ms issues | https://spark.lucko.me/ |
| **Vault** | latest | economy/permission bridge (my plugin auto-detects it) | https://github.com/MilkBowl/Vault |
| **Geyser** | build 1273+ | **Bedrock crossplay** (Java 26.3 + Bedrock 26.30–26.52) | https://geysermc.org/download |
| **Floodgate** | latest | Bedrock players join without a Java account | https://geysermc.org/download |
| **SkinsRestorer** | 15.12.7 | `/skin` for **offline-mode** servers | https://github.com/SkinsRestorer/SkinsRestorer |
| **AuthMe** | 6.1.0 (Paper jar) | offline **login/password** protection | https://github.com/AuthMe/AuthMe |

Install by dropping the jars into `plugins/` and restarting.

### TAB stack — scoreboard, animated tablist & role sorting (optional)

Inspired by the CraftedCroix tutorials (scoreboard, animated tablist, rank icons,
tags, tablist sorting) — **ready-made configs live in `configs/TAB/`**:

1. Download **TAB (v6+)** and **PlaceholderAPI**, drop into `plugins/`, restart.
2. Copy everything from **`configs/TAB/`** into **`plugins/TAB/`** (overwrite):
   * `config.yml` — animated header/footer, **sidebar scoreboard** (TPS, MSPT, ping,
     online, wallet, rank, world, date), **role-based sorting**
   * `groups.yml` — role emoji before every name (⭐ admin, ⚔ moderator, 🍀 helper,
     🔹 player) + **hearts after every player's name**
   * `animations.yml` — breathing title + gradient bars
3. **WildernessBound's native tab list steps aside on its own (v1.0.1+)** — it
   detects TAB at startup, pauses itself and logs one line. (Optional tidy: set
   `tab.enabled: false` in `plugins/WildernessBound/config.yml` to silence the notice.)
   Restart after copying the configs.
4. Create the LuckPerms groups once (that's what TAB sorts by) — after this,
   **`/role set` keeps them in sync automatically** (v1.0.1+ runs the `lp user … parent set` for you):

   ```
   /lp group admin create
   /lp group moderator create
   /lp group helper create
   /lp group player create
   /lp user <name> parent set admin      # or moderator / helper / player
   ```

5. `/tab reload` — done. Scoreboard toggle: `/sb` (permission `tab.scoreboard.toggle`).

**Optional upgrades & notes**

* **Wallet line** (`%vault_eco_balance%`): install the PAPI Vault expansion —
  `/papi ecloud download Vault && /papi reload` — with EssentialsX+Vault economy.
  Using only WildernessBound's built-in wallet? Comment that line out in `config.yml`.
* **Real ♥♥♥♡♡ hearts bar**: `/papi ecloud download healthbar`, then in `groups.yml`
  set `tabsuffix: " <red>%healthbar_healthbar%</red>"` (default uses TAB's built-in
  `❤%health%` — zero extra installs).
* **Bedrock**: Geyser has a known bug where side scoreboards don't render
  (Geyser #5304) — the tablist, header/footer and sorting still work. The second
  scoreboard design in the config is the plain fallback for Bedrock clients.
* **`/hide`**: still hides your role in **chat**; with TAB owning the tab list the
  emoji prefixes come from TAB (staff wanting true invisibility should use vanish —
  TAB integrates with it natively).
* Sorting deep-dive: [TAB sorting wiki](https://github.com/NEZNAMY/TAB/wiki/Feature-guide:-Sorting-players-in-tablist).
  Scoreboard line syntax: `left text||right value` (1.20.3+, which Paper 26.3 is).

---

## 5. Java + Bedrock crossplay (Geyser / Floodgate)

```yaml
# plugins/Geyser/config.yml (key values)
bedrock:
  port: 19132            # UDP — open this on your firewall/router
  motd: Wilderness Bound
remote:
  auth-type: floodgate   # Bedrock players join through Floodgate, no Java account
floodgate:
  enabled: true          # in plugins/Floodgate/config.yml (default on)
```

* Forward `19132/udp` to the server for Bedrock discovery.
* `online-mode=false` in `server.properties` (offline) **plus** Floodgate handles Bedrock;
  **AuthMe** protects Java offline accounts with passwords.
* Floodgate **player linking** (default on) lets one account play on both editions.

---

## 6. Skins (offline-mode) & account login

1. `online-mode=false` (server.properties).
2. **SkinsRestorer** → players use `/skin <name|url>` — skins fetched from Mojang for
   everyone (Java + Bedrock see them via Geyser).
3. **AuthMe** → `/register`, `/login` passwords so offline nicknames can't be stolen.
4. Bedrock skins come through Geyser automatically.

---

## 7. Performance fixes (low FPS / mob lag / ping)

**Built into this pack**

* `/tps` and `/ping` — watch TPS and ms/tick live (also in the tab footer).
* Lobby/PVP/duel/oneblock worlds are **void** (no terrain/mob spawns to chew FPS).
* Lobby cancels all damage — no knockback/fall-lag at spawn.
* Backups run **async** after `save-all flush` — no world-save stutter.

**Do these in Paper config**

```yaml
# config/paper-global.yml
misc:
  max-joins-per-tick: 3          # smooth join bursts (default 3)
server.properties:
  view-distance=8                 # biggest FPS/ping lever
  simulation-distance=6
anti-xray.enabled=true            # also blocks xray (rules)
```

**World & mobs**

```properties
# server.properties / per-world gamerules
spawn-limits.monsters=40
spawn-limits.animals=15
ticks-per.monster-spawns=10
```

**Pre-generate chunks** (kills first-visit stutter):

```
/chunky world start        # after installing Chunky
```

**If lag persists:** run `/spark profiler --timeout 60`, then `/spark report` —
also keep plugin count lean (the table above is a curated stack, not "install everything").

---

## 8. Repository layout

```
Wilderness-Bound/
├── README.md                       ← this file
├── server-icon.png                 ← exactly 64×64, drop in server root
├── configs/TAB/                    ← ready-made TAB plugin configs (scoreboard,
│                                      animated tablist, role sorting, hearts)
└── WildernessBound/                 ← custom plugin (Gradle project)
    ├── build.gradle.kts
    ├── settings.gradle.kts
    └── src/main/
        ├── resources/{plugin.yml, config.yml}
        └── java/net/wildernessbound/
            ├── WildernessBoundPlugin.java   (main: commands, listeners)
            ├── role/    Role, RoleManager   (player/helper/moderator/admin)
            ├── tab/     TabManager          (hearts + emoji + TPS/ping footer)
            ├── economy/ EconomyManager      (wallet + Vault hook)
            ├── shop/    ShopManager         (GUI shop/sell)
            ├── mode/    Mode, ModeManager, OneBlockListener, DuelManager
            ├── rules/   RulesManager, BanManager   (xray/cheating/hacking bans)
            ├── backup/  BackupManager
            └── listener/ProtectionListener  (lobby/claims protection)
```

**Build note:** the jar in `WildernessBound/build/` was compiled against the Paper 26.3 API
sources with ECJ (`-source/-target 25`). To rebuild with Gradle once you have a normal
toolchain: `cd WildernessBound && gradle build` (requires internet for Paper deps).

---

## 9. Sources

* Paper downloads & versions: https://papermc.io/downloads/paper
* Geyser/Floodgate: https://geysermc.org/download
* Setup guides consulted: minecraft.pl, craftcontrol.org, playyourway.com.au,
  supercraft.host, gtxgaming.co.uk (plugin versions above)
* Paper 26.3 needs **Java 25**; Paper 26.1+ world folders are not downgrade-safe.

*Wilderness Bound — built for Java & Bedrock players alike.* 🌲⛏️
