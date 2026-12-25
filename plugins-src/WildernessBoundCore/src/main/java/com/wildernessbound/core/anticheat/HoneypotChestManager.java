package com.wildernessbound.core.anticheat;

import com.wildernessbound.core.WildernessBoundPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.*;

/**
 * Manages hidden ChestESP / X-Ray Honeypot Decoy Chests persisted in honeypots.yml.
 *
 * Staff sneak + right-click a chest with /wb honeypot add mode (or target a chest) to register it.
 * Legit players walking nearby never interact with buried decoy chests, while ChestESP / StorageESP /
 * X-Ray hackers who detect and open/break them are flagged immediately!
 */
public final class HoneypotChestManager {

    public record BlockPos(String world, int x, int y, int z) {
        public String key() {
            return world + ":" + x + ":" + y + ":" + z;
        }
    }

    private final WildernessBoundPlugin plugin;
    private final NamespacedKey honeypotKey;
    private final Map<String, BlockPos> honeypots = new LinkedHashMap<>();
    private final Set<UUID> pendingPlacementStaff = new HashSet<>();
    private File storageFile;

    public HoneypotChestManager(WildernessBoundPlugin plugin) {
        this.plugin = plugin;
        this.honeypotKey = new NamespacedKey(plugin, "honeypot_decoy");
        loadHoneypots();
    }

    public void loadHoneypots() {
        honeypots.clear();
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder.");
        }
        storageFile = new File(plugin.getDataFolder(), "honeypots.yml");
        if (!storageFile.exists()) {
            try {
                YamlConfiguration blank = new YamlConfiguration();
                blank.options().setHeader(List.of(
                        "Wilderness Bound — Hidden ChestESP / X-Ray Honeypot Decoy Chests",
                        "Add buried decoy chests with /wb honeypot add and right-click a chest."
                ));
                blank.createSection("honeypots");
                blank.save(storageFile);
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create honeypots.yml: " + e.getMessage());
            }
            return;
        }

        FileConfiguration cfg = YamlConfiguration.loadConfiguration(storageFile);
        ConfigurationSection sec = cfg.getConfigurationSection("honeypots");
        if (sec != null) {
            for (String key : sec.getKeys(false)) {
                String world = sec.getString(key + ".world");
                int x = sec.getInt(key + ".x");
                int y = sec.getInt(key + ".y");
                int z = sec.getInt(key + ".z");
                if (world != null) {
                    BlockPos pos = new BlockPos(world, x, y, z);
                    honeypots.put(pos.key(), pos);
                }
            }
        }
    }

    public void saveHoneypots() {
        if (storageFile == null) {
            storageFile = new File(plugin.getDataFolder(), "honeypots.yml");
        }
        YamlConfiguration cfg = new YamlConfiguration();
        int idx = 1;
        for (BlockPos pos : honeypots.values()) {
            String path = "honeypots.trap_" + idx;
            cfg.set(path + ".world", pos.world());
            cfg.set(path + ".x", pos.x());
            cfg.set(path + ".y", pos.y());
            cfg.set(path + ".z", pos.z());
            idx++;
        }
        try {
            cfg.save(storageFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save honeypots.yml: " + e.getMessage());
        }
    }

    public void enablePlacementMode(Player staff) {
        pendingPlacementStaff.add(staff.getUniqueId());
    }

    public void disablePlacementMode(Player staff) {
        pendingPlacementStaff.remove(staff.getUniqueId());
    }

    public boolean isInPlacementMode(Player player) {
        return pendingPlacementStaff.contains(player.getUniqueId());
    }

    public boolean addHoneypot(Block block, Player creator) {
        Location loc = block.getLocation();
        if (loc.getWorld() == null) {
            return false;
        }
        BlockPos pos = new BlockPos(loc.getWorld().getName(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        honeypots.put(pos.key(), pos);

        // Tag the block's PersistentDataContainer as an extra secondary check
        if (block.getState() instanceof org.bukkit.block.TileState tileState) {
            PersistentDataContainer pdc = tileState.getPersistentDataContainer();
            pdc.set(honeypotKey, PersistentDataType.BYTE, (byte) 1);
            tileState.update(true, false);
        }

        saveHoneypots();
        creator.sendMessage(Component.text("[ChestGuard] ", NamedTextColor.GREEN)
                .append(Component.text("Registered hidden ChestESP Honeypot Chest at "
                        + pos.world() + " " + pos.x() + ", " + pos.y() + ", " + pos.z() + "!", NamedTextColor.GREEN)));
        return true;
    }

    public boolean removeHoneypot(Block block) {
        Location loc = block.getLocation();
        if (loc.getWorld() == null) {
            return false;
        }
        BlockPos pos = new BlockPos(loc.getWorld().getName(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        boolean removed = honeypots.remove(pos.key()) != null;
        if (removed) {
            saveHoneypots();
        }
        return removed;
    }

    public boolean isHoneypotBlock(Block block) {
        Location loc = block.getLocation();
        if (loc.getWorld() == null) {
            return false;
        }
        BlockPos pos = new BlockPos(loc.getWorld().getName(), loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        if (honeypots.containsKey(pos.key())) {
            return true;
        }
        if (block.getState() instanceof org.bukkit.block.TileState tileState) {
            Byte val = tileState.getPersistentDataContainer().get(honeypotKey, PersistentDataType.BYTE);
            return val != null && val == 1;
        }
        return false;
    }

    public List<BlockPos> getAllHoneypots() {
        return List.copyOf(honeypots.values());
    }

    public int getCount() {
        return honeypots.size();
    }
}
