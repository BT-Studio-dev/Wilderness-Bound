package com.wildernessbound.core.anticheat;

import com.wildernessbound.core.WildernessBoundPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ChestGuard — Dedicated Anti-Chesting-Hacker Engine for Wilderness Bound (Paper 26.3).
 *
 * Catches and blocks:
 *  1. Illegal chest reach & through-wall chest opening (ChestAura / ChestReach)
 *  2. ChestStealer / Auto-Loot robotic instant looting inside chests, barrels & shulkers
 *  3. Rapid chest open/close flicker spam (inventory desync / dupe exploits)
 *  4. Hidden ChestESP / X-Ray Honeypot Decoy Chest interactions
 *  5. Automatic escalating kick & LibertyBans integration
 */
public final class ChestGuardManager {

    public static final class LootProfile {
        public final Deque<Long> recentClickTimestamps = new ArrayDeque<>();
        public final Deque<Long> recentOpenTimestamps = new ArrayDeque<>();
        public long lastClickMs = 0L;
        public int roboticStreak = 0;
        public int totalFlags = 0;
        public String lastDetail = "None";
    }

    private final WildernessBoundPlugin plugin;
    private final HoneypotChestManager honeypotManager;
    private final Map<UUID, Integer> violationLevels = new ConcurrentHashMap<>();
    private final Map<UUID, LootProfile> profiles = new ConcurrentHashMap<>();
    private final Set<UUID> staffAlertsEnabled = ConcurrentHashMap.newKeySet();
    private long totalBlocksPrevented = 0L;

    public ChestGuardManager(WildernessBoundPlugin plugin, HoneypotChestManager honeypotManager) {
        this.plugin = plugin;
        this.honeypotManager = honeypotManager;
    }

    public boolean isProtectedWorld(String worldName) {
        List<String> worlds = plugin.getConfig().getStringList("chest-guard.protected-worlds");
        if (worlds.isEmpty()) {
            return true;
        }
        return worlds.contains(worldName);
    }

    public boolean hasBypass(Player player) {
        String perm = plugin.getConfig().getString("chest-guard.bypass-permission", "wildernessbound.chestguard.bypass");
        return player.hasPermission(perm) || player.hasPermission("wildernessbound.admin");
    }

    public LootProfile getProfile(UUID uuid) {
        return profiles.computeIfAbsent(uuid, k -> new LootProfile());
    }

    public boolean toggleAlerts(Player staff) {
        UUID id = staff.getUniqueId();
        if (staffAlertsEnabled.contains(id)) {
            staffAlertsEnabled.remove(id);
            return false;
        }
        staffAlertsEnabled.add(id);
        return true;
    }

    public boolean hasAlertsEnabled(Player staff) {
        String perm = plugin.getConfig().getString("chest-guard.alert-permission", "wildernessbound.chestguard.alerts");
        return staffAlertsEnabled.contains(staff.getUniqueId()) || (staff.isOp() && staffAlertsEnabled.isEmpty() && staff.hasPermission(perm));
    }

    public void incrementBlocked() {
        totalBlocksPrevented++;
    }

    public long getTotalBlocksPrevented() {
        return totalBlocksPrevented;
    }

    /**
     * Records a violation, alerts online staff, and triggers configured kick/ban punishments.
     */
    public void flagViolation(Player player, String checkName, int vlToAdd, String details) {
        UUID uuid = player.getUniqueId();
        int newVl = violationLevels.merge(uuid, vlToAdd, Integer::sum);
        LootProfile profile = getProfile(uuid);
        profile.totalFlags++;
        profile.lastDetail = checkName + ": " + details;

        // Alert staff & console
        boolean alertStaff = plugin.getConfig().getBoolean("chest-guard.alert-staff", true);
        Component alert = Component.text("[WB-ChestGuard] ", NamedTextColor.GREEN)
                .append(Component.text(player.getName(), NamedTextColor.WHITE))
                .append(Component.text(" failed ", NamedTextColor.GRAY))
                .append(Component.text(checkName, NamedTextColor.RED))
                .append(Component.text(" (VL +" + vlToAdd + " -> " + newVl + ") ", NamedTextColor.DARK_GRAY))
                .append(Component.text(details, NamedTextColor.YELLOW));

        plugin.getLogger().warning(player.getName() + " failed " + checkName + " | VL=" + newVl + " | " + details);

        if (alertStaff) {
            String alertPerm = plugin.getConfig().getString("chest-guard.alert-permission", "wildernessbound.chestguard.alerts");
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.hasPermission(alertPerm) && (staffAlertsEnabled.contains(online.getUniqueId()) || (online.isOp() && staffAlertsEnabled.isEmpty()))) {
                    online.sendMessage(alert);
                    online.playSound(online.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.8f, 1.6f);
                }
            }
        }

        evaluatePunishments(player, newVl, checkName);
    }

    public void triggerHoneypotCatch(Player player, String world, int x, int y, int z, String actionType) {
        UUID uuid = player.getUniqueId();
        int newVl = violationLevels.merge(uuid, 25, Integer::sum);
        LootProfile profile = getProfile(uuid);
        profile.totalFlags++;
        profile.lastDetail = "HoneypotChestESP (" + actionType + ") at " + world + " " + x + "," + y + "," + z;

        plugin.getLogger().severe("HIGH CONFIDENCE CHESTESP/XRAY CATCH: " + player.getName()
                + " triggered hidden honeypot chest via " + actionType + " at " + world + " " + x + "," + y + "," + z);

        if (plugin.getConfig().getBoolean("chest-guard.honeypot-traps.alert-staff", true)) {
            Component alert = Component.text("[WB-ChestGuard] HIGH CONFIDENCE: ", NamedTextColor.RED)
                    .append(Component.text(player.getName(), NamedTextColor.WHITE))
                    .append(Component.text(" triggered hidden ChestESP/X-Ray Honeypot (" + actionType + ") at "
                            + world + " " + x + ", " + y + ", " + z + "!", NamedTextColor.YELLOW));

            String alertPerm = plugin.getConfig().getString("chest-guard.alert-permission", "wildernessbound.chestguard.alerts");
            for (Player online : Bukkit.getOnlinePlayers()) {
                if (online.hasPermission(alertPerm) && (staffAlertsEnabled.contains(online.getUniqueId()) || (online.isOp() && staffAlertsEnabled.isEmpty()))) {
                    online.sendMessage(alert);
                    online.playSound(online.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.6f, 1.4f);
                }
            }
        }

        if (plugin.getConfig().getBoolean("chest-guard.honeypot-traps.auto-ban", true)) {
            String banCmd = plugin.getConfig().getString(
                    "chest-guard.honeypot-traps.ban-command",
                    "libertybans ban %player% 30d [ChestGuard] Caught using ChestESP/X-Ray (Honeypot Decoy Triggered)"
            );
            if (banCmd != null && !banCmd.isBlank()) {
                String formatted = banCmd
                        .replace("%player%", player.getName())
                        .replace("%vl%", String.valueOf(newVl));
                Bukkit.getScheduler().runTask(plugin, () ->
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), formatted));
            }
        }
    }

    private void evaluatePunishments(Player player, int currentVl, String checkName) {
        if (!plugin.getConfig().getBoolean("chest-guard.punishments.enabled", true)) {
            return;
        }
        int banVl = plugin.getConfig().getInt("chest-guard.punishments.ban-vl", 32);
        int kickVl = plugin.getConfig().getInt("chest-guard.punishments.kick-vl", 18);

        if (currentVl >= banVl) {
            String banCmd = plugin.getConfig().getString(
                    "chest-guard.punishments.ban-command",
                    "libertybans ban %player% 7d [ChestGuard] Automated Anti-Cheat: Chest Hacking Detected (VL %vl%)"
            );
            if (banCmd != null && !banCmd.isBlank()) {
                String cmd = banCmd.replace("%player%", player.getName()).replace("%vl%", String.valueOf(currentVl));
                violationLevels.remove(player.getUniqueId());
                Bukkit.getScheduler().runTask(plugin, () ->
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd));
            }
        } else if (currentVl >= kickVl) {
            String kickCmd = plugin.getConfig().getString(
                    "chest-guard.punishments.kick-command",
                    "kick %player% [ChestGuard] Suspicious chest hacking (ChestStealer / Illegal Chest Reach)"
            );
            if (kickCmd != null && !kickCmd.isBlank()) {
                String cmd = kickCmd.replace("%player%", player.getName()).replace("%vl%", String.valueOf(currentVl));
                violationLevels.remove(player.getUniqueId());
                Bukkit.getScheduler().runTask(plugin, () ->
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd));
            }
        }
    }

    public int getViolationLevel(UUID uuid) {
        return violationLevels.getOrDefault(uuid, 0);
    }

    public void setViolationLevel(UUID uuid, int vl) {
        if (vl <= 0) {
            violationLevels.remove(uuid);
        } else {
            violationLevels.put(uuid, vl);
        }
    }

    public void clearProfile(UUID uuid) {
        violationLevels.remove(uuid);
        profiles.remove(uuid);
    }

    public void clearAll() {
        violationLevels.clear();
        profiles.clear();
    }

    public void decayViolationLevels() {
        int decay = plugin.getConfig().getInt("chest-guard.punishments.vl-decay-per-minute", 2);
        if (decay <= 0) {
            return;
        }
        violationLevels.entrySet().removeIf(entry -> {
            int next = entry.getValue() - decay;
            if (next <= 0) {
                return true;
            }
            entry.setValue(next);
            return false;
        });
    }

    public Map<UUID, Integer> getAllViolationLevels() {
        return Collections.unmodifiableMap(violationLevels);
    }

    public HoneypotChestManager getHoneypotManager() {
        return honeypotManager;
    }
}
