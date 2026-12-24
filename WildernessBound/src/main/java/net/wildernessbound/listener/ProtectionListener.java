package net.wildernessbound.listener;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.wildernessbound.WildernessBoundPlugin;
import net.wildernessbound.mode.Mode;
import net.wildernessbound.mode.ModeManager;
import net.wildernessbound.role.Role;
import net.wildernessbound.role.RoleManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import io.papermc.paper.event.player.AsyncChatEvent;

/**
 * Lobby protection (no damage in the lobby) and role-aware chat
 * rendering with emoji that also works for Bedrock players.
 */
public final class ProtectionListener implements Listener {

    private final WildernessBoundPlugin plugin;
    private final ModeManager modes;
    private final RoleManager roles;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public ProtectionListener(WildernessBoundPlugin plugin, ModeManager modes, RoleManager roles) {
        this.plugin = plugin;
        this.modes = modes;
        this.roles = roles;
    }

    /** No damage of any kind inside the lobby world. */
    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        var lobby = modes.world(Mode.LOBBY);
        if (lobby != null && player.getWorld().equals(lobby)) {
            event.setCancelled(true);
        }
    }

    /** Chat shows role emoji + role colour, built from components. */
    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player source = event.getPlayer();
        Role role = roles.getRole(source);
        boolean hidden = roles.isHidden(source);

        event.renderer((src, displayName, message, viewer) -> {
            var builder = net.kyori.adventure.text.Component.empty();
            if (!hidden) {
                String emoji = roles.emoji(role);
                var color = net.kyori.adventure.text.format.TextColor.fromHexString(roles.color(role));
                builder = builder.append(net.kyori.adventure.text.Component.text(emoji + " ",
                    color == null ? NamedTextColor.GRAY : color));
            }
            return builder
                .append(displayName.colorIfAbsent(NamedTextColor.GRAY))
                .append(net.kyori.adventure.text.Component.text(" » ", NamedTextColor.DARK_GRAY))
                .append(message);
        });
    }

    /** Tiny helper kept for config-driven messages elsewhere. */
    public MiniMessage mini() {
        return mini;
    }

    public WildernessBoundPlugin plugin() {
        return plugin;
    }
}
