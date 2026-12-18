# Wilderness-Bound — Complete Server Notebook (All-in-One Guide)

This is your simple reference book for everything in the server: **what is installed, how to start it, every command, every role, what each file does, and how to know everything is working.**

---

## Quick Server Facts

| Setting | Value | Where to change it |
| --- | --- | --- |
| Minecraft / Server | **Paper 26.3** | `plugins.json` |
| Java Version | **Java 25** (`ghcr.io/pterodactyl/yolks:java_25`) | Hosting panel / VPS |
| Editions | **Java Edition** + **Bedrock Edition** | `Geyser-Spigot` + `Floodgate` |
| Account Mode | **Offline mode** (`online-mode=false`) + `/register` & `/login` | `server.properties` + `AuthMe` |
| Java Port | `25565` (**TCP**) | `server.properties` (`server-port`) |
| Bedrock Port | `19132` (**TCP + UDP**, separate from Java port) | `plugins/Geyser-Spigot/config.yml` (`bedrock.port`) |
| Target Hosting Plan | **125% CPU** · **4 GB RAM** (`3072M` heap) · **15 GB Disk** | `start.sh` / panel Startup |
| Max Players | `20` | `server.properties` |
| View / Simulation Distance | `5` / `3` | `server.properties` |
| Worlds | `lobby`, `survival` (+ Nether & End), `pvp` | `scripts/world-setup-commands.txt` |
| Currency | `$` (starting money `$100`) | `plugins/Essentials/config.yml` |

---

## 1. Step-by-Step Setup (Start to Finish)

1. **Get `server.jar` and all plugin `.jar` files** (pick one):
   - **Pterodactyl / Panel (easiest):** On GitHub go to **Actions → Build server bundle → Run workflow**, download the zip, upload it in File Manager, and click **Unarchive**.
   - **Linux / VPS:** Run `chmod +x start.sh scripts/*.sh && ./scripts/install.sh`
   - **Windows:** Run `powershell -ExecutionPolicy Bypass -File scripts\install.ps1`
   - **Docker:** Run `docker compose up -d --build` (set `EULA: 'true'` in `docker-compose.yml` first).
2. **Set Java 25** on your host (`ghcr.io/pterodactyl/yolks:java_25` on Pterodactyl).
3. **Accept EULA:** Open `eula.txt` and change `eula=false` to `eula=true`.
4. **Set Bedrock port:**
   - Bedrock uses **NetherNet** — it needs **both TCP and UDP** on a **different port** from Java (`25565`).
   - On Pterodactyl: go to **Network → Create Allocation**, then set `bedrock.port` in `plugins/Geyser-Spigot/config.yml` to that port (keep `clone-remote-port: false`).
5. **Start the server** (`./start.sh`, `start.bat`, or panel Start button).
6. **Create the worlds (ONLY ONCE on first boot):**
   - Wait for `Done (...)! For help, type "help"`.
   - Paste the lines from `scripts/world-setup-commands.txt` (skip lines starting with `#`) into the console — or run `./scripts/apply-world-setup.sh` over RCON.
7. **Give yourself Owner rank** in the console:
   ```text
   lp user YourName parent set owner
   ```
   *(If you play on Bedrock, put a dot before your name: `lp user .YourName parent set owner`.)*
8. **Optional — Pre-generate Survival chunks (stops exploration lag):**
   - While nobody is playing, run the commands in `scripts/pregen-commands.txt` **one world at a time**.

---

## 2. How Do I Know Everything Is Working? (Checklist)

Run these commands in the **server console** (or in-game as `owner`/`admin`):

| What to check | Command to run | What "good" looks like |
| --- | --- | --- |
| All plugins loaded | `plugins` | All **23** core plugins are **green** (no red ones) |
| Worlds exist | `mv list` | Shows `lobby`, `pvp`, `survival`, `survival_nether`, `survival_the_end` |
| Inventories separated | `mvinv info survival` | Lists `survival`, `survival_nether`, `survival_the_end` with share `all` (`lobby` and `pvp` are NOT listed = separate!) |
| Bedrock works | `geyser version` and `geyser connectiontest <IP> <PORT>` | Shows Geyser running and port reachable on TCP + UDP |
| Server lag (TPS/MSPT) | `spark tps` | TPS near **20.0**, MSPT **under 50ms** |
| RAM & CPU usage | `spark health --memory` | RAM staying comfortably under `3072 MB`, CPU not stuck at 100%+ |
| Anti-cheat active | `grim perf` | Shows GrimAC running cleanly |
| Roles exist | `lp listgroups` | Shows `owner`, `admin`, `mod`, `helper`, `builder`, `mvp`, `vip`, `default` |
| Commands hidden | Join with a non-OP `default` account and type `/pl` or `/ver` | Blocked with `Unknown command...`, and `/pl` does not appear in Tab |
| Login/Register active | Join with a new account | Frozen/blind until running `/register <pass> <pass>` |
| Skins active | Run `/skin Notch` after logging in | Your skin changes to that skin |

---

## 3. All Roles (Ranks)

Config files live in `plugins/LuckPerms/yaml-storage/groups/`.

| Role | Chat / Tab Tag | Homes (Survival) | Main Powers |
| --- | --- | --- | --- |
| `default` | `[Member]` | 3 | Normal play, kits (`starter` in survival, `pvp` in pvp), claims, `/skin`, `/register`, `/login`. Admin/plugin commands hidden. |
| `vip` | `[VIP]` | 5 | Everything in Member + `/kit vip` (survival), `/workbench`, `/hat`, `/nick`, join full server. |
| `mvp` | `[MVP]` | 8 | Everything in VIP + `/enderchest`, `/disposal` (survival). *(PvP stays fair for everyone.)* |
| `builder` | `[Builder]` | 8 | Everything in MVP + Creative mode, `/fly`, WorldEdit, and building **ONLY in `lobby`**. |
| `helper` | `[Helper]` | 8 | `/mute`, `/kick`, `/tp`, `/seen`, `/checkban`, `/socialspy`, GrimAC cheat alerts & `/grim profile`. |
| `mod` | `[Mod]` | 10 | Everything in Helper + `/ban`, `/tempban`, `/unban`, `/tphere`, `/vanish`, `/invsee`, `/fly` in `lobby`, claim delete/ignore, AntiRedstoneClock alerts. |
| `admin` | `[Admin]` | Unlimited (`*`) | Full access (`*`), sees all commands. |
| `owner` | `[Owner]` | Unlimited (`*`) | Full access (`*`), highest rank at top of Tab list. |

**How to give / remove a role (console or admin):**
```text
lp user <name> parent set <role>      # Change role (e.g. vip, mod, admin, owner)
lp user <name> parent set default     # Reset back to Member
lp user <name> info                   # Check a player's current role
lp user .BedrockName parent set vip   # Bedrock players always start with "."
```

---

## 4. All Player Commands (What Members Can Use)

### Account & Skin
- `/register <password> <password>` — First-time sign up *(never reuse a real password)*
- `/login <password>` — Sign in *(remembered 15 min on the same IP; shortcuts: `/l`, `/log`)*
- `/logout` — Sign out
- `/changepassword <old> <new>` — Change password
- `/skin <name>` — Use another player's skin *(60s cooldown)*
- `/skins` — Open skin menu
- `/skin clear` — Reset skin

### Worlds & Travel
- `/lobby` *(or `/hub`)* — Go to Lobby
- `/survival` *(or `/smp`)* — Go to Survival
- `/pvp` *(or `/arena`)* — Go to PvP Arena
- `/spawn` — Go to current world's spawn
- `/sethome [name]`, `/home [name]`, `/homes`, `/delhome <name>` — Survival homes
- `/tpa <player>`, `/tpaccept`, `/tpdeny`, `/tpcancel` — Ask to teleport to a player (Survival)
- `/tpr` *(or `/rtp`)* — Random teleport in Survival *(60s cooldown)*
- `/back` — Return to previous location (Survival)
- `/warp [name]`, `/warps` — Server warps

### Kits, Money & Chat
- `/kit starter` — Survival only (every 24h): stone tools, golden claim shovel, bread, torches, oak logs
- `/kit vip` — VIP+ in Survival only (every 7 days): iron tools, steak, golden apples, torches
- `/kit pvp` — PvP world only (every 60s): iron armor/sword, shield, bow, arrows, golden apples, steak
- `/bal` *(or `/balance`, `/money`)* — Check your money
- `/pay <player> <amount>` — Send money
- `/msg <player> <text>`, `/r <text>` — Private message & reply
- `/ignore <player>` — Mute a player for yourself
- `/helpop <message>` — Message online staff
- `/help`, `/motd`, `/rules`, `/list`, `/ping`, `/playtime`, `/afk`

### Land Claims (Survival Only — GriefPrevention)
- Hold a **Golden Shovel** and right-click two opposite corners to protect your base.
- You start with **400** claim blocks, earn **120/hour**, max **40,000**.
- `/trust <player>` — Let someone build & open chests in your claim
- `/containertrust <player>` — Open chests only
- `/accesstrust <player>` — Doors/buttons only
- `/untrust <player>` — Remove trust
- `/trustlist` — See who is trusted
- `/claimslist` — List your claims
- `/abandonclaim` — Delete the claim you are standing in
- `/trapped` — Escape if stuck inside someone else's claim

### PvP & Combat (PvPManager)
- `/pvptoggle` — Turn your PvP on/off in **Survival** *(30s cooldown; PvP is always ON in `/pvp`)*
- `/pvpstatus` — Check your PvP state
- `/pvptag` — Check remaining combat timer
- `/newbie` / `/newbie disable` — Check or turn off your 10-minute new-player protection
- **Combat rules:** 15-second combat tag; teleport/kit commands are blocked during combat; **logging out during combat kills you and drops your items.**

---

## 5. All Admin & Staff Commands (Mod / Admin / Owner)

### Moderation & Banning Hackers
```text
/kick <player> [reason]
/mute <player> [time]                 # Example: /mute Steve 30m
/tempban <player> <time> [reason]     # Example: /tempban Steve 7d Cheating
/ban <player> [reason]                # Permanent ban
/unban <player>                       # Unban (or /pardon)
/checkban <player>                    # Check ban status
/vanish                               # Turn invisible to watch suspects
/invsee <player>                      # Look inside a player's inventory
/tp <player> / /tphere <player>       # Teleport to or summon a player
```

### Anti-Cheat (GrimAC)
```text
/grim alerts                          # Toggle live cheat alerts
/grim profile <player>                # View a player's ping, client brand & flags
/grim perf                            # Check GrimAC performance
/grim reload                          # Reload plugins/GrimAC/config.yml & punishments.yml
```
*Note: GrimAC automatically exempts Bedrock/Floodgate players. It kicks on heavy movement flags (no false auto-bans from lag) and auto-tempbans 1 day on blatant Reach, Hitboxes, or BadPackets/Crash.*

### Redstone Clock Blocker (AntiRedstoneClock-Remastered)
- Active in `survival`, `survival_nether`, `survival_the_end` (`lobby` and `pvp` are ignored).
- Automatically breaks fast redstone/observer/piston/comparator/sculk/hopper lag clocks and puts a sign.
- Reload: `/arcm reload` (admin).

### Accounts & Passwords (AuthMeReloaded — Console / Admin)
```text
authme password <player> <newpass>    # Reset a forgotten password
authme unregister <player>            # Delete a player's registration
authme accounts <player>              # See other accounts from the same IP
authme forcelogin <player>            # Manually log a player in
authme reload                         # Reload plugins/AuthMe/config.yml
```

### Hiding / Showing Commands (CommandWhitelist — Admin)
- Edit `plugins/CommandWhitelist/config.yml` and run `/cw reload`.
- Everything NOT listed under `groups.default.commands` is hidden and blocked for Members.
- To allow a new command for everyone, add it under `groups.default.commands` (without `/`).

### Money, Whitelist & Worlds (Admin)
```text
eco give <player> <amount>            # Give money
eco take <player> <amount>            # Take money
eco set <player> <amount>             # Set balance
fwhitelist add <BedrockName>          # Whitelist a Bedrock player (NO dot!)
whitelist add <JavaName>              # Whitelist a Java player
rg reload                             # Reload WorldGuard regions
mv reload                             # Reload Multiverse-Core
```

### Lag & Performance (spark — Console / Admin)
```text
spark tps                             # Check TPS (goal: 20) & MSPT (goal: < 50ms)
spark health --memory                 # Check CPU, RAM & disk
spark profiler start --timeout 60     # Record 60s during lag to get a report link
```

---

## 6. The 3 Worlds at a Glance

*(On Paper 26.1+, all dimensions are stored inside `survival/dimensions/minecraft/`.)*

| World | Type | Border | Size on Disk (est.) | Rules |
| --- | --- | --- | --- | --- |
| **`lobby`** | Void (`VoidGen`) + 9×9 starter platform at `(0, 64, 0)` | 500 × 500 | ~10–50 MB | Adventure, peaceful, no PvP/damage/hunger/mobs, locked noon/clear, `random_tick_speed 0`, build locked, everyone spawns here on join |
| **`pvp`** | Void (`VoidGen`) + 9×9 starter platform at `(0, 64, 0)` | 600 × 600 | ~10–50 MB | Survival, PvP **always ON**, safe `spawn` box `(-6,-64,-6)` to `(6,320,6)`, instant respawn, `random_tick_speed 0`, no mobs/explosions/building/leaf-decay |
| **`survival`** | Normal (+ Nether `2000×2000`, End `4000×4000`) | 8000 × 8000 | ~2.8–6.0 GB total | Survival, normal difficulty, 50% sleep, land claims enabled, `/pvptoggle` & 10m newbie protection |

---

## 7. All Plugins (32 Core + 1 Optional)

### Core (installed automatically by `scripts/install.sh`)
1. **Geyser-Spigot** — Lets Bedrock players join Java server (NetherNet).
2. **Floodgate-Spigot** — Lets Bedrock players join with Xbox (no Java account needed; `.` prefix).
3. **ViaVersion** — Lets newer Java clients (26.4+) join Paper 26.3.
4. **AuthMeReloaded** — `/register` and `/login` password protection for offline mode.
5. **SkinsRestorer** — Restores skins on offline accounts + `/skin` & `/skins` + Floodgate hook.
6. **LuckPerms** — Roles/permissions (YAML files, no external database).
7. **VaultUnlocked** — Connects money & roles between plugins.
8. **PlaceholderAPI** — Shared placeholders for TAB and PvPManager.
9. **Multiverse-Core** — Manages `lobby`, `survival`, `pvp`.
10. **Multiverse-Inventories** — Keeps inventories separate between `lobby`, `survival`, and `pvp`.
11. **Multiverse-Portals** — Walk-through portals (`/mvp create`).
12. **VoidGen** — Makes the empty `lobby` and `pvp` worlds.
13. **WorldEdit** — Building tools (`//wand`, etc.) + required by WorldGuard.
14. **WorldGuard** — Protects `lobby` and `pvp` arena/spawn.
15. **GriefPrevention** — Golden shovel land claiming in `survival`.
16. **PvPManager** — Combat tag, kill-on-logout, `/pvptoggle`, newbie protection.
17. **EssentialsX** — `/home`, `/tpa`, `/tpr`, `/kit`, `/bal`, `/pay`, `/msg`, etc. *(bans/mutes/kicks route to LibertyBans via `commands.yml`)*.
18. **EssentialsXChat** — Chat format `[World] [Role] Name: message`.
19. **TAB** — Tab list, rank sorting, health below name in `pvp`.
20. **Chunky** — Pre-generates world chunks to prevent exploration lag.
21. **CommandWhitelist** — Hides/blocks plugin & admin commands from members.
22. **GrimAC** — Anti-cheat (auto-exempts Bedrock, tuned for high ping).
23. **AntiRedstoneClock-Remastered** — Detects & breaks lag-causing redstone clocks.
24. **ViaBackwards** — Allows older Java versions (below 26.3) to join.
25. **EconomyShopGUI** — Server `/shop`, `/sellall`, `/sellgui` with Bedrock forms *(blocked in `lobby` & `pvp`)*.
26. **QuickShop-Hikari** — Player chest shops in `survival` (`/qs`, `/cshop`).
27. **FancyNpcs** — Clickable packet-based NPCs for Lobby & PvP Arena.
28. **DecentHolograms** — Floating text signs for Lobby & PvP spawn.
29. **CoreProtect** — Block/chest logging & rollback (`/co i`, `/co rollback`; run `/co purge t:30d` periodically).
30. **DiscordSRV** — Links Minecraft chat & Discord *(add your bot token in `plugins/DiscordSRV/config.yml`)*.
31. **GSit** — `/sit`, `/lay`, `/crawl`, and stair sitting *(disabled in `pvp`)*.
32. **LibertyBans** — UUID/IP bans, mutes, warns, history, and alt detection *(configured with `MIXED` UUID resolution for offline-mode + Floodgate)*.
*(Plus **spark**, which is built into Paper 26.3.)*

### Optional (`./scripts/install.sh --with-optional`)
- **ChunkyBorder** — Custom-shaped (e.g. round) world borders.

---

## 8. Where Every Important File Is

| File / Folder | What it controls |
| --- | --- |
| `eula.txt` | Set `eula=true` to allow the server to start |
| `server.properties` | MOTD, ports, `online-mode=false`, `max-players`, `view-distance=5`, `simulation-distance=3` |
| `bukkit.yml` & `spigot.yml` | Mob limits, spawn rates, hopper speed, activation ranges, `send-namespaced: false` |
| `config/paper-global.yml` | Chunk threads/rates, compression, packet limiter, `perform-username-validation: false` |
| `config/paper-world-defaults.yml` | Anti-x-ray, despawn ranges, entity save caps, redstone engine, tick rates |
| `commands.yml` | World shortcuts (`/lobby`, `/survival`, `/pvp`, `/spawn`, `/rtp`), `/shop` → EconomyShopGUI, and 18 punishment aliases → LibertyBans |
| `plugins.json` | Master list of Paper 26.3 and all plugin downloads |
| `start.sh` / `start.bat` | Launch scripts (`3072M` RAM, Java 25 flags, `-Dpaper.playerconnection.keepalive=60`) |
| `plugins/Geyser-Spigot/config.yml` | Bedrock port (`19132`), NetherNet, compression |
| `plugins/floodgate/config.yml` | Bedrock `.` prefix (global linking OFF because of offline mode) |
| `plugins/AuthMe/config.yml` | Login/register rules, BCrypt, timeouts, `.` allowed in names |
| `plugins/SkinsRestorer/config.yml` | Skin command cooldowns |
| `plugins/CommandWhitelist/config.yml` | Which commands each role is allowed to see & use |
| `plugins/GrimAC/config.yml` & `punishments.yml` | Anti-cheat ping tolerance, alerts, kicks, tempbans |
| `plugins/LibertyBans/config.yml` | `MIXED` UUID resolution so bans work accurately for offline-mode Java + Floodgate Bedrock |
| `plugins/AntiRedstoneClock-Remastered/config.yml` | Redstone lag-clock limits & ignored worlds |
| `plugins/LuckPerms/yaml-storage/groups/` | All 8 role files (`default`, `vip`, `mvp`, `builder`, `helper`, `mod`, `admin`, `owner`) |
| `plugins/Essentials/` | `config.yml`, `kits.yml`, `tpr.yml`, `motd.txt`, `rules.txt` |
| `plugins/WorldGuard/worlds/*/regions.yml` | `lobby`, `pvp` (incl. `spawn` safezone), and `survival` protection |
| `plugins/GriefPreventionData/config.yml` | Claim sizes, earn rate, worlds enabled |
| `plugins/PvPManager/config.yml` | Combat tag timer, blocked commands, newbie protection |
| `plugins/Multiverse-Core/config.yml` | World defaults & join routing |
| `plugins/Multiverse-Inventories/groups.yml` | Shared vs isolated inventories |
| `plugins/TAB/config.yml` & `groups.yml` | Tab header/footer, rank order, PvP health |
| `scripts/` | `install.sh`, `install.ps1`, `world-setup-commands.txt`, `paste-maps-commands.txt`, `pack-maps.sh`, `pack-maps.ps1`, `pregen-commands.txt`, `backup.sh` |

---

## 9. Quick Problem → Fix Table

| Problem | How to fix it |
| --- | --- |
| **Lagging world / 500ms+ MSPT (TPS < 20)** | Run `spark tps` then `spark profiler start --timeout 60`. Run `Chunky` pre-gen (`scripts/pregen-commands.txt`) while empty. If still overloaded on 125% CPU, set `anticheat.anti-xray.enabled: false` in `config/paper-world-defaults.yml` and restart. |
| **500ms+ Ping (while TPS is 20)** | That is internet distance/routing, not server lag — no plugin can lower physical ping. Move to a closer host location (e.g. Germany/Frankfurt, France, or Italy for MENA/North Africa). |
| **Server crashes with OOM (Out of Memory)** | Make sure heap is `-Xms3072M -Xmx3072M` (not `4096M`) on a 4 GB plan, and remove `-XX:+AlwaysPreTouch` on strict containers. |
| **Bedrock players cannot join** | Check `bedrock.port` in `plugins/Geyser-Spigot/config.yml` matches your extra port allocation, is **NOT** `25565`, and is open for **both TCP and UDP**. Run `./scripts/install.sh --only Geyser-Spigot` after Bedrock updates. |
| **Player forgot password** | Console: `authme password <player> <newpass>` (or `authme unregister <player>`). |
| **Member says "Unknown command" for a valid command** | Add the command name (without `/`) to `groups.default.commands` in `plugins/CommandWhitelist/config.yml`, then run `/cw reload`. |
| **Want to update plugins** | Stop the server, run `./scripts/install.sh`, and start again. Your configs and worlds stay untouched. |
| **Make a backup** | Stop the server (or run `save-off` + `save-all flush`), run `./scripts/backup.sh` (keeps newest 2 backups, requires ≥ 2 GB free), then download the `.tar.gz` off the server. |
| **NEVER do these 3 things** | 1. Never share or commit `plugins/floodgate/key.pem` or `plugins/AuthMe/authme.db`.<br>2. Never flip `online-mode` between `false` and `true` after players join (it changes UUIDs and wipes progress).<br>3. Never install `EssentialsXSpawn` (it conflicts with `Multiverse-Core` spawning). |
