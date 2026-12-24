package net.wildernessbound.rules;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.wildernessbound.WildernessBoundPlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;

/**
 * Rule bans: /ban &lt;player&gt; &lt;xray|cheating|hacking|griefing|spam&gt; [days].
 *
 * <p>Bans are stored by name AND uuid and checked at login, which works
 * for both premium (online-mode) and offline accounts. The reason presets
 * live in the {@code bans.presets} section of config.yml.</p>
 */
public final class BanManager implements Listener {

    private final WildernessBoundPlugin plugin;
    private final MiniMessage mini = MiniMessage.miniMessage();

    private File bansFile;
    private YamlConfiguration bans;

    public BanManager(WildernessBoundPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        bansFile = new File(plugin.getDataFolder(), "bans.yml");
        bans = YamlConfiguration.loadConfiguration(bansFile);
    }

    public void save() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            return;
        }
        try {
            bans.save(bansFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save bans: " + e.getMessage());
        }
    }

    private ConfigurationSection presets() {
        return plugin.getConfig().getConfigurationSection("bans.presets");
    }

    public boolean isKnownReason(String reason) {
        ConfigurationSection presets = presets();
        return presets != null && presets.isConfigurationSection(reason.toLowerCase(Locale.ROOT));
    }

    public Set<String> reasonKeys() {
        ConfigurationSection presets = presets();
        return presets == null ? Set.of() : presets.getKeys(false);
    }

    /**
     * Ban a player by name and uuid.
     *
     * @param daysOverride -1 = use preset days, otherwise explicit days (0 = permanent)
     * @return human readable confirmation for the banner
     */
    public String ban(String targetName, UUID targetId, String reasonKey, int daysOverride,
                      String bannerName) {
        reasonKey = reasonKey.toLowerCase(Locale.ROOT);
        String path = "bans.presets." + reasonKey;
        String presetMessage = plugin.getConfig().getString(path + ".message",
            "<red>You are banned from Wilderness Bound: " + reasonKey + ".");
        int days = daysOverride >= 0
            ? daysOverride
            : plugin.getConfig().getInt(path + ".days", 0);

        long expires = days <= 0 ? 0L
            : System.currentTimeMillis() + days * 24L * 60L * 60L * 1000L;

        bans.set("entries." + targetId, null);
        bans.set("entries." + targetId + ".name", targetName);
        bans.set("entries." + targetId + ".reason", reasonKey);
        bans.set("entries." + targetId + ".message", presetMessage);
        bans.set("entries." + targetId + ".expires", expires);
        bans.set("entries." + targetId + ".by", bannerName);
        bans.set("by-name." + targetName.toLowerCase(Locale.ROOT), targetId.toString());
        save();

        String duration = days <= 0 ? "permanently" : "for " + days + " day(s)";
        return targetName + " banned " + duration + " (" + reasonKey + ") by " + bannerName;
    }

    public boolean unban(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        String idString = bans.getString("by-name." + key);
        if (idString == null) {
            return false;
        }
        bans.set("entries." + idString, null);
        bans.set("by-name." + key, null);
        save();
        return true;
    }

    private Component banMessage(Player player) {
        ConfigurationSection entries = bans.getConfigurationSection("entries");
        if (entries == null) {
            return null;
        }
        for (String key : entries.getKeys(false)) {
            String path = "entries." + key;
            String storedName = bans.getString(path + ".name", "");
            long expires = bans.getLong(path + ".expires", 0L);
            if (expires > 0 && expires < System.currentTimeMillis()) {
                bans.set("entries." + key, null);
                continue;
            }
            boolean byName = storedName.equalsIgnoreCase(player.getName());
            boolean byId = key.equalsIgnoreCase(player.getUniqueId().toString());
            if (byName || byId) {
                String message = bans.getString(path + ".message",
                    "<red>You are banned from Wilderness Bound.");
                return mini.deserialize(message + "\n<gray>Reason: <white>"
                    + bans.getString(path + ".reason", "rule break")
                    + "</white> | run /rules for the rules</gray>");
            }
        }
        return null;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onLogin(PlayerLoginEvent event) {
        Component message = banMessage(event.getPlayer());
        if (message != null) {
            event.disallow(PlayerLoginEvent.Result.KICK_BANNED, message);
        }
    }
}
