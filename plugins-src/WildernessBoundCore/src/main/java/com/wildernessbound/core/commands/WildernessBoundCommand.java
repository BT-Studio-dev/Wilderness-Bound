package com.wildernessbound.core.commands;

import com.wildernessbound.core.WildernessBoundPlugin;
import com.wildernessbound.core.anticheat.ChestGuardManager;
import com.wildernessbound.core.anticheat.HoneypotChestManager;
import com.wildernessbound.core.lobby.LobbyManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Handles /wb (/wildernessbound), /lobby (/hub), and /wb ac anti-cheat commands.
 */
public final class WildernessBoundCommand implements CommandExecutor, TabCompleter {

    private final WildernessBoundPlugin plugin;
    private final ChestGuardManager chestGuard;
    private final HoneypotChestManager honeypotManager;
    private final LobbyManager lobbyManager;

    public WildernessBoundCommand(WildernessBoundPlugin plugin,
                                  ChestGuardManager chestGuard,
                                  HoneypotChestManager honeypotManager,
                                  LobbyManager lobbyManager) {
        this.plugin = plugin;
        this.chestGuard = chestGuard;
        this.honeypotManager = honeypotManager;
        this.lobbyManager = lobbyManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {
        String cmd = command.getName().toLowerCase();
        if (cmd.equals("lobby") || cmd.equals("hub") || cmd.equals("l")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can teleport to the Wilderness Bound lobby.");
                return true;
            }
            if (args.length >= 1 && args[0].equalsIgnoreCase("setspawn")) {
                if (!player.hasPermission("wildernessbound.lobby.setspawn") && !player.hasPermission("wildernessbound.admin")) {
                    player.sendMessage(Component.text("No permission.", NamedTextColor.RED));
                    return true;
                }
                lobbyManager.setLobbySpawn(player.getLocation());
                player.sendMessage(Component.text("Wilderness Bound » ", NamedTextColor.GREEN)
                        .append(Component.text("Lobby spawn updated to your current location!", NamedTextColor.GREEN)));
                return true;
            }
            if (!player.hasPermission("wildernessbound.lobby.use") && !player.hasPermission("wildernessbound.admin")) {
                player.sendMessage(Component.text("No permission.", NamedTextColor.RED));
                return true;
            }
            lobbyManager.sendToLobby(player, false);
            return true;
        }

        // /wb command
        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sendStatus(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("setlobbyspawn")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Run /wb setlobbyspawn in-game at the desired lobby spawn.");
                return true;
            }
            if (!player.hasPermission("wildernessbound.lobby.setspawn") && !player.hasPermission("wildernessbound.admin")) {
                player.sendMessage(Component.text("No permission.", NamedTextColor.RED));
                return true;
            }
            lobbyManager.setLobbySpawn(player.getLocation());
            player.sendMessage(Component.text("Wilderness Bound » ", NamedTextColor.GREEN)
                    .append(Component.text("Lobby spawn updated to your current location!", NamedTextColor.GREEN)));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("wildernessbound.admin")) {
                sender.sendMessage(Component.text("No permission.", NamedTextColor.RED));
                return true;
            }
            plugin.reloadAll();
            sender.sendMessage(Component.text("WildernessBoundCore configuration reloaded!", NamedTextColor.GREEN));
            return true;
        }

        if (args[0].equalsIgnoreCase("honeypot") || args[0].equalsIgnoreCase("hp")) {
            handleHoneypot(sender, args);
            return true;
        }

        if (args[0].equalsIgnoreCase("ac") || args[0].equalsIgnoreCase("chestguard")) {
            handleAntiCheat(sender, args);
            return true;
        }

        sendHelp(sender);
        return true;
    }

    private void handleAntiCheat(CommandSender sender, String[] args) {
        if (!sender.hasPermission("wildernessbound.chestguard.admin")
                && !sender.hasPermission("wildernessbound.chestguard.alerts")) {
            sender.sendMessage(Component.text("No permission.", NamedTextColor.RED));
            return;
        }
        if (args.length < 2) {
            sendAcHelp(sender);
            return;
        }
        String sub = args[1].toLowerCase();
        if (sub.equals("alerts") || sub.equals("toggle")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Console always logs ChestGuard alerts.");
                return;
            }
            boolean enabled = chestGuard.toggleAlerts(player);
            sender.sendMessage(Component.text("[WB-ChestGuard] ", NamedTextColor.GREEN)
                    .append(Component.text("Live alerts " + (enabled ? "ENABLED" : "DISABLED") + ".",
                            enabled ? NamedTextColor.GREEN : NamedTextColor.YELLOW)));
            return;
        }
        if (sub.equals("vl") || sub.equals("check") || sub.equals("inspect")) {
            if (args.length < 3) {
                sender.sendMessage(Component.text("Usage: /wb ac " + sub + " <player>", NamedTextColor.YELLOW));
                return;
            }
            Player target = Bukkit.getPlayerExact(args[2]);
            if (target == null) {
                sender.sendMessage(Component.text("Player not online: " + args[2], NamedTextColor.RED));
                return;
            }
            int vl = chestGuard.getViolationLevel(target.getUniqueId());
            ChestGuardManager.LootProfile p = chestGuard.getProfile(target.getUniqueId());
            sender.sendMessage(Component.text("--- ChestGuard Inspection: " + target.getName() + " ---", NamedTextColor.GREEN));
            sender.sendMessage(Component.text("Current VL: " + vl + " | Total Flags: " + p.totalFlags, NamedTextColor.YELLOW));
            sender.sendMessage(Component.text("Last Detail: " + p.lastDetail, NamedTextColor.GRAY));
            return;
        }
        if (sub.equals("reset") || sub.equals("clear")) {
            if (args.length >= 3) {
                Player target = Bukkit.getPlayerExact(args[2]);
                if (target != null) {
                    chestGuard.clearProfile(target.getUniqueId());
                    sender.sendMessage(Component.text("Cleared ChestGuard VL for " + target.getName(), NamedTextColor.GREEN));
                } else {
                    sender.sendMessage(Component.text("Player not found: " + args[2], NamedTextColor.RED));
                }
            } else {
                chestGuard.clearAll();
                sender.sendMessage(Component.text("Cleared all ChestGuard violation records.", NamedTextColor.GREEN));
            }
            return;
        }
        if (sub.equals("vls") || sub.equals("list")) {
            Map<java.util.UUID, Integer> all = chestGuard.getAllViolationLevels();
            sender.sendMessage(Component.text("Active ChestGuard VLs (" + all.size() + "):", NamedTextColor.GREEN));
            for (Map.Entry<java.util.UUID, Integer> e : all.entrySet()) {
                String name = Bukkit.getOfflinePlayer(e.getKey()).getName();
                sender.sendMessage(Component.text(" - " + (name != null ? name : e.getKey()) + ": VL " + e.getValue(), NamedTextColor.YELLOW));
            }
            return;
        }
        sendAcHelp(sender);
    }

    private void handleHoneypot(CommandSender sender, String[] args) {
        if (!sender.hasPermission("wildernessbound.chestguard.admin")) {
            sender.sendMessage(Component.text("No permission.", NamedTextColor.RED));
            return;
        }
        if (args.length < 2) {
            sender.sendMessage(Component.text("Usage: /wb honeypot <add|remove|list>", NamedTextColor.YELLOW));
            return;
        }
        String sub = args[1].toLowerCase();
        if (sub.equals("add")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Run /wb honeypot add in-game and right-click a buried decoy chest.");
                return;
            }
            honeypotManager.enablePlacementMode(player);
            sender.sendMessage(Component.text("[ChestGuard] ", NamedTextColor.GREEN)
                    .append(Component.text("Right-click any chest/barrel to register it as a hidden ChestESP Honeypot trap!", NamedTextColor.YELLOW)));
        } else if (sub.equals("remove")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Run in-game while looking at a honeypot chest.");
                return;
            }
            Block target = player.getTargetBlockExact(6);
            if (target != null && honeypotManager.removeHoneypot(target)) {
                sender.sendMessage(Component.text("Honeypot chest removed!", NamedTextColor.GREEN));
            } else {
                sender.sendMessage(Component.text("Look directly at a registered honeypot chest (within 6 blocks).", NamedTextColor.RED));
            }
        } else if (sub.equals("list")) {
            List<HoneypotChestManager.BlockPos> list = honeypotManager.getAllHoneypots();
            sender.sendMessage(Component.text("Registered ChestESP Honeypot Traps (" + list.size() + "):", NamedTextColor.GREEN));
            for (HoneypotChestManager.BlockPos pos : list) {
                sender.sendMessage(Component.text(" - " + pos.world() + " " + pos.x() + ", " + pos.y() + ", " + pos.z(), NamedTextColor.GRAY));
            }
        }
    }

    private void sendStatus(CommandSender sender) {
        sender.sendMessage(Component.text("=== Wilderness Bound (Paper 26.3) ===", NamedTextColor.GREEN));
        sender.sendMessage(Component.text("ChestGuard: ", NamedTextColor.GRAY)
                .append(Component.text(plugin.getConfig().getBoolean("chest-guard.enabled", true) ? "ACTIVE" : "DISABLED", NamedTextColor.GREEN))
                .append(Component.text(" | Blocked: " + chestGuard.getTotalBlocksPrevented(), NamedTextColor.YELLOW))
                .append(Component.text(" | Honeypots: " + honeypotManager.getCount(), NamedTextColor.AQUA)));
        sender.sendMessage(Component.text("Lobby World: " + lobbyManager.getLobbyWorldName()
                + " | Survival World: " + lobbyManager.getSurvivalWorldName(), NamedTextColor.GRAY));
    }

    private void sendHelp(CommandSender sender) {
        sendStatus(sender);
        sender.sendMessage(Component.text(" /lobby — Teleport to Wilderness Bound Hub", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /lobby setspawn — Set Lobby Hub spawn point", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /wb ac <alerts|vl|reset|vls> — ChestGuard Anti-Cheat", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /wb honeypot <add|remove|list> — ChestESP Decoy Traps", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /wb reload — Reload WildernessBoundCore config", NamedTextColor.YELLOW));
    }

    private void sendAcHelp(CommandSender sender) {
        sender.sendMessage(Component.text("=== WB-ChestGuard Anti-Cheat Commands ===", NamedTextColor.GREEN));
        sender.sendMessage(Component.text(" /wb ac alerts — Toggle live chest-hacker alerts", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /wb ac vl <player> — Inspect player's ChestGuard VL", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /wb ac reset [player] — Clear VL(s)", NamedTextColor.YELLOW));
        sender.sendMessage(Component.text(" /wb ac vls — List all flagged players", NamedTextColor.YELLOW));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("lobby") || command.getName().equalsIgnoreCase("hub")) {
            if (args.length == 1 && (sender.hasPermission("wildernessbound.lobby.setspawn") || sender.hasPermission("wildernessbound.admin"))) {
                return filterPrefix(args[0], List.of("setspawn"));
            }
            return List.of();
        }
        if (args.length == 1) {
            List<String> base = new ArrayList<>(List.of("status", "ac", "honeypot"));
            if (sender.hasPermission("wildernessbound.admin")) {
                base.add("setlobbyspawn");
                base.add("reload");
            }
            return filterPrefix(args[0], base);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("ac")) {
            return filterPrefix(args[1], List.of("alerts", "vl", "check", "inspect", "reset", "vls"));
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("honeypot") || args[0].equalsIgnoreCase("hp"))) {
            return filterPrefix(args[1], List.of("add", "remove", "list"));
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("ac")) {
            List<String> names = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                names.add(p.getName());
            }
            return filterPrefix(args[2], names);
        }
        return List.of();
    }

    private List<String> filterPrefix(String input, List<String> options) {
        String lower = input.toLowerCase();
        List<String> out = new ArrayList<>();
        for (String opt : options) {
            if (opt.toLowerCase().startsWith(lower)) {
                out.add(opt);
            }
        }
        return out;
    }
}
