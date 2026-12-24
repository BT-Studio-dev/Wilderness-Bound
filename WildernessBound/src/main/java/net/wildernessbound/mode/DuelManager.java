package net.wildernessbound.mode;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.wildernessbound.WildernessBoundPlugin;
import net.wildernessbound.economy.EconomyManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Duels: /duel &lt;player&gt; challenges, /duel accept | deny answers.
 * Both fighters get a kit in the duel arena; the winner receives money
 * and both players return to the lobby afterwards. Their real
 * inventories were saved under their previous mode, so nothing is lost.
 */
public final class DuelManager implements Listener {

    private final WildernessBoundPlugin plugin;
    private final ModeManager modes;
    private final EconomyManager economy;
    private final MiniMessage mini = MiniMessage.miniMessage();

    /** target uuid -> challenger uuid */
    private final Map<UUID, UUID> pending = new HashMap<>();
    /** player uuid -> opponent uuid while a duel runs */
    private final Map<UUID, UUID> active = new HashMap<>();

    public DuelManager(WildernessBoundPlugin plugin, ModeManager modes, EconomyManager economy) {
        this.plugin = plugin;
        this.modes = modes;
        this.economy = economy;
    }

    public void challenge(Player challenger, Player target) {
        if (challenger.equals(target)) {
            challenger.sendMessage(mini.deserialize("<red>You cannot duel yourself."));
            return;
        }
        if (active.containsKey(challenger.getUniqueId()) || active.containsKey(target.getUniqueId())) {
            challenger.sendMessage(mini.deserialize("<red>That player is already in a duel."));
            return;
        }
        pending.put(target.getUniqueId(), challenger.getUniqueId());
        challenger.sendMessage(mini.deserialize("<yellow>Duel sent to <white>" + target.getName()
            + "</white> - waiting for <yellow>/duel accept</yellow>."));
        target.sendMessage(mini.deserialize("<gold>⚔ <bold>" + challenger.getName()
            + "</bold> challenges you to a duel! <yellow>/duel accept</yellow> or <yellow>/duel deny</yellow>"));
    }

    public void accept(Player target) {
        UUID challengerId = pending.remove(target.getUniqueId());
        if (challengerId == null) {
            target.sendMessage(mini.deserialize("<gray>No duel request to accept."));
            return;
        }
        Player challenger = plugin.getServer().getPlayer(challengerId);
        if (challenger == null || !challenger.isOnline()) {
            target.sendMessage(mini.deserialize("<red>That player is no longer online."));
            return;
        }
        if (active.containsKey(target.getUniqueId()) || active.containsKey(challengerId)) {
            target.sendMessage(mini.deserialize("<red>Someone is already in a duel."));
            return;
        }
        if (modes.world(Mode.DUEL) == null) {
            target.sendMessage(mini.deserialize("<red>The duel arena is not ready."));
            return;
        }

        active.put(target.getUniqueId(), challengerId);
        active.put(challengerId, target.getUniqueId());

        // challenger takes pad one, target takes pad two - teleport both
        // explicitly so a leftover position (e.g. already standing in the
        // arena) can never leave a fighter on the wrong pad.
        modes.switchMode(challenger, Mode.DUEL);
        modes.switchMode(target, Mode.DUEL);
        Location padOne = modes.duelPadOne();
        if (padOne != null) {
            challenger.teleport(padOne);
        }
        Location padTwo = modes.duelPadTwo();
        if (padTwo != null) {
            target.teleport(padTwo);
        }

        String banner = "<red>⚔ <bold>DUEL</bold> <gray>- first to die loses!</gray>";
        challenger.sendMessage(mini.deserialize(banner));
        target.sendMessage(mini.deserialize(banner));
    }

    public void deny(Player target) {
        UUID challengerId = pending.remove(target.getUniqueId());
        if (challengerId == null) {
            target.sendMessage(mini.deserialize("<gray>No duel request to deny."));
            return;
        }
        Player challenger = plugin.getServer().getPlayer(challengerId);
        if (challenger != null && challenger.isOnline()) {
            challenger.sendMessage(mini.deserialize("<yellow>" + target.getName() + " denied your duel."));
        }
        target.sendMessage(mini.deserialize("<gray>Duel denied."));
    }

    public boolean inDuel(Player player) {
        return active.containsKey(player.getUniqueId());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player dead = event.getEntity();
        UUID opponentId = active.remove(dead.getUniqueId());
        if (opponentId == null) {
            return;
        }
        active.remove(opponentId);
        pending.remove(dead.getUniqueId());
        pending.remove(opponentId);

        event.setKeepInventory(false);
        dead.getInventory().clear();

        Player winner = plugin.getServer().getPlayer(opponentId);
        double reward = plugin.getConfig().getDouble("duel.reward", 50.0D);
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (winner != null && winner.isOnline()) {
                economy.deposit(winner, reward);
                winner.sendMessage(mini.deserialize("<gold>🏆 You won the duel and "
                    + economy.format(reward) + "!"));
                modes.switchMode(winner, Mode.LOBBY);
            }
            dead.sendMessage(mini.deserialize("<red>💀 You lost the duel."));
            modes.switchMode(dead, Mode.LOBBY);
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID opponentId = active.remove(player.getUniqueId());
        pending.remove(player.getUniqueId());
        if (opponentId != null) {
            active.remove(opponentId);
            Player opponent = plugin.getServer().getPlayer(opponentId);
            if (opponent != null && opponent.isOnline()) {
                opponent.sendMessage(mini.deserialize("<yellow>Your duel partner left the game."));
                opponent.getInventory().clear();
                modes.switchMode(opponent, Mode.LOBBY);
            }
        }
    }
}
