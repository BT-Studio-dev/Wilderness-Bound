# 🎬 CraftedCroix 5 YouTube Tutorials — Configured for Wilderness Bound

All 5 tutorial videos you linked have been translated into ready-to-run **Paper 26.3** configs tailored to **Wilderness Bound** (emerald `#2ECC71`, pine `#14532D`, mint `#82E0AA`, and wilderness gold `#D4AF37`).

---

## 1️⃣ Animated Scoreboard Tutorial (`uC8HJOiiQDY`)
**Video:** [Design an Awesome SCOREBOARD for your Minecraft Server!](https://www.youtube.com/watch?v=uC8HJOiiQDY)  
**Configured in:** `configs/TAB/config.yml` & `configs/TAB/animations.yml`

| Tutorial Feature | Wilderness Bound Implementation |
|---|---|
| Enable TAB Scoreboard + toggle command | `scoreboard.enabled: true`, `toggle-command: sb` (`/sb`) |
| Animated RGB small-font Title | `%animation:scoreboard_logo%` (`ᴡɪʟᴅᴇʀɴᴇss ʙᴏᴜɴᴅ` 16-frame emerald→mint→gold wave) |
| Animated Divider Bar | `%animation:bar%` (strikethrough spaces `&8&m   &r` animated forest-gray) |
| Player Local Time & Day | `%localtime_time_simple_date_format_E% &8| &f%localtime_time%` (install `LocalTime` via `/papi ecloud download LocalTime` — done automatically by `post-boot-setup.sh`!) |
| Bold Hex Player Name | `&#2ECC71&l%player%` |
| Ping & Rank | `%ping%ᴍꜱ` and `%luckperms_prefix%` |
| Stats + Unicode Symbols | `⚔ ᴋɪʟʟꜱ` (`%statistic_player_kills%`), `☠ ᴅᴇᴀᴛʜꜱ` (`%statistic_deaths%`), `⌚ ᴘʟᴀʏᴛɪᴍᴇ`, `✦ ʙᴀʟᴀɴᴄᴇ` (`$%vault_eco_balance_fixed%`) |
| Rotating Server Info | `%animation:server_info%` cycling IP, Discord, Store, Edition every 3s |

---

## 2️⃣ Rank Icons Tutorial (`SwdAWUE18c4`)
**Video:** [Add RANK ICONS to your Minecraft Server! Super Easy + Free Method!](https://www.youtube.com/watch?v=SwdAWUE18c4)  
**Configured in:** `resource-pack/wilderness-bound-ranks.zip`, `configs/LPC/config.yml`, `scripts/setup-luckperms-commands.txt`

- **Method 2 (Free — Nautical-Ranks style) — Ready Out of the Box!**
  - We built a complete Minecraft **26.3 (format `97.1`)** Resource Pack at `resource-pack/wilderness-bound-ranks.zip` containing 8 crisp custom pixel-art rank icons (`\uE001` Owner Crown through `\uE008` Member Sprout)!
  - Upload `resource-pack/wilderness-bound-ranks.zip` over HTTPS and set `resource-pack=` + `resource-pack-sha1=15f769d08e95bb608201ff743f2a880cf2ef7b59` in `server.properties`.
  - Works in **Java Edition AND Bedrock (Geyser)**!
- **Method 1 (Optional Paid Upgrade — ItemsAdder + BetterRanks):**
  - If you later purchase ItemsAdder, set rank prefixes via `lp group <rank> meta setprefix 10 "%img_<rank>%&r &#2ECC71"` or paste the glyph from `/ie :mod:` just like in the video.
- **No-Resource-Pack Fallback:**
  - If you want crisp icons even without a resource pack, replace `\uE001`..`\uE008` in `scripts/setup-luckperms-commands.txt` with native Minecraft Unicode: `★ Owner`, `⚔ Admin`, `✦ Mod`, `✚ Helper`, `⚒ Builder`, `♦ VIP`, `▲ Explorer`, `• Member`.
- **Chat Formatting (LPC):**
  - `configs/LPC/config.yml` formats chat cleanly as `{prefix}&r%supremetags_tag%&r {username-color}{name}&8: {message-color}{message}` (with `enforce-secure-profile=false` in `server.properties`!).

---

## 3️⃣ Player Tags with SupremeTags (`kAjdRzWNcPc`)
**Video:** [Add PLAYER TAGS to Minecraft with Supreme Tags!](https://www.youtube.com/watch?v=kAjdRzWNcPc)  
**Configured in:** `configs/SupremeTags/config.yml`, `configs/SupremeTags/tags.yml`, `configs/LPC/config.yml`, `configs/TAB/groups.yml`

- Uses the newly **100% Free Modrinth edition of SupremeTags** + **NBT-API** + **PlaceholderAPI**.
- `none-output: " "` is configured so players without a tag NEVER display ugly `None` or trailing double spaces!
- Pre-loaded 8 Wilderness Bound tags in `tags.yml`:
  - `Wanderer` (free default), `Woodsman`, `Ranger`, `Hunter`, `Miner` (buyable in `/tags` GUI with Vault money!)
  - `Trailblazer` (premium gold), `Wildfire` (animated 4-frame glowing gradient!), `Founder` (owner/staff)
- Personal player-created tags enabled with banned-word filter & border GUI layout.
- `%supremetags_tag%` is already wired right after `&r` in BOTH `configs/LPC/config.yml` (chat) and `configs/TAB/groups.yml` (tablist + nametags)!

---

## 4️⃣ Animated Tablist Tutorial (`HDxpVD3MRwk`)
**Video:** [Make an Awesome ANIMATED TABLIST! TAB Plugin Tutorial](https://www.youtube.com/watch?v=HDxpVD3MRwk)  
**Configured in:** `configs/TAB/config.yml`, `configs/TAB/animations.yml`, `configs/TAB/groups.yml`

- Sleek dark strikethrough dividers top & bottom (`&8&m ... &r`).
- Animated gradient small-font server header (`%animation:tab_logo%`).
- Rotating top info (`%animation:top_info%`, 3000ms) alternating `ʏᴏᴜʀ ᴘɪɴɢ : %ping%ᴍꜱ`, `ᴏɴʟɪɴᴇ ᴘʟᴀʏᴇʀꜱ : %online%`, and `ᴡᴏʀʟᴅ : %world_name%`.
- Footer with small-font labels + smooth animated RGB gradients for `store.wildernessbound.gg` and `discord.gg/wildernessbound` (quoted cleanly in YAML so `/` slashes render properly!).
- Dedicated Lobby tablist override under `header-footer.per-world.world_lobby`.

---

## 5️⃣ Sort Tablist Tutorial (`Q3MmPoklnQI`)
**Video:** [How to Sort your Tablist! TAB Plugin Tutorial](https://www.youtube.com/watch?v=Q3MmPoklnQI)  
**Configured in:** `configs/TAB/config.yml`, `scripts/setup-luckperms-commands.txt`

- In `configs/TAB/config.yml`:
  ```yaml
  sorting:
    enabled: true
    sorting-types:
      - "GROUPS:owner,admin,moderator,helper,builder,vip,explorer,default"
      - "TAB_COMPLETION:owner,admin,moderator,helper,builder,vip,explorer,default"
      - "ALPHABETICAL"
    assign-groups-by-permission: true
    primary-group-finding-list:
      - owner
      - admin
      - moderator
      - helper
      - builder
      - vip
      - explorer
      - default
  ```
- In `scripts/setup-luckperms-commands.txt`, EVERY group receives its exact `tab.group.<rank> true` permission AND explicitly sets `tab.group.* false` (exact warning from the video for Owner/Admin wildcard `*` permissions so OPs sort at the very top!).
