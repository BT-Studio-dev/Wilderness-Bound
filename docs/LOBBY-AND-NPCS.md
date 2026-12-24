# 🏛️ Lobby Hub & FancyNpcs Guide — Wilderness Bound (Paper 26.3)

Wilderness Bound uses a dedicated void world named **`world_lobby`** (pre-wired in `bukkit.yml`, `spigot.yml`, `HLobbySpawn`, `WorldGuard`, `DeluxeMenus`, and `WildernessBoundCore`).

---

## 1. Pasting Your Custom `lobby.schem` Schematic (WorldEdit 7.4.7 / Paper 26.3)

1. **Rename `lobby.scheme` → `lobby.schem`**!
   - WorldEdit 7.4.7 ONLY reads `.schem` (modern Sponge schematic) or `.schematic` (legacy). A `.scheme` extension is ignored by WorldEdit!
2. **Upload `lobby.schem`** to your server's WorldEdit schematics folder:
   - **Linux / Pelican / Pterodactyl panel**: `/plugins/WorldEdit/schematics/lobby.schem`
   - **Windows**: `plugins\WorldEdit\schematics\lobby.schem`
   - *(Or drop it into this repo's `schematics/` folder and run `./scripts/setup-lobby-schematic.sh` or `.\scripts\apply-configs.ps1`!)*
3. **Reload WorldEdit** in Server Console:
   ```text
   /worldedit reload
   ```
4. **Paste `lobby` in-game** as OP in Creative mode (stand where you want the center of the build, e.g. `0, 100, 0`):
   ```text
   //schem load lobby
   //paste -a
   ```
   *(Use `-a` so air blocks in the schematic do not erase surrounding terrain.)*
5. **Set Lobby Spawn & Protect the Build** — see [`schematics/lobby-paste-commands.txt`](../schematics/lobby-paste-commands.txt) for the exact WorldGuard 7.0.22 protection flags (`pvp deny`, `build deny`, `damage deny`, `fall-damage deny`, `hunger deny`, `item-drop deny`, `time-lock 6000`, `weather-lock clear`).

---

## 2. Creating & Protecting the Lobby World

1. **Two easy ways to host your Lobby world on Paper 26.3**:
   - **Separate `world_lobby` world (recommended)**: Install **Multiverse-Core** (`/mv create world_lobby normal -t flat`) OR set `level-name=world_lobby` in `server.properties` before first boot so players spawn directly inside your pasted `lobby.schem` hub!
   - **Zero-extra-plugin Sky-Hub in `world`**: Paste `lobby.schem` at `0, 180, 0` in `world`, run `rg flag __global__ world build deny` (then allow building only in survival regions!), and run `hlobbyspawn setspawn` + `setworldspawn` at the hub center!
2. Stand on your lobby spawn platform facing outward and run in Console / in-game:
   ```text
   hlobbyspawn setspawn
   setworldspawn
   lobby setspawn
   ```
3. Apply all WorldGuard lobby protection flags (`no PvP, no break/place, no fall damage, no hunger, no item drop, permanent noon, no mobs`):
   - Run `./scripts/post-boot-setup.sh` OR paste `scripts/setup-lobby-commands.txt` / `schematics/lobby-paste-commands.txt` into Console!

---

## 3. Lobby Navigation Hotbar & GUIs

Players joining `world_lobby` automatically receive:
- **Slot 1 (Compass) — Lobby Navigator** -> opens `/navigator` (`configs/DeluxeMenus/menus/lobby_navigator.yml`)
- **Slot 3 (Emerald) — Wilderness Money Shop** -> opens `/shop` (`EconomyShopGUI`)
- **Slot 5 (Name Tag) — Player Tags** -> opens `/tags` (`SupremeTags`)
- **Slot 7 (Dye) — Hide / Show Players** -> toggles lobby player visibility
- **Slot 9 (Grass Block) — Play Survival** -> teleports to Survival (`/warp survival`)

Plus `/lobby` or `/hub` teleports players back to the Wilderness Bound Lobby anytime, **automatically saving and restoring their Survival inventory and GameMode** (`preserve-survival-inventory: true` persisted to `lobby-inventories.yml`) and protecting Lobby Hotbar items from being moved or dropped!

---

## 4. Spawning & Customizing the 4 Lobby NPCs (`FancyNpcs`)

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
