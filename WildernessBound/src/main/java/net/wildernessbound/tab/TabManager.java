package net.wildernessbound.tab;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.wildernessbound.WildernessBoundPlugin;
import net.wildernessbound.role.Role;
import net.wildernessbound.role.RoleManager;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Keeps the tab list up to date: role emoji + coloured name + hearts for
 * every player, header/footer with TPS and ping.
 *
 * <p>Everything is built from Adventure {@link Component}s instead of
 * legacy {@code §} strings - that is the fix for broken emoji in the tab
 * list ("tab emoji fix"). Emoji written as plain unicode survive the trip
 * to both the Java client and Bedrock players (Geyser maps them).</p>
 */
public final class TabManager extends BukkitRunnable {

    private static final int MAX_HEARTS = 10;

    private final WildernessBoundPlugin plugin;
    private final RoleManager roles;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public TabManager(WildernessBoundPlugin plugin, RoleManager roles) {
        this.plugin = plugin;
        this.roles = roles;
    }

    private boolean started;

    public void start() {
        if (!plugin.getConfig().getBoolean("tab.enabled", true)) {
            return;
        }
        // Deployment fix: when the TAB plugin is installed it owns the tab list
        // (header/footer, name formatting, sorting). Running both makes the rows
        // flicker and override each other, so the native list pauses automatically.
        if (Bukkit.getPluginManager().getPlugin("TAB") != null) {
            plugin.getLogger().info("TAB plugin detected - native tab list paused so the two "
                + "do not fight. TAB now shows the emoji/hearts rows (see configs/TAB/). "
                + "Uninstall TAB to fall back to the built-in tab list.");
            return;
        }
        long period = Math.max(1L, plugin.getConfig().getInt("tab.update-seconds", 2) * 20L);
        runTaskTimer(plugin, 10L, period);
        started = true;
    }

    public void stop() {
        if (started) {
            cancel();
            started = false;
        }
    }

    @Override
    public void run() {
        Component header = mini.deserialize(plugin.getConfig().getString("tab.header",
            "<green>◆ Wilderness Bound ◆</green>"));
        double[] tps = Bukkit.getTPS();
        String tpsText = String.format("%.2f", tps.length > 0 ? tps[0] : 20.0);

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendPlayerListHeader(header);

            String footerTemplate = plugin.getConfig().getString("tab.footer",
                "<gray>TPS <tps> | your ping <ping> ms</gray>");
            String footerText = footerTemplate
                .replace("<tps>", tpsText)
                .replace("<ping>", String.valueOf(player.getPing()));
            player.sendPlayerListFooter(mini.deserialize(footerText));

            player.playerListName(buildTabName(player));
        }
    }

    /** {@code emoji + role name + display name + hearts} for one player. */
    public Component buildTabName(Player player) {
        Role role = roles.getRole(player);
        boolean hidden = roles.isHidden(player);

        Component result = Component.empty();
        if (!hidden) {
            String emoji = roles.emoji(role);
            TextColor roleColor = TextColor.fromHexString(roles.color(role));
            result = result.append(Component.text(emoji + " ", roleColor == null ? NamedTextColor.GRAY : roleColor));
        }

        result = result.append(Component.text(player.getName(), NamedTextColor.WHITE));

        if (plugin.getConfig().getBoolean("tab.show-health", true)) {
            result = result.append(Component.text(" ")).append(hearts(player));
        }
        return result;
    }

    /** Up to ten hearts, coloured by remaining health - emoji safe. */
    private Component hearts(Player player) {
        double max = 20.0D;
        AttributeInstance attr = player.getAttribute(Attribute.MAX_HEALTH);
        if (attr != null && attr.getValue() > 0) {
            max = attr.getValue();
        }
        double health = Math.max(0.0D, Math.min(player.getHealth(), max));
        int full = (int) Math.ceil((health / max) * MAX_HEARTS);
        full = Math.max(0, Math.min(MAX_HEARTS, full));

        NamedTextColor color;
        double ratio = health / max;
        if (ratio > 0.6D) {
            color = NamedTextColor.GREEN;
        } else if (ratio > 0.3D) {
            color = NamedTextColor.YELLOW;
        } else {
            color = NamedTextColor.RED;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < MAX_HEARTS; i++) {
            sb.append(i < full ? '❤' : '♡');
        }
        return Component.text(sb.toString(), color);
    }
}
