# 🏛️ Lobby Hub & FancyNpcs Guide — Wilderness Bound (Paper 26.3)

Wilderness Bound uses a dedicated void world named **`world_lobby`** (pre-wired in `bukkit.yml`, `spigot.yml`, `HLobbySpawn`, `WorldGuard`, `DeluxeMenus`, and `WildernessBoundCore`).

---

## 1. Creating & Protecting the Lobby World

1. Start the server once (`./start.sh`) — Paper + `bukkit.yml` automatically generate `world_lobby` using the built-in `VoidGen` generator!
   - *Tip:* If you prefer a custom flat/generated hub island instead of void, just build or paste your spawn build at `0.5, 65, 0.5` in `world_lobby` using WorldEdit `//paste`.
2. Teleport to `world_lobby`, stand on your spawn platform facing outward, and run in Console / in-game:
   ```text
   hlobbyspawn setspawn
   lobby setspawn
   ```
3. Apply all WorldGuard lobby protection flags (`no PvP, no break/place, no fall damage, no hunger, no item drop, permanent noon, no mobs`):
   - Run `./scripts/post-boot-setup.sh` OR paste `scripts/setup-lobby-commands.txt` into Console!

---

## 2. Lobby Navigation Hotbar & GUIs

Players joining `world_lobby` automatically receive:
- **Slot 1 (Compass) — Lobby Navigator** -> opens `/navigator` (`configs/DeluxeMenus/menus/lobby_navigator.yml`)
- **Slot 3 (Emerald) — Wilderness Money Shop** -> opens `/shop` (`EconomyShopGUI`)
- **Slot 5 (Name Tag) — Player Tags** -> opens `/tags` (`SupremeTags`)
- **Slot 7 (Dye) — Hide / Show Players** -> toggles lobby player visibility
- **Slot 9 (Grass Block) — Play Survival** -> teleports to Survival (`/warp survival`)

Plus `/lobby` or `/hub` teleports players back to the Wilderness Bound Lobby anytime, **automatically saving and restoring their Survival inventory and GameMode** (`preserve-survival-inventory: true` persisted to `lobby-inventories.yml`) and protecting Lobby Hotbar items from being moved or dropped!

---

## 3. Spawning & Customizing the 4 Lobby NPCs (`FancyNpcs`)

**FancyNpcs** (native Paper 26.3 packet-based NPC plugin — zero entity lag!) comes pre-configured with 4 glowing, look-at-player NPCs:

| NPC Name | Skin | Glow Color | Action on Click |
|---|---|---|---|
| `lobby_survival` | `MHF_Wilderness` | Green | Teleports to Wilderness Survival (`/warp survival`) |
| `lobby_shopkeeper` | `MHF_Villager` | Gold | Opens the Wilderness Money Shop (`/shop`) |
| `lobby_tags` | `MHF_Alex` | Green | Opens the Player Tags GUI (`/tags`) |
| `lobby_guide` | `MHF_Librarian` | Aqua | Prints the Wilderness Bound Server Guide & Rules |

### Adding Click Commands to NPCs (FancyNpcs)
In-game, run:
```text
/npc action add lobby_survival PLAYER_COMMAND warp survival
/npc action add lobby_shopkeeper PLAYER_COMMAND shop
/npc action add lobby_tags PLAYER_COMMAND tags
```
*(You can also edit `configs/FancyNpcs/npcs.yml` directly and run `/npc reload`!)*

### Customizing Skins to Any Minecraft Username
```text
/npc lobby_shopkeeper skin <AnyMinecraftUsername>
```
