package net.wildernessbound.role;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.wildernessbound.WildernessBoundPlugin;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

/**
 * Stores roles (player / helper / moderator / admin) and which players
 * have their role hidden from the tab list.
 */
public final class RoleManager {

    private final WildernessBoundPlugin plugin;
    private final Map<UUID, Role> roles = new HashMap<>();
    private final Map<UUID, String> names = new HashMap<>();
    private final Set<UUID> hidden = new HashSet<>();
    /** LuckPerms groups we already made sure exist this session. */
    private final Set<String> ensuredGroups = new HashSet<>();

    private File rolesFile;
    private File hiddenFile;

    public RoleManager(WildernessBoundPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        rolesFile = new File(plugin.getDataFolder(), "roles.yml");
        hiddenFile = new File(plugin.getDataFolder(), "hidden.yml");
        roles.clear();
        names.clear();
        hidden.clear();

        if (rolesFile.exists()) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(rolesFile);
            for (String key : yaml.getKeys(false)) {
                try {
                    UUID id = UUID.fromString(key);
                    roles.put(id, Role.fromString(yaml.getString(key)));
                } catch (IllegalArgumentException ignored) {
                    // skip broken entries
                }
            }
        }
        if (hiddenFile.exists()) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(hiddenFile);
            for (String key : yaml.getKeys(false)) {
                try {
                    hidden.add(UUID.fromString(key));
                } catch (IllegalArgumentException ignored) {
                    // skip broken entries
                }
            }
        }
    }

    public void save() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder.");
        }
        YamlConfiguration rolesYaml = new YamlConfiguration();
        for (Map.Entry<UUID, Role> e : roles.entrySet()) {
            rolesYaml.set(e.getKey().toString(), e.getValue().id());
        }
        YamlConfiguration hiddenYaml = new YamlConfiguration();
        for (UUID id : hidden) {
            hiddenYaml.set(id.toString(), true);
        }
        try {
            rolesYaml.save(rolesFile);
            hiddenYaml.save(hiddenFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save roles: " + e.getMessage());
        }
    }

    /** Role of a player, defaults to {@link Role#PLAYER}. */
    public Role getRole(Player player) {
        return roles.getOrDefault(player.getUniqueId(), Role.PLAYER);
    }

    public Role getRole(UUID id) {
        return roles.getOrDefault(id, Role.PLAYER);
    }

    public void setRole(Player player, Role role) {
        roles.put(player.getUniqueId(), role);
        names.put(player.getUniqueId(), player.getName());
        save();
        syncLuckPerms(player.getName(), role);
    }

    /**
     * Deployment fix: mirror the role into LuckPerms as the player's primary
     * group so TAB's group sorting (GROUPS:admin,moderator,helper,player) is
     * always in sync - no manual {@code lp user ... parent set} needed.
     */
    private void syncLuckPerms(String name, Role role) {
        if (Bukkit.getPluginManager().getPlugin("LuckPerms") == null) {
            return;
        }
        try {
            // create the group first (once per session) so first-time joins
            // never fail with "unknown group" if the admin skipped the setup step
            if (ensuredGroups.add(role.id())) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                    "lp group " + role.id() + " create");
            }
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                "lp user " + name + " parent set " + role.id());
        } catch (Exception ex) {
            plugin.getLogger().warning("Could not sync LuckPerms group for "
                + name + ": " + ex.getMessage());
        }
    }

    /** Remember the name of an offline player so /role get works. */
    public void rememberName(UUID id, String name) {
        names.put(id, name);
    }

    public Map<UUID, Role> allRoles() {
        return roles;
    }

    public boolean isHidden(Player player) {
        return hidden.contains(player.getUniqueId());
    }

    public void hide(Player player) {
        hidden.add(player.getUniqueId());
        save();
    }

    public void unhide(Player player) {
        hidden.remove(player.getUniqueId());
        save();
    }

    public Set<UUID> hiddenPlayers() {
        return hidden;
    }

    /** Emoji for a role from config, never empty (tab is emoji for all). */
    public String emoji(Role role) {
        String path = "tab.role-emojis." + role.id();
        String emoji = plugin.getConfig().getString(path);
        if (emoji == null || emoji.isBlank()) {
            emoji = switch (role) {
                case PLAYER -> "🔹";
                case HELPER -> "🍀";
                case MODERATOR -> "⚔";
                case ADMIN -> "⭐";
            };
        }
        return emoji;
    }

    /** Role colour as hex string, e.g. "#ffb300". */
    public String color(Role role) {
        String path = "tab.role-colors." + role.id();
        String color = plugin.getConfig().getString(path);
        if (color == null || color.isBlank()) {
            color = switch (role) {
                case PLAYER -> "#9e9e9e";
                case HELPER -> "#66bb6a";
                case MODERATOR -> "#26c6da";
                case ADMIN -> "#ffb300";
            };
        }
        return color;
    }
}
