package net.wildernessbound.mode;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.wildernessbound.WildernessBoundPlugin;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/**
 * Creates and manages the five worlds (lobby, survival, pvp, duel,
 * oneblock), teleports players between them with /play and keeps a
 * separate inventory per mode so nothing is lost when switching.
 */
public final class ModeManager {

    private final WildernessBoundPlugin plugin;
    private final MiniMessage mini = MiniMessage.miniMessage();
    private final Map<Mode, World> worlds = new HashMap<>();

    /** A completely empty world - the plugin builds the platforms itself. */
    public static final class VoidGenerator extends ChunkGenerator {
        @Override
        public boolean shouldGenerateNoise() {
            return false;
        }

        @Override
        public boolean shouldGenerateSurface() {
            return false;
        }

        @Override
        public boolean shouldGenerateCaves() {
            return false;
        }

        @Override
        public boolean shouldGenerateDecorations() {
            return false;
        }

        @Override
        public boolean shouldGenerateMobs() {
            return false;
        }

        @Override
        public boolean shouldGenerateStructures() {
            return false;
        }
    }

    public ModeManager(WildernessBoundPlugin plugin) {
        this.plugin = plugin;
    }

    // ---------------------------------------------------------
    // world set-up
    // ---------------------------------------------------------

    public void setupWorlds() {
        for (Mode mode : Mode.values()) {
            worlds.put(mode, ensureWorld(mode));
        }
        StringBuilder mapping = new StringBuilder("Mode worlds:");
        for (Mode mode : Mode.values()) {
            World w = worlds.get(mode);
            mapping.append(' ').append(mode.id()).append('=')
                .append(w == null ? "MISSING" : w.getName());
        }
        plugin.getLogger().info(mapping.toString());
        World lobby = worlds.get(Mode.LOBBY);
        if (lobby != null) {
            lobby.setGameRule(GameRuleHolder.DO_MOB_SPAWNING, false);
            lobby.setGameRule(GameRuleHolder.DO_DAYLIGHT_CYCLE, false);
            lobby.setGameRule(GameRuleHolder.DO_WEATHER_CYCLE, false);
            lobby.setGameRule(GameRuleHolder.KEEP_INVENTORY, true);
            lobby.setGameRule(GameRuleHolder.PVP, false);
        }
        World duel = worlds.get(Mode.DUEL);
        if (duel != null) {
            duel.setGameRule(GameRuleHolder.DO_MOB_SPAWNING, false);
            duel.setGameRule(GameRuleHolder.PVP, true);
        }
        World one = worlds.get(Mode.ONEBLOCK);
        if (one != null) {
            one.setGameRule(GameRuleHolder.DO_MOB_SPAWNING, false);
            one.setGameRule(GameRuleHolder.PVP, false);
            one.setGameRule(GameRuleHolder.KEEP_INVENTORY, true);
        }
        World pvp = worlds.get(Mode.PVP);
        if (pvp != null) {
            pvp.setGameRule(GameRuleHolder.PVP, true);
            pvp.setGameRule(GameRuleHolder.DO_MOB_SPAWNING, false);
        }
    }

    private World ensureWorld(Mode mode) {
        String defaultName = "wb_" + mode.id();
        String name = plugin.getConfig().getString(mode.worldPath(), defaultName);

        // A mode must never resolve to a primary server world (world / world_nether /
        // world_the_end): /play would drop players into the main world instead.
        World main = Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
        if (main != null) {
            String mainName = main.getName();
            if (name.equals(mainName) || name.equals(mainName + "_nether")
                    || name.equals(mainName + "_the_end")) {
                plugin.getLogger().warning("Config " + mode.worldPath() + " = \"" + name
                    + "\" points at a primary server world - using " + defaultName + " instead.");
                name = defaultName;
            }
        }
        if (!name.equals(defaultName)) {
            plugin.getLogger().info("Mode " + mode.id() + " uses custom world \"" + name + "\".");
        }

        World existing = Bukkit.getWorld(name);
        if (existing != null) {
            // Re-assert the plugin-owned platform + spawn every boot so worlds
            // created by older builds heal instead of keeping a stale spawn.
            if (mode != Mode.SURVIVAL) {
                buildPlatform(mode, existing);
                existing.setSpawnLocation(0, platformY(mode) + 1, 0);
            }
            return existing;
        }

        WorldCreator creator = new WorldCreator(name);
        switch (mode) {
            case SURVIVAL -> creator.environment(World.Environment.NORMAL)
                .type(WorldType.NORMAL);
            default -> creator.environment(World.Environment.NORMAL)
                .type(WorldType.FLAT)
                .generator(new VoidGenerator());
        }
        World world = creator.createWorld();
        if (world == null) {
            plugin.getLogger().severe("Could not create world " + name);
            return null;
        }

        if (mode != Mode.SURVIVAL) {
            buildPlatform(mode, world);
        }
        world.setSpawnLocation(0, platformY(mode) + 1, 0);
        return world;
    }

    private int platformY(Mode mode) {
        return switch (mode) {
            case ONEBLOCK -> plugin.getConfig().getInt("oneblock.center.y", 64);
            default -> 64;
        };
    }

    /** Flat stone-brick island in the void worlds, built once at start-up. */
    private void buildPlatform(Mode mode, World world) {
        int y = platformY(mode);
        switch (mode) {
            case LOBBY -> {
                for (int x = -5; x <= 5; x++) {
                    for (int z = -5; z <= 5; z++) {
                        Material edge = (Math.abs(x) == 5 || Math.abs(z) == 5)
                            ? Material.SPRUCE_PLANKS : Material.STONE_BRICKS;
                        world.getBlockAt(x, y, z).setType(edge);
                    }
                }
                world.getBlockAt(0, y, 0).setType(Material.LODESTONE);
                world.getBlockAt(-4, y + 1, -4).setType(Material.GLOWSTONE);
                world.getBlockAt(4, y + 1, -4).setType(Material.GLOWSTONE);
                world.getBlockAt(-4, y + 1, 4).setType(Material.GLOWSTONE);
                world.getBlockAt(4, y + 1, 4).setType(Material.GLOWSTONE);
            }
            case DUEL -> {
                for (int x = -8; x <= 8; x++) {
                    for (int z = -4; z <= 4; z++) {
                        Material block = (x == -8 || x == 8 || z == -4 || z == 4)
                            ? Material.SMOOTH_STONE : Material.OBSIDIAN;
                        world.getBlockAt(x, y, z).setType(block);
                    }
                }
                world.getBlockAt(-5, y + 1, 0).setType(Material.WHITE_BED);
                world.getBlockAt(5, y + 1, 0).setType(Material.RED_BED);
            }
            case ONEBLOCK -> {
                int cx = plugin.getConfig().getInt("oneblock.center.x", 0);
                int cz = plugin.getConfig().getInt("oneblock.center.z", 0);
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        world.getBlockAt(cx + x, y, cz + z).setType(Material.DIRT);
                    }
                }
                world.getBlockAt(cx, y, cz).setType(Material.GRASS_BLOCK);
            }
            default -> {
                for (int x = -3; x <= 3; x++) {
                    for (int z = -3; z <= 3; z++) {
                        world.getBlockAt(x, y, z).setType(Material.STONE_BRICKS);
                    }
                }
            }
        }
    }

    public World world(Mode mode) {
        return worlds.get(mode);
    }

    // ---------------------------------------------------------
    // switching
    // ---------------------------------------------------------

    public Mode currentMode(Player player) {
        File file = new File(plugin.getDataFolder(), "playerdata");
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(
            new File(file, player.getUniqueId() + ".current"));
        String value = yaml.getString("mode");
        Mode mode = Mode.fromString(value);
        return mode == null ? Mode.LOBBY : mode;
    }

    /** Teleport the player to a mode and swap inventories. */
    public boolean switchMode(Player player, Mode target) {
        World world = world(target);
        if (world == null) {
            player.sendMessage(mini.deserialize("<red>The " + target.id() + " world is not ready."));
            return false;
        }

        Mode current = currentMode(player);
        if (current == target && sameWorld(player, world)) {
            player.sendMessage(mini.deserialize("<yellow>You are already in " + target.id() + "."));
            return false;
        }

        saveInventory(player, current);
        player.setGameMode(gameModeOf(target));

        if (target == Mode.DUEL) {
            player.getInventory().clear();
            giveKit(player, plugin.getConfig().getStringList("duel.kit"));
        } else if (target == Mode.LOBBY) {
            player.getInventory().clear();
        } else {
            loadInventory(player, target);
        }

        player.setHealth(player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH) != null
            ? player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH).getValue() : 20.0D);
        player.setFoodLevel(20);
        player.setFireTicks(0);

        Location spawn = spawnFor(target, world);
        player.teleport(spawn);
        setCurrent(player, target);
        player.sendMessage(mini.deserialize("<green>Welcome to <bold>" + target.id()
            + "</bold> <gray>(" + world.getName() + ")</gray><green>."));
        return true;
    }

    private boolean sameWorld(Player player, World world) {
        return player.getWorld().equals(world);
    }

    private Location spawnFor(Mode mode, World world) {
        if (mode == Mode.ONEBLOCK) {
            int cx = plugin.getConfig().getInt("oneblock.center.x", 0);
            int cz = plugin.getConfig().getInt("oneblock.center.z", 0);
            return new Location(world, cx + 0.5D, platformY(mode) + 1.0D, cz + 0.5D, 0f, 0f);
        }
        if (mode == Mode.DUEL) {
            return new Location(world, -5.5D, platformY(mode) + 1.0D, 0.5D, 90f, 0f);
        }
        if (mode == Mode.LOBBY || mode == Mode.PVP) {
            // Explicit platform centre - never trust a possibly stale world spawn.
            return new Location(world, 0.5D, platformY(mode) + 1.0D, 0.5D);
        }
        Location spawn = world.getSpawnLocation();
        spawn.add(0.5D, 0.0D, 0.5D);
        return spawn;
    }

    /** Duel arena pad for the first fighter (challenger). */
    public Location duelPadOne() {
        World world = world(Mode.DUEL);
        if (world == null) {
            return null;
        }
        return new Location(world, -5.5D, platformY(Mode.DUEL) + 1.0D, 0.5D, 90f, 0f);
    }

    /** Duel arena pad for the second fighter. */
    public Location duelPadTwo() {
        World world = world(Mode.DUEL);
        if (world == null) {
            return null;
        }
        return new Location(world, 5.5D, platformY(Mode.DUEL) + 1.0D, 0.5D, -90f, 0f);
    }

    private GameMode gameModeOf(Mode mode) {
        String name = plugin.getConfig().getString(mode.gamemodePath(), "SURVIVAL");
        try {
            return GameMode.valueOf(name.toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return GameMode.SURVIVAL;
        }
    }

    private void setCurrent(Player player, Mode mode) {
        File dir = new File(plugin.getDataFolder(), "playerdata");
        if (!dir.exists() && !dir.mkdirs()) {
            plugin.getLogger().warning("Could not create playerdata folder.");
        }
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("mode", mode.id());
        try {
            yaml.save(new File(dir, player.getUniqueId() + ".current"));
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save current mode: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------
    // per-mode inventories
    // ---------------------------------------------------------

    public void saveInventory(Player player, Mode mode) {
        File dir = new File(plugin.getDataFolder(), "playerdata");
        if (!dir.exists() && !dir.mkdirs()) {
            plugin.getLogger().warning("Could not create playerdata folder.");
        }
        YamlConfiguration yaml = new YamlConfiguration();
        PlayerInventory inv = player.getInventory();
        yaml.set("items", serializeSlotMap(inv.getContents()));
        yaml.set("armor", serializeSlotMap(inv.getArmorContents()));
        ItemStack offHand = inv.getItemInOffHand();
        yaml.set("offhand", offHand == null || offHand.getType().isAir() ? null : offHand.serialize());
        yaml.set("gamemode", player.getGameMode().name());
        try {
            yaml.save(new File(dir, player.getUniqueId() + "." + mode.id()));
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save inventory: " + e.getMessage());
        }
    }

    public void loadInventory(Player player, Mode mode) {
        File file = new File(new File(plugin.getDataFolder(), "playerdata"),
            player.getUniqueId() + "." + mode.id());
        player.getInventory().clear();
        if (!file.exists()) {
            if (mode == Mode.SURVIVAL || mode == Mode.PVP) {
                giveKit(player, starterKit(mode));
            }
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        player.getInventory().setContents(deserializeSlots(yaml.getList("items"), 41));
        player.getInventory().setArmorContents(deserializeSlots(yaml.getList("armor"), 4));

        Object off = yaml.get("offhand");
        if (off instanceof Map<?, ?> offMap) {
            ItemStack offHand = deserialize(offMap);
            if (offHand != null) {
                player.getInventory().setItemInOffHand(offHand);
            }
        }
    }

    /**
     * Serialises slots as {"slot": index, "item": {...}} so empty slots do
     * not shift the positions when the file is read back.
     */
    private List<Map<String, Object>> serializeSlotMap(ItemStack[] items) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < items.length; i++) {
            ItemStack item = items[i];
            if (item == null || item.getType().isAir()) {
                continue;
            }
            Map<String, Object> entry = new HashMap<>();
            entry.put("slot", i);
            entry.put("item", item.serialize());
            list.add(entry);
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private ItemStack[] deserializeSlots(List<?> entries, int size) {
        ItemStack[] result = new ItemStack[size];
        for (Object element : entries) {
            if (!(element instanceof Map<?, ?> entryRaw)) {
                continue;
            }
            Map<String, Object> entry = (Map<String, Object>) entryRaw;
            try {
                int slot = ((Number) entry.get("slot")).intValue();
                Object raw = entry.get("item");
                if (slot >= 0 && slot < size && raw instanceof Map<?, ?> map) {
                    result[slot] = ItemStack.deserialize((Map<String, Object>) map);
                }
            } catch (RuntimeException e) {
                plugin.getLogger().warning("Could not restore saved item: " + e.getMessage());
            }
        }
        return result;
    }

    private List<String> starterKit(Mode mode) {
        if (mode == Mode.PVP) {
            return List.of("IRON_SWORD", "IRON_HELMET", "IRON_CHESTPLATE", "IRON_LEGGINGS",
                "IRON_BOOTS", "COOKED_BEEF:16", "BOW", "ARROW:16");
        }
        return List.of("WOODEN_PICKAXE", "WOODEN_AXE", "WOODEN_SWORD", "BREAD:16", "TORCH:16");
    }

    public void giveKit(Player player, List<String> kit) {
        player.getInventory().clear();
        for (String entry : kit) {
            String[] parts = entry.split(":");
            try {
                Material material = Material.valueOf(parts[0].toUpperCase(java.util.Locale.ROOT));
                int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
                player.getInventory().addItem(new ItemStack(material, amount));
            } catch (RuntimeException e) {
                plugin.getLogger().warning("Bad kit entry: " + entry);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private ItemStack deserialize(Map<?, ?> map) {
        if (map == null) {
            return null;
        }
        try {
            return ItemStack.deserialize((Map<String, Object>) map);
        } catch (RuntimeException e) {
            plugin.getLogger().warning("Could not read saved item: " + e.getMessage());
        }
        return null;
    }

    /** Save every online player's inventory for their current mode. */
    public void saveAllOnline() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            saveInventory(player, currentMode(player));
        }
    }

    /** Restore a returning player into their previous mode. */
    public void restoreOnJoin(Player player) {
        Mode mode = currentMode(player);
        World world = world(mode);
        if (world == null) {
            mode = Mode.LOBBY;
            world = world(mode);
            if (world == null) {
                return;
            }
        }
        player.setGameMode(gameModeOf(mode));
        if (mode == Mode.LOBBY || mode == Mode.DUEL) {
            player.getInventory().clear();
        } else {
            loadInventory(player, mode);
        }
        Location spawn = spawnFor(mode, world);
        player.teleport(spawn);
    }

    /** Small helper so we do not import every GameRule constant at use sites. */
    private static final class GameRuleHolder {
        static final org.bukkit.GameRule<Boolean> DO_MOB_SPAWNING = org.bukkit.GameRule.DO_MOB_SPAWNING;
        static final org.bukkit.GameRule<Boolean> DO_DAYLIGHT_CYCLE = org.bukkit.GameRule.DO_DAYLIGHT_CYCLE;
        static final org.bukkit.GameRule<Boolean> DO_WEATHER_CYCLE = org.bukkit.GameRule.DO_WEATHER_CYCLE;
        static final org.bukkit.GameRule<Boolean> KEEP_INVENTORY = org.bukkit.GameRule.KEEP_INVENTORY;
        static final org.bukkit.GameRule<Boolean> PVP = org.bukkit.GameRule.PVP;

        private GameRuleHolder() {
        }
    }

    public Component modeName(Mode mode) {
        return Component.text(mode.id().toUpperCase(java.util.Locale.ROOT), NamedTextColor.GREEN);
    }
}
