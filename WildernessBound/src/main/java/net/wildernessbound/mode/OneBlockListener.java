package net.wildernessbound.mode;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.wildernessbound.WildernessBoundPlugin;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

/**
 * One Block mode: the centre block of the island regrows into the next
 * tier block when broken, with a random reward now and then. All other
 * blocks in the one block world are protected.
 */
public final class OneBlockListener implements Listener {

    private final WildernessBoundPlugin plugin;
    private final ModeManager modes;
    private final MiniMessage mini = MiniMessage.miniMessage();

    private int broken;
    /** Blocks players placed in the one block world - they may break them again. */
    private final Set<String> placed = new HashSet<>();

    public OneBlockListener(WildernessBoundPlugin plugin, ModeManager modes) {
        this.plugin = plugin;
        this.modes = modes;
        loadCount();
    }

    private static String key(Block block) {
        return block.getX() + "," + block.getY() + "," + block.getZ();
    }

    /** Remember player-placed blocks so they stay breakable (fix: you could
     *  build an island but never break anything again). */
    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Block block = event.getBlock();
        if (modes.world(Mode.ONEBLOCK) != null
            && block.getWorld().equals(modes.world(Mode.ONEBLOCK))
            && placed.add(key(block))) {
            saveCount();
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!player.getWorld().equals(modes.world(Mode.ONEBLOCK))) {
            return;
        }

        Block block = event.getBlock();
        int cx = plugin.getConfig().getInt("oneblock.center.x", 0);
        int cy = plugin.getConfig().getInt("oneblock.center.y", 64);
        int cz = plugin.getConfig().getInt("oneblock.center.z", 0);

        boolean isCentre = block.getX() == cx && block.getY() == cy && block.getZ() == cz;
        if (!isCentre) {
            if (placed.remove(key(block))) {
                saveCount();
                return; // player-built block - allowed
            }
            event.setCancelled(true);
            player.sendMessage(mini.deserialize("<gray>Only the magic centre block and your own placed blocks can be broken."));
            return;
        }

        // let the break happen, then regrow the next tier block
        plugin.getServer().getScheduler().runTask(plugin, () -> regrow(cx, cy, cz, player));
    }

    private void regrow(int cx, int cy, int cz, Player player) {
        var world = modes.world(Mode.ONEBLOCK);
        if (world == null) {
            return;
        }
        broken++;
        saveCount();

        List<String> tier = plugin.getConfig().getStringList("oneblock.tier");
        if (tier.isEmpty()) {
            tier = List.of("DIRT", "GRASS_BLOCK", "STONE", "COBBLESTONE");
        }
        int index = broken % tier.size();
        Material next;
        try {
            next = Material.valueOf(tier.get(index).toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            next = Material.STONE;
        }
        world.getBlockAt(cx, cy, cz).setType(next);

        double chance = plugin.getConfig().getDouble("oneblock.reward-chance", 0.25D);
        if (ThreadLocalRandom.current().nextDouble() < chance) {
            List<String> rewards = plugin.getConfig().getStringList("oneblock.rewards");
            if (!rewards.isEmpty()) {
                String entry = rewards.get(ThreadLocalRandom.current().nextInt(rewards.size()));
                String[] parts = entry.split(":");
                try {
                    Material material = Material.valueOf(parts[0].toUpperCase(java.util.Locale.ROOT));
                    int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
                    world.dropItemNaturally(
                        new Location(world, cx + 0.5D, cy + 1.5D, cz + 0.5D),
                        new ItemStack(material, amount));
                } catch (RuntimeException e) {
                    plugin.getLogger().warning("Bad oneblock reward: " + entry);
                }
            }
        }

        if (broken % 25 == 0) {
            player.sendMessage(mini.deserialize("<gold>⭐ One Block milestone: <yellow>" + broken
                + "</yellow> blocks broken!"));
        }
    }

    private void loadCount() {
        File file = new File(plugin.getDataFolder(), "oneblock.yml");
        if (file.exists()) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
            broken = yaml.getInt("broken", 0);
            placed.addAll(yaml.getStringList("placed"));
        }
    }

    private void saveCount() {
        File dir = plugin.getDataFolder();
        if (!dir.exists() && !dir.mkdirs()) {
            return;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("broken", broken);
        yaml.set("placed", new ArrayList<>(placed));
        try {
            yaml.save(new File(dir, "oneblock.yml"));
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save one block counter: " + e.getMessage());
        }
    }
}
