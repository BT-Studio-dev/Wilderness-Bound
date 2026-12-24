package net.wildernessbound.rules;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.wildernessbound.WildernessBoundPlugin;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

/**
 * Server rules (no xray / no cheating / no hacking ...) - shown with
 * /rules and broadcast once to every new player.
 */
public final class RulesManager implements Listener {

    private final WildernessBoundPlugin plugin;
    private final MiniMessage mini = MiniMessage.miniMessage();
    private final Set<UUID> seen = ConcurrentHashMap.newKeySet();

    private File seenFile;

    public RulesManager(WildernessBoundPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        seenFile = new File(plugin.getDataFolder(), "rules-seen.yml");
        seen.clear();
        if (seenFile.exists()) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(seenFile);
            for (String key : yaml.getKeys(false)) {
                try {
                    seen.add(UUID.fromString(key));
                } catch (IllegalArgumentException ignored) {
                    // skip broken entries
                }
            }
        }
    }

    public void save() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            return;
        }
        YamlConfiguration yaml = new YamlConfiguration();
        for (UUID id : seen) {
            yaml.set(id.toString(), true);
        }
        try {
            yaml.save(seenFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save rules state: " + e.getMessage());
        }
    }

    /** Send the whole rule book to one player. */
    public void showRules(Player player) {
        player.sendMessage(Component.empty());
        player.sendMessage(mini.deserialize("<gold><bold>📜 Wilderness Bound - Rules</bold></gold>"));
        player.sendMessage(Component.empty());
        for (String line : lines()) {
            player.sendMessage(mini.deserialize(line));
        }
        player.sendMessage(Component.empty());
        player.sendMessage(mini.deserialize("<gray>Breaking a rule = ban. Staff use /ban with reason "
            + "<white>xray</white>, <white>cheating</white> or <white>hacking</white>."));
        player.sendMessage(Component.empty());
    }

    private List<String> lines() {
        List<String> configured = plugin.getConfig().getStringList("rules");
        if (configured.isEmpty()) {
            return List.of("<gray>No rules configured.</gray>");
        }
        return configured;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (seen.contains(player.getUniqueId())) {
            return;
        }
        seen.add(player.getUniqueId());
        save();
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            player.sendMessage(Component.text("Welcome to Wilderness Bound!",
                NamedTextColor.GREEN));
            showRules(player);
        });
    }
}
