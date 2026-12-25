# 🛡️ 6-Layer Anti-Chesting-Hacker Defense — Wilderness Bound (Paper 26.3)

"Chesting hackers" on survival/SMP servers use **ChestESP / StorageESP / Krypton** (seeing chests through walls & underground), **X-Ray / Base Finder**, **Freecam**, **ChestAura / Illegal Chest Reach** (opening chests from 10+ blocks or through solid walls), **ChestStealer / Auto-Loot** (emptying chests in milliseconds), and **Chest-Desync Dupe Exploits**.

**Wilderness Bound** stops ALL of them across **6 independent layers**:

---

## Layer 1 — Paper 26.3 Built-In Anti-XRay (`config/paper-world-defaults.yml`)
Already enabled out of the box:
- `anticheat.anti-xray.enabled: true`
- `anticheat.anti-xray.engine-mode: 2` (hides real ores AND fills hidden blocks with fake stone/deepslate/tuff so X-Ray sees garbage)
- `hidden-blocks` includes ALL overworld & nether ores **plus `ancient_debris`** and `chest` / `ender_chest`.
- Tip: Also run `/oos advise` if you add **OutOfSight** later to verify no ore block IDs are missing.

## Layer 2 — RaycastedAntiESP (`configs/RaycastedAntiESP/config.yml`) — *Kills ChestESP & StorageESP!*
- Intercepts server packets BEFORE they ever reach the hacked client.
- Any **chest, trapped chest, ender chest, barrel, shulker box, spawner, furnace, hopper, sign, or player** behind solid blocks is NEVER sent to the client until the player has real unobstructed line-of-sight within 48 blocks.
- Cheat clients like Krypton / ChestESP literally receive **zero chest packets** through walls!

## Layer 3 — StopESP + AntiXRAY (Ghost-Ore 26.3) (`configs/StopESP/config.yml`, `configs/ProtocolLib/config.yml`, `configs/AntiXRAY/config.yml`) — *Kills Freecam, ChestESP & X-Ray!*
- **ProtocolLib** (`configs/ProtocolLib/config.yml`, `dmulloy2/ProtocolLib` / Modrinth `protocollib`) is installed as the required packet library for **StopESP**.
- **StopESP** (`github.com/TejasLamba2006/StopESP`, MC 26.1.2–26.3 / Java 25, 200 OK verified): Server-side anti-XRay, anti-ChestESP & anti-PlayerESP — hides ores, chests, barrels, shulkers, spawners & players behind solid walls and suppresses hidden chest sounds/particles.
- **AntiXRAY** (`github.com/henriquescrrrr/carrageis-antixray` / Modrinth `AQCgejcI`, Paper 26.3 / Java 25, zero dependencies): Floods fully hidden underground chunks with realistic fake ore veins & fake amethyst geodes so X-Ray cheaters dig into stone!
- *(Note: `Lonaldeu/ProjectAntiFreeCam` currently returns 404 on GitHub and has been replaced by StopESP + ProtocolLib + AntiXRAY + optional Orebfuscator.)*

## Layer 4 — GrimAC (`configs/GrimAC/config.yml`) — *Predictive Packet Anticheat*
- Fully async, multithreaded predictive simulation (Paper 26.3 native).
- Catches **Reach**, **KillAura**, **Hitboxes**, **Speed**, **Fly**, **Timer**, **Scaffold**, **BadPackets**, and **Auto-Tool**.
- Automatically exempts Bedrock/Geyser players to prevent false positives.

## Layer 5 — WildernessBoundCore `ChestGuard` (`plugins-src/WildernessBoundCore`) — *Behavioral Chesting-Hacker Traps & Auto-Ban!*
Our custom **Java 25 / Paper 26.3** plugin catches cheaters who try to open/loot chests unfairly:
1. **Illegal Chest Reach & Through-Wall Blocker:** Cancels opening any chest, barrel, ender chest, shulker box, or hopper farther than `4.6` blocks or through a solid wall (`!player.hasLineOfSight(block)`).
2. **ChestStealer / Auto-Loot Detector:** Tracks exact click timestamps inside container GUIs. Instant robotic looting (`<45ms` click intervals or `8+` stacks looted in `<450ms`) flags **ChestStealer**, alerts staff live, and escalates to automatic **kick (VL 18)** and **LibertyBans ban (VL 32)**!
3. **Chest-Open Flicker / Dupe Exploit Guard:** Blocks >6 container opens/sec spam.
4. **🪤 Hidden ChestESP / X-Ray Honeypot Decoy Chests!**
   - Build a buried room deep underground at Y=-40 / Y=15 with decoy chests surrounded by solid stone.
   - Stand in-game and run:
     ```
     /wb honeypot add
     ```
     then right-click each buried decoy chest!
   - Legitimate players never see or open those buried decoy chests. The moment a **ChestESP / StorageESP / X-Ray hacker** detects the fake chest through solid rock and opens or breaks it, `ChestGuard` fires a **HIGH CONFIDENCE catch** and automatically executes **LibertyBans** (`30d` ban — configurable in `configs/WildernessBoundCore/config.yml`)!

### Key Staff Commands (`/wb ac`)
```text
/wb status                  — View ChestGuard status, blocks prevented & honeypot count
/wb ac alerts               — Toggle live ChestGuard alerts (also in /staffpanel!)
/wb ac vl <player>          — Inspect a player's ChestGuard Violation Level & last flag
/wb ac reset [player]       — Clear VL for a player or everyone
/wb ac vls                  — List all currently flagged players
/wb honeypot add            — Right-click a buried chest to register a ChestESP decoy trap
/wb honeypot remove         — Remove the honeypot chest you're looking at
/wb honeypot list           — List all registered hidden ChestESP decoy traps
```

## Layer 6 — CoreProtect (`configs/CoreProtect/config.yml`) — *Audit & Rollback!*
Every chest open, item withdrawal, and block edit is logged to embedded **DuckDB** (default in CoreProtect CE 25.0) so staff can run:
```text
/co inspect                  — Toggle interactive chest/block transaction inspector
/co lookup u <player> t 10m a container
/co rollback u <player> t 10m
```
even if a cheater ever finds a bypass!
