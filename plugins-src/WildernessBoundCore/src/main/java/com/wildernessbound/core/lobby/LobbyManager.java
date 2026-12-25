package com.wildernessbound.core.lobby;

import com.wildernessbound.core.WildernessBoundPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Wilderness Bound Lobby Hub Manager for Paper 26.3.
 * Handles lobby spawn teleportation, void fall rescue, adventure mode,
 * Wilderness welcome titles/actionbars, custom Lobby Hotbar items, and
 * safe Survival inventory preservation (never wipes survival gear when visiting Lobby!).
 */
public final class LobbyManager {

    public static final class SavedPlayerState {
        public final ItemStack[] inventoryContents;
        public final GameMode previousGameMode;

        public SavedPlayerState(ItemStack[] inventoryContents, GameMode previousGameMode) {
            this.inventoryContents = inventoryContents;
            this.previousGameMode = previousGameMode;
        }
    }

    private final WildernessBoundPlugin plugin;
    private final Set<UUID> hiddenPlayers = ConcurrentHashMap.newKeySet();
    private final Map<UUID, SavedPlayerState> savedInventories = new HashMap<>();
    private File inventoryStorageFile;

    public LobbyManager(WildernessBoundPlugin plugin) {
        this.plugin = plugin;
        loadSavedInventories();
        applyWorldRules();
    }

    public String getLobbyWorldName() {
        return plugin.getConfig().getString("lobby.lobby-world", "world_lobby");
    }

    public String getSurvivalWorldName() {
        return plugin.getConfig().getString("lobby.survival-world", "world");
    }

    public boolean isLobbyWorld(World world) {
        return world != null && world.getName().equalsIgnoreCase(getLobbyWorldName());
    }

    public boolean isLobbyWorld(Player player) {
        return isLobbyWorld(player.getWorld());
    }

    public Location getLobbySpawnLocation() {
        World world = Bukkit.getWorld(getLobbyWorldName());
        if (world == null) {
            world = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
        }
        if (world == null) {
            return null;
        }
        double x = plugin.getConfig().getDouble("lobby.spawn-coordinates.x", 0.5);
        double y = plugin.getConfig().getDouble("lobby.spawn-coordinates.y", 65.0);
        double z = plugin.getConfig().getDouble("lobby.spawn-coordinates.z", 0.5);
        float yaw = (float) plugin.getConfig().getDouble("lobby.spawn-coordinates.yaw", 180.0);
        float pitch = (float) plugin.getConfig().getDouble("lobby.spawn-coordinates.pitch", 0.0);
        return new Location(world, x, y, z, yaw, pitch);
    }

    public void setLobbySpawn(Location loc) {
        if (loc.getWorld() != null) {
            plugin.getConfig().set("lobby.lobby-world", loc.getWorld().getName());
        }
        plugin.getConfig().set("lobby.spawn-coordinates.x", loc.getX());
        plugin.getConfig().set("lobby.spawn-coordinates.y", loc.getY());
        plugin.getConfig().set("lobby.spawn-coordinates.z", loc.getZ());
        plugin.getConfig().set("lobby.spawn-coordinates.yaw", (double) loc.getYaw());
        plugin.getConfig().set("lobby.spawn-coordinates.pitch", (double) loc.getPitch());
        plugin.saveConfig();
    }

    public void applyWorldRules() {
        World lobby = Bukkit.getWorld(getLobbyWorldName());
        if (lobby != null) {
            if (plugin.getConfig().getBoolean("lobby.protections.prevent-weather", true)) {
                lobby.setStorm(false);
                lobby.setThundering(false);
            }
            if (plugin.getConfig().getBoolean("lobby.protections.permanent-noon", true)) {
                lobby.setTime(6000L);
            }
            lobby.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
            lobby.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
            lobby.setGameRule(GameRule.DO_MOB_SPAWNING, false);
            lobby.setGameRule(GameRule.MOB_GRIEFING, false);
        }
    }

    public void sendToLobby(Player player, boolean showWelcome) {
        if (!plugin.getConfig().getBoolean("lobby.enabled", true)) {
            return;
        }
        Location spawn = getLobbySpawnLocation();
        if (spawn == null) {
            player.sendMessage(Component.text("[Wilderness Bound] ", NamedTextColor.GREEN)
                    .append(Component.text("Lobby world not loaded yet.", NamedTextColor.RED)));
            return;
        }

        // Save survival inventory & game mode ONCE before overwriting with lobby hotbar!
        if (!isLobbyWorld(player) && plugin.getConfig().getBoolean("lobby.hotbar.preserve-survival-inventory", true)) {
            savedInventories.put(player.getUniqueId(), new SavedPlayerState(
                    cloneContents(player.getInventory().getContents()),
                    player.getGameMode()
            ));
        }

        var maxHealthAttr = player.getAttribute(Attribute.MAX_HEALTH);
        double maxHealth = maxHealthAttr != null ? maxHealthAttr.getValue() : 20.0;
        player.setHealth(Math.min(20.0, maxHealth));
        player.setFoodLevel(20);
        player.setFireTicks(0);
        player.setFallDistance(0.0f);

        if (plugin.getConfig().getBoolean("lobby.protections.enforce-adventure-mode", true)
                && !player.hasPermission("wildernessbound.lobby.build")) {
            player.setGameMode(GameMode.ADVENTURE);
        }

        player.teleport(spawn);

        if (plugin.getConfig().getBoolean("lobby.hotbar.enabled", true)) {
            giveLobbyHotbar(player);
        }

        if (showWelcome && plugin.getConfig().getBoolean("lobby.welcome.enabled", true)) {
            String rawTitle = plugin.getConfig().getString("lobby.welcome.title", "WILDERNESS BOUND");
            String rawSub = plugin.getConfig().getString("lobby.welcome.subtitle", "Welcome, %player%!")
                    .replace("%player%", player.getName());
            Title title = Title.title(
                    Component.text(rawTitle, NamedTextColor.GREEN, TextDecoration.BOLD),
                    Component.text(rawSub, NamedTextColor.GRAY),
                    Title.Times.times(Duration.ofMillis(300), Duration.ofMillis(2500), Duration.ofMillis(500))
            );
            player.showTitle(title);

            String rawBar = plugin.getConfig().getString(
                    "lobby.welcome.actionbar",
                    "Use your Navigator Compass or /warp survival to begin!"
            ).replace("%player%", player.getName());
            player.sendActionBar(Component.text(rawBar, NamedTextColor.GREEN));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.4f);
        } else {
            player.sendMessage(Component.text("Wilderness Bound » ", NamedTextColor.GREEN)
                    .append(Component.text("Teleported to the Lobby Hub!", NamedTextColor.GRAY)));
        }
    }

    public void sendToSurvival(Player player) {
        World survival = Bukkit.getWorld(getSurvivalWorldName());
        if (survival == null) {
            player.sendMessage(Component.text("[Wilderness Bound] ", NamedTextColor.GREEN)
                    .append(Component.text("Survival world is not loaded.", NamedTextColor.RED)));
            return;
        }

        player.getInventory().clear();
        SavedPlayerState saved = savedInventories.remove(player.getUniqueId());
        if (saved != null) {
            player.getInventory().setContents(cloneContents(saved.inventoryContents));
            if (!player.hasPermission("wildernessbound.lobby.build")) {
                player.setGameMode(saved.previousGameMode == GameMode.ADVENTURE ? GameMode.SURVIVAL : saved.previousGameMode);
            }
        } else if (player.getGameMode() == GameMode.ADVENTURE && !player.hasPermission("wildernessbound.lobby.build")) {
            player.setGameMode(GameMode.SURVIVAL);
        }

        player.teleport(survival.getSpawnLocation());
        player.sendMessage(Component.text("Wilderness Bound » ", NamedTextColor.GREEN)
                .append(Component.text("Entering the Wilderness Survival World!", NamedTextColor.GREEN)));
    }

    public void handleQuit(Player player) {
        hiddenPlayers.remove(player.getUniqueId());
        if (savedInventories.containsKey(player.getUniqueId())) {
            saveSavedInventories();
        }
    }

    public boolean shouldProtectHotbarMovement(Player player) {
        return isLobbyWorld(player)
                && plugin.getConfig().getBoolean("lobby.hotbar.enabled", true)
                && plugin.getConfig().getBoolean("lobby.hotbar.prevent-item-move", true)
                && !player.hasPermission("wildernessbound.lobby.build");
    }

    public void giveLobbyHotbar(Player player) {
        player.getInventory().clear();
        player.getInventory().setHeldItemSlot(0);

        ItemStack navigator = buildHotbarItem(
                Material.COMPASS,
                "Lobby Navigator",
                NamedTextColor.GREEN,
                List.of("Click to browse Worlds, Shop & Tags!")
        );
        ItemStack shop = buildHotbarItem(
                Material.EMERALD,
                "Wilderness Money Shop",
                NamedTextColor.GOLD,
                List.of("Click to Buy & Sell items for Cash!")
        );
        ItemStack tags = buildHotbarItem(
                Material.NAME_TAG,
                "Player Tags",
                NamedTextColor.DARK_GREEN,
                List.of("Click to customize your Chat & Tab Tag!")
        );
        ItemStack hide = buildHotbarItem(
                hiddenPlayers.contains(player.getUniqueId()) ? Material.LIME_DYE : Material.GRAY_DYE,
                hiddenPlayers.contains(player.getUniqueId()) ? "Players: Hidden" : "Players: Visible",
                NamedTextColor.AQUA,
                List.of("Click to toggle player visibility in Lobby!")
        );
        ItemStack survival = buildHotbarItem(
                Material.GRASS_BLOCK,
                "Play Survival",
                NamedTextColor.GREEN,
                List.of("Click to enter Wilderness Survival!")
        );

        player.getInventory().setItem(clampSlot(plugin.getConfig().getInt("lobby.hotbar.navigator-slot", 0)), navigator);
        player.getInventory().setItem(clampSlot(plugin.getConfig().getInt("lobby.hotbar.shop-slot", 2)), shop);
        player.getInventory().setItem(clampSlot(plugin.getConfig().getInt("lobby.hotbar.tags-slot", 4)), tags);
        player.getInventory().setItem(clampSlot(plugin.getConfig().getInt("lobby.hotbar.hide-players-slot", 6)), hide);
        player.getInventory().setItem(clampSlot(plugin.getConfig().getInt("lobby.hotbar.survival-slot", 8)), survival);
    }

    public void toggleHidePlayers(Player player) {
        UUID id = player.getUniqueId();
        if (hiddenPlayers.contains(id)) {
            hiddenPlayers.remove(id);
            for (Player other : Bukkit.getOnlinePlayers()) {
                player.showEntity(plugin, other);
            }
            player.sendMessage(Component.text("Wilderness Bound » ", NamedTextColor.GREEN)
                    .append(Component.text("All lobby players are now VISIBLE.", NamedTextColor.GREEN)));
        } else {
            hiddenPlayers.add(id);
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (!other.getUniqueId().equals(id) && !other.hasPermission("wildernessbound.admin")) {
                    player.hideEntity(plugin, other);
                }
            }
            player.sendMessage(Component.text("Wilderness Bound » ", NamedTextColor.GREEN)
                    .append(Component.text("All lobby players are now HIDDEN.", NamedTextColor.YELLOW)));
        }
        giveLobbyHotbar(player);
    }

    public int getNavigatorSlot() {
        return plugin.getConfig().getInt("lobby.hotbar.navigator-slot", 0);
    }

    public int getShopSlot() {
        return plugin.getConfig().getInt("lobby.hotbar.shop-slot", 2);
    }

    public int getTagsSlot() {
        return plugin.getConfig().getInt("lobby.hotbar.tags-slot", 4);
    }

    public int getHideSlot() {
        return plugin.getConfig().getInt("lobby.hotbar.hide-players-slot", 6);
    }

    public int getSurvivalSlot() {
        return plugin.getConfig().getInt("lobby.hotbar.survival-slot", 8);
    }

    private int clampSlot(int slot) {
        return Math.max(0, Math.min(8, slot));
    }

    private ItemStack[] cloneContents(ItemStack[] src) {
        ItemStack[] copy = new ItemStack[src.length];
        for (int i = 0; i < src.length; i++) {
            copy[i] = src[i] != null ? src[i].clone() : null;
        }
        return copy;
    }

    private void loadSavedInventories() {
        savedInventories.clear();
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Could not create WildernessBoundCore data folder.");
        }
        inventoryStorageFile = new File(plugin.getDataFolder(), "lobby-inventories.yml");
        if (!inventoryStorageFile.exists()) {
            return;
        }
        YamlConfiguration cfg = YamlConfiguration.loadConfiguration(inventoryStorageFile);
        ConfigurationSection root = cfg.getConfigurationSection("players");
        if (root == null) {
            return;
        }
        for (String key : root.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                @SuppressWarnings("unchecked")
                List<ItemStack> rawList = (List<ItemStack>) root.getList(key + ".contents");
                ItemStack[] contents = rawList != null ? rawList.toArray(new ItemStack[0]) : new ItemStack[41];
                GameMode gm;
                try {
                    gm = GameMode.valueOf(root.getString(key + ".gamemode", "SURVIVAL"));
                } catch (IllegalArgumentException ex) {
                    gm = GameMode.SURVIVAL;
                }
                savedInventories.put(uuid, new SavedPlayerState(contents, gm));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public void saveSavedInventories() {
        if (inventoryStorageFile == null) {
            inventoryStorageFile = new File(plugin.getDataFolder(), "lobby-inventories.yml");
        }
        YamlConfiguration cfg = new YamlConfiguration();
        for (Map.Entry<UUID, SavedPlayerState> entry : savedInventories.entrySet()) {
            String path = "players." + entry.getKey().toString();
            cfg.set(path + ".contents", Arrays.asList(entry.getValue().inventoryContents));
            cfg.set(path + ".gamemode", entry.getValue().previousGameMode.name());
        }
        try {
            cfg.save(inventoryStorageFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save lobby-inventories.yml: " + e.getMessage());
        }
    }

    private ItemStack buildHotbarItem(Material mat, String name, NamedTextColor color, List<String> loreLines) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Component.text(name, color, TextDecoration.BOLD));
            List<Component> lore = loreLines.stream()
                    .<Component>map(line -> Component.text(line, NamedTextColor.GRAY))
                    .toList();
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
