# 🏛️ Wilderness Bound — Lobby Schematics (`lobby.schem`)

Drop your WorldEdit lobby schematic file in this folder (`schematics/lobby.schem`) and run:

```bash
./scripts/apply-configs.sh
# or automatically fix 'lobby.scheme' -> 'lobby.schem' & copy to WorldEdit:
./scripts/setup-lobby-schematic.sh
```

Or on Windows PowerShell:

```powershell
.\scripts\apply-configs.ps1
```

## ⚠️ Important Filename Rule (WorldEdit 7.4.7 on Paper 26.3)

WorldEdit **ONLY** loads schematic files ending in **`.schem`** (modern Sponge format) or **`.schematic`** (legacy format).

- ❌ `lobby.scheme` — WorldEdit will **NOT** see this file!
- ✅ `lobby.schem` — **Rename `lobby.scheme` → `lobby.schem`**!

### Exact Server Path
- **Linux / Pelican / Pterodactyl Panel**: `/plugins/WorldEdit/schematics/lobby.schem`
- **Windows**: `plugins\WorldEdit\schematics\lobby.schem`

### How to Paste & Protect Your Lobby In-Game (WorldEdit 7.4.7)
1. Ensure `lobby.schem` is inside `/plugins/WorldEdit/schematics/lobby.schem`.
2. In Server Console, run:
   ```text
   /worldedit reload
   ```
3. Join your server as OP in **Creative mode**, stand where you want the center of your lobby (e.g., `0, 100, 0` in `world_lobby`), and run:
   ```text
   //schem load lobby
   //paste -a
   ```
   *(Tip: `-a` skips air blocks so it won't accidentally erase surrounding blocks.)*
4. Stand on your lobby spawn platform facing forward and run:
   ```text
   hlobbyspawn setspawn
   setworldspawn
   lobby setspawn
   ```
5. Protect the entire pasted lobby with **WorldGuard 7.0.22** (no breaking, placing, PvP, fall damage, hunger, or item drop) — see [`lobby-paste-commands.txt`](lobby-paste-commands.txt) for the full copy-paste command list!
