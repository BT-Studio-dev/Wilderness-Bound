package net.wildernessbound;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.wildernessbound.backup.BackupManager;
import net.wildernessbound.economy.EconomyManager;
import net.wildernessbound.listener.ProtectionListener;
import net.wildernessbound.mode.DuelManager;
import net.wildernessbound.mode.Mode;
import net.wildernessbound.mode.ModeManager;
import net.wildernessbound.mode.OneBlockListener;
import net.wildernessbound.role.Role;
import net.wildernessbound.role.RoleManager;
import net.wildernessbound.rules.BanManager;
import net.wildernessbound.rules.RulesManager;
import net.wildernessbound.shop.ShopManager;
import net.wildernessbound.tab.TabManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Wilderness Bound - the central plugin of the server.
 *
 * <p>Registers every command, listener and repeating task of the server:
 * tab list (emoji + hearts), roles with /hide, money and shop, the five
 * game modes (/play), duels, rules and rule bans, TPS/ping tools and
 * automatic world backups.</p>
 */
public final class WildernessBoundPlugin extends JavaPlugin implements TabExecutor {

    private RoleManager roleManager;
    private TabManager tabManager;
    private EconomyManager economyManager;
    private ShopManager shopManager;
    private ModeManager modeManager;
    private DuelManager duelManager;
    private RulesManager rulesManager;
    private BanManager banManager;
    private BackupManager backupManager;

    private final MiniMessage mini = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        saveDefaultConfig();

        roleManager = new RoleManager(this);
        roleManager.load();

        economyManager = new EconomyManager(this);
        economyManager.load();

        modeManager = new ModeManager(this);
        modeManager.setupWorlds();

        shopManager = new ShopManager(this, economyManager);
        duelManager = new DuelManager(this, modeManager, economyManager);
        rulesManager = new RulesManager(this);
        rulesManager.load();
        banManager = new BanManager(this);
        banManager.load();
        backupManager = new BackupManager(this);

        tabManager = new TabManager(this, roleManager);
        tabManager.start();
        backupManager.start();

        getServer().getPluginManager().registerEvents(shopManager, this);
        getServer().getPluginManager().registerEvents(duelManager, this);
        getServer().getPluginManager().registerEvents(rulesManager, this);
        getServer().getPluginManager().registerEvents(banManager, this);
        getServer().getPluginManager().registerEvents(
            new ProtectionListener(this, modeManager, roleManager), this);
        getServer().getPluginManager().registerEvents(
            new OneBlockListener(this, modeManager), this);
        getServer().getPluginManager().registerEvents(new ConnectionListener(), this);

        for (String name : List.of("play", "shop", "sell", "balance", "pay", "role",
            "hide", "unban", "rules", "ban", "tps", "ping", "duel", "wbackup")) {
            if (getCommand(name) != null) {
                getCommand(name).setExecutor(this);
                getCommand(name).setTabCompleter(this);
            } else {
                getLogger().warning("Command not declared in plugin.yml: " + name);
            }
        }

        getLogger().info("Wilderness Bound enabled - lobby, survival, pvp, duel, oneblock ready.");
    }

    @Override
    public void onDisable() {
        if (tabManager != null) {
            tabManager.stop();
        }
        if (backupManager != null) {
            backupManager.stop();
        }
        if (modeManager != null) {
            modeManager.saveAllOnline();
        }
        if (roleManager != null) {
            roleManager.save();
        }
        if (economyManager != null) {
            economyManager.save();
        }
        if (rulesManager != null) {
            rulesManager.save();
        }
        if (banManager != null) {
            banManager.save();
        }
        getLogger().info("Wilderness Bound disabled - everything saved.");
    }

    // =========================================================
    // commands
    // =========================================================

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = command.getName().toLowerCase(Locale.ROOT);
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Player-only command.", NamedTextColor.RED));
            return true;
        }

        switch (name) {
            case "play" -> cmdPlay(player, args);
            case "shop" -> shopManager.open(player);
            case "sell" -> shopManager.sellHand(player);
            case "balance" -> cmdBalance(player, args);
            case "pay" -> cmdPay(player, args);
            case "role" -> cmdRole(player, args);
            case "hide" -> cmdHide(player, args, true);
            case "unhide" -> cmdHide(player, args, false);
            case "rules" -> rulesManager.showRules(player);
            case "ban" -> cmdBan(player, args);
            case "unban" -> cmdUnban(player, args);
            case "tps" -> cmdTps(player);
            case "ping" -> cmdPing(player, args);
            case "duel" -> cmdDuel(player, args);
            case "wbackup" -> cmdBackup(player);
            default -> {
                return false;
            }
        }
        return true;
    }

    private void cmdPlay(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(mini.deserialize("<yellow>/play <mode> <gray>- modes: "
                + Mode.ids() + "</gray>"));
            return;
        }
        Mode mode = Mode.fromString(args[0]);
        if (mode == null) {
            player.sendMessage(mini.deserialize("<red>Unknown mode. Use: " + Mode.ids()));
            return;
        }
        modeManager.switchMode(player, mode);
    }

    private void cmdBalance(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(mini.deserialize("<green>Your balance: <bold>"
                + economyManager.format(economyManager.getBalance(player)) + "</bold>"));
            return;
        }
        Player other = Bukkit.getPlayerExact(args[0]);
        if (other == null) {
            player.sendMessage(mini.deserialize("<red>Player not online."));
            return;
        }
        player.sendMessage(mini.deserialize("<gray>" + other.getName() + "'s balance: <bold>"
            + economyManager.format(economyManager.getBalance(other)) + "</bold>"));
    }

    private void cmdPay(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(mini.deserialize("<yellow>/pay <player> <amount>"));
            return;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            player.sendMessage(mini.deserialize("<red>Player not online."));
            return;
        }
        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(mini.deserialize("<red>You cannot pay yourself."));
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage(mini.deserialize("<red>Invalid amount."));
            return;
        }
        if (amount <= 0) {
            player.sendMessage(mini.deserialize("<red>Amount must be positive."));
            return;
        }
        if (economyManager.pay(player, target, amount)) {
            player.sendMessage(mini.deserialize("<green>Paid <bold>"
                + economyManager.format(amount) + "</bold> to <white>" + target.getName() + "</white>."));
            target.sendMessage(mini.deserialize("<green><white>" + player.getName()
                + "</white> paid you <bold>" + economyManager.format(amount) + "</bold>."));
        } else {
            player.sendMessage(mini.deserialize("<red>You do not have that much money."));
        }
    }

    private void cmdRole(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(mini.deserialize("<yellow>/role <set|get|list> [player] [role] <gray>- roles: "
                + Role.allIds() + "</gray>"));
            return;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "list" -> {
                StringBuilder sb = new StringBuilder("<green>Roles: <gray>");
                for (Role role : Role.values()) {
                    sb.append(roleManager.emoji(role)).append(' ').append(role.id()).append("  ");
                }
                sb.append("</gray><dark_gray>(no owner role, no ban role - ban is a permission)</dark_gray>");
                player.sendMessage(mini.deserialize(sb.toString()));
            }
            case "get" -> {
                if (args.length < 2) {
                    player.sendMessage(mini.deserialize("<yellow>/role get <player>"));
                    return;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    player.sendMessage(mini.deserialize("<red>Player must be online."));
                    return;
                }
                Role role = roleManager.getRole(target);
                player.sendMessage(mini.deserialize("<gray>" + target.getName() + " is <white>"
                    + role.displayName() + "</white>."));
            }
            case "set" -> {
                if (args.length < 3) {
                    player.sendMessage(mini.deserialize("<yellow>/role set <player> <role>"));
                    return;
                }
                if (!player.hasPermission("wildernessbound.role.manage")) {
                    player.sendMessage(mini.deserialize("<red>No permission."));
                    return;
                }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    player.sendMessage(mini.deserialize("<red>Player must be online."));
                    return;
                }
                if (!Role.isValid(args[2])) {
                    player.sendMessage(mini.deserialize("<red>Valid roles: " + Role.allIds()
                        + " <dark_gray>(there is no owner role)</dark_gray>"));
                    return;
                }
                Role role = Role.fromString(args[2]);
                roleManager.setRole(target, role);
                String emoji = roleManager.emoji(role);
                player.sendMessage(mini.deserialize("<green>Set <white>" + target.getName()
                    + "</white> to <bold>" + role.displayName() + "</bold> " + emoji));
                target.sendMessage(mini.deserialize("<green>Your role is now <bold>"
                    + role.displayName() + "</bold> " + emoji));
            }
            default -> player.sendMessage(mini.deserialize("<yellow>/role <set|get|list> ..."));
        }
    }

    private void cmdHide(Player player, String[] args, boolean hide) {
        String verb = hide ? "hide" : "unhide";
        if (args.length == 0) {
            if (hide) {
                roleManager.hide(player);
                player.sendMessage(mini.deserialize("<green>Your role is now hidden in the tab list."));
            } else {
                roleManager.unhide(player);
                player.sendMessage(mini.deserialize("<green>Your role is visible in the tab list again."));
            }
            return;
        }
        if (!player.hasPermission("wildernessbound.hide.other")) {
            player.sendMessage(mini.deserialize("<red>No permission."));
            return;
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        if (target == null) {
            player.sendMessage(mini.deserialize("<red>Player not online."));
            return;
        }
        if (hide) {
            roleManager.hide(target);
        } else {
            roleManager.unhide(target);
        }
        player.sendMessage(mini.deserialize("<green>Role " + (hide ? "hidden" : "shown")
            + " for <white>" + target.getName() + "</white>."));
        target.sendMessage(mini.deserialize("<gray>Your role was " + (hide ? "hidden" : "shown")
            + " by staff."));
    }

    private void cmdBan(Player player, String[] args) {
        if (!player.hasPermission("wildernessbound.ban")) {
            player.sendMessage(mini.deserialize("<red>No permission."));
            return;
        }
        if (args.length < 2) {
            player.sendMessage(mini.deserialize("<yellow>/ban <player> <reason> [days] <gray>- reasons: "
                + String.join(", ", banManager.reasonKeys()) + "</gray>"));
            return;
        }
        String reasonKey = args[1].toLowerCase(Locale.ROOT);
        if (!banManager.isKnownReason(reasonKey)) {
            player.sendMessage(mini.deserialize("<red>Unknown reason. Use: "
                + String.join(", ", banManager.reasonKeys())));
            return;
        }
        int days = -1;
        if (args.length >= 3) {
            try {
                days = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                player.sendMessage(mini.deserialize("<red>Days must be a number (0 = permanent)."));
                return;
            }
        }
        Player target = Bukkit.getPlayerExact(args[0]);
        UUID targetId;
        String targetName;
        if (target != null) {
            targetId = target.getUniqueId();
            targetName = target.getName();
        } else {
            var offline = Bukkit.getOfflinePlayerIfCached(args[0]);
            if (offline == null) {
                player.sendMessage(mini.deserialize("<red>Unknown player (must be online or joined before)."));
                return;
            }
            targetId = offline.getUniqueId();
            targetName = offline.getName() != null ? offline.getName() : args[0];
        }

        String result = banManager.ban(targetName, targetId, reasonKey, days, player.getName());
        player.sendMessage(mini.deserialize("<green>" + result));
        if (target != null && target.isOnline()) {
            String path = "bans.presets." + reasonKey + ".message";
            String message = getConfig().getString(path,
                "<red>You are banned from Wilderness Bound.");
            target.kick(mini.deserialize(message + "\n<gray>Reason: <white>" + reasonKey
                + "</white> | /rules</gray>"));
        }
    }

    private void cmdUnban(Player player, String[] args) {
        if (!player.hasPermission("wildernessbound.unban")) {
            player.sendMessage(mini.deserialize("<red>No permission."));
            return;
        }
        if (args.length == 0) {
            player.sendMessage(mini.deserialize("<yellow>/unban <player>"));
            return;
        }
        if (banManager.unban(args[0])) {
            player.sendMessage(mini.deserialize("<green>Unbanned <white>" + args[0] + "</white>."));
        } else {
            player.sendMessage(mini.deserialize("<red>No ban found for that name."));
        }
    }

    private void cmdTps(Player player) {
        double[] tps = Bukkit.getTPS();
        double t1 = tps.length > 0 ? tps[0] : 20.0;
        double t5 = tps.length > 1 ? tps[1] : 20.0;
        double t15 = tps.length > 2 ? tps[2] : 20.0;
        double ms = Bukkit.getAverageTickTime();
        NamedTextColor color = t1 >= 18.0 ? NamedTextColor.GREEN
            : t1 >= 15.0 ? NamedTextColor.YELLOW : NamedTextColor.RED;
        player.sendMessage(Component.text(String.format(
            "TPS 1m: %.2f | 5m: %.2f | 15m: %.2f | tick: %.1f ms", t1, t5, t15, ms), color));
    }

    private void cmdPing(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage(mini.deserialize("<green>Your ping: <bold>"
                + player.getPing() + " ms</bold>"));
            return;
        }
        if (!player.hasPermission("wildernessbound.ping.other")) {
            player.sendMessage(mini.deserialize("<red>No permission."));
            return;
        }
        Player other = Bukkit.getPlayerExact(args[0]);
        if (other == null) {
            player.sendMessage(mini.deserialize("<red>Player not online."));
            return;
        }
        player.sendMessage(mini.deserialize("<gray>" + other.getName() + " ping: <bold>"
            + other.getPing() + " ms</bold>"));
    }

    private void cmdDuel(Player player, String[] args) {
        if (!player.hasPermission("wildernessbound.duel")) {
            player.sendMessage(mini.deserialize("<red>No permission."));
            return;
        }
        if (args.length == 0) {
            player.sendMessage(mini.deserialize("<yellow>/duel <player|accept|deny>"));
            return;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "accept" -> duelManager.accept(player);
            case "deny" -> duelManager.deny(player);
            default -> {
                Player target = Bukkit.getPlayerExact(args[0]);
                if (target == null) {
                    player.sendMessage(mini.deserialize("<red>Player not online."));
                    return;
                }
                duelManager.challenge(player, target);
            }
        }
    }

    private void cmdBackup(Player player) {
        if (!player.hasPermission("wildernessbound.backup")) {
            player.sendMessage(mini.deserialize("<red>No permission."));
            return;
        }
        player.sendMessage(mini.deserialize("<yellow>Saving world and creating a backup..."));
        backupManager.startBackup(player);
    }

    // =========================================================
    // tab completion
    // =========================================================

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        String name = command.getName().toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();

        if (args.length == 1) {
            switch (name) {
                case "play" -> {
                    for (Mode mode : Mode.values()) {
                        if (mode.id().startsWith(args[0].toLowerCase(Locale.ROOT))) {
                            result.add(mode.id());
                        }
                    }
                }
                case "role" -> List.of("set", "get", "list").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase(Locale.ROOT)))
                    .forEach(result::add);
                case "hide", "unhide", "ping", "duel" -> onlinePlayers(args[0]).forEach(result::add);
                case "pay", "balance" -> onlinePlayers(args[0]).forEach(result::add);
                case "ban" -> {
                    onlinePlayers(args[0]).forEach(result::add);
                }
                case "unban" -> onlinePlayers(args[0]).forEach(result::add);
                default -> {
                }
            }
        } else if (args.length == 2) {
            if (name.equals("role") && args[0].equalsIgnoreCase("set")) {
                onlinePlayers(args[1]).forEach(result::add);
            } else if (name.equals("role") && args[0].equalsIgnoreCase("get")) {
                onlinePlayers(args[1]).forEach(result::add);
            } else if (name.equals("ban")) {
                banManager.reasonKeys().stream()
                    .filter(k -> k.startsWith(args[1].toLowerCase(Locale.ROOT)))
                    .forEach(result::add);
            }
        } else if (args.length == 3 && name.equals("role") && args[0].equalsIgnoreCase("set")) {
            for (Role role : Role.values()) {
                if (role.id().startsWith(args[2].toLowerCase(Locale.ROOT))) {
                    result.add(role.id());
                }
            }
        } else if (args.length == 3 && name.equals("ban")) {
            List.of("0", "1", "7", "14", "30").stream()
                .filter(d -> d.startsWith(args[2]))
                .forEach(result::add);
        }
        return result;
    }

    private List<String> onlinePlayers(String prefix) {
        String p = prefix.toLowerCase(Locale.ROOT);
        List<String> names = new ArrayList<>();
        for (Player online : Bukkit.getOnlinePlayers()) {
            if (online.getName().toLowerCase(Locale.ROOT).startsWith(p)) {
                names.add(online.getName());
            }
        }
        return names;
    }

    // =========================================================
    // join / quit
    // =========================================================

    private final class ConnectionListener implements Listener {

        @EventHandler
        public void onJoin(PlayerJoinEvent event) {
            Player player = event.getPlayer();
            roleManager.rememberName(player.getUniqueId(), player.getName());
            if (!roleManager.allRoles().containsKey(player.getUniqueId())) {
                String def = getConfig().getString("roles.default", "player");
                roleManager.setRole(player, Role.fromString(def));
            }
            // restore their previous mode inventory and position
            getServer().getScheduler().runTask(WildernessBoundPlugin.this,
                () -> modeManager.restoreOnJoin(player));
        }

        @EventHandler
        public void onQuit(PlayerQuitEvent event) {
            Player player = event.getPlayer();
            modeManager.saveInventory(player, modeManager.currentMode(player));
            economyManager.save();
            roleManager.save();
        }
    }
}
