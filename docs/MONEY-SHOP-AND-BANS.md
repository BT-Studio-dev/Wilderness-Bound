# 💰 Money Shop & 🔨 Ban Moderation Guide — Wilderness Bound (Paper 26.3)

---

## 💵 Money & Economy Shop (`money shop`)

Wilderness Bound uses the cleanest **Paper 26.3** economy & GUI shop stack:
- **Vault.jar** *(from your existing 16 plugins)* **or VaultUnlocked** *(install ONE Vault bridge, never both!)*
- **OpenEco** (`configs/OpenEco/config.yml`) — fast Apache-2.0 SQLite multi-currency economy, `$` currency, **`$250.00` starting balance** for new players!
- **EconomyShopGUI** (`configs/EconomyShopGUI/`) — full GUI Buy & Sell shop (`/shop`, `/sellall`) with 5 pre-built Wilderness Bound categories:
  1. **Building Blocks** (`blocks.yml`) — wood, stone, bricks, glass, obsidian
  2. **Farming & Drops** (`farming.yml`) — crops, food, mob drops
  3. **Ores & Minerals** (`ores.yml`) — coal, iron, gold, emeralds, diamonds, ancient debris
  4. **Combat & Armor** (`combat.yml`) — weapons, armor, shields, bows, golden apples
  5. **Wilderness Specials** (`wilderness.yml`) — shulker boxes, ender chests, name tags, saddles, totems, XP bottles
- **NPC Integration:** Right-clicking the `lobby_shopkeeper` FancyNpc runs `/shop` directly! You can also create physical shop stands in-game with `/eshop createshop <shopname>`!
- **Commands:** `/shop`, `/shop ores`, `/sellall`, `/bal`, `/pay <player> <amount>`, `/baltop`, `/eco give <player> <amount>`

---

## 🔨 Ban & Moderation System (`ban`)

Wilderness Bound uses **LibertyBans** (Paper 26.3 native, open-source, blazing fast) paired with **CoreProtect** (block & chest rollback):

### Staff Moderation Commands
| Command | What It Does |
|---|---|
| `/ban <player> <reason>` | Permanent ban with Wilderness Bound ban screen |
| `/tempban <player> 7d <reason>` | Temporary ban (e.g., `30m`, `2h`, `7d`, `4w`) |
| `/ipban <player> [duration] <reason>` | IP ban — **automatically blocks alt accounts from joining!** |
| `/unban <player>` | Remove a ban |
| `/mute <player> [duration] <reason>` | Mute player chat |
| `/warn <player> <reason>` | Issue a formal warning |
| `/kick <player> <reason>` | Kick player |
| `/history <player>` | View complete punishment history |
| `/banlist` | View all active bans |
| `/alts <player>` | Check suspected alt accounts sharing the same IP |
| `/staffpanel` | Open the Staff Moderation & Anti-Cheat GUI |

### Built-In Quick Ban Presets (`configs/LibertyBans/layouts.yml`)
```text
/ban Cheater #chest_hack   -> "Chest Hacking (ChestESP / ChestStealer / Illegal Chest Reach)"
/ban Cheater #xray         -> "X-Ray / Illegal Storage ESP Modification"
/ban Cheater #killaura     -> "Unfair Combat Advantages (KillAura / Reach / GrimAC)"
/ban Cheater #freecam      -> "Illegal Freecam / Base Finder Modification"
```

### Chest Theft & Grief Rollback (`CoreProtect`)
```text
/co inspect                              — Right-click any chest to see who opened/took items!
/co lookup u <player> t 15m a container  — Search recent chest thefts by a player
/co rollback u <player> t 15m            — Roll back all chest thefts & block damage!
```

### Automatic Anti-Cheat -> LibertyBans Integration
When a player hits the ChestGuard violation limit OR triggers a hidden **ChestESP Honeypot Decoy**, `WildernessBoundCore` automatically executes:
```text
libertybans ban <player> 7d [ChestGuard] Automated Anti-Cheat: Chest Hacking Detected
```
