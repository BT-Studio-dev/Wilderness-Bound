package com.wildernessbound.core.anticheat;

import com.wildernessbound.core.WildernessBoundPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Deque;

/**
 * Listens to container interactions on Paper 26.3 to stop Chesting Hackers:
 *  - Illegal container reach & through-wall chest opening (ChestAura / Reach)
 *  - Hidden ChestESP / X-Ray Honeypot Decoy Chest opening & mining
 *  - ChestStealer / Auto-Loot instant click hacking
 *  - Rapid chest open/close flicker spam exploits
 */
public final class ChestGuardListener implements Listener {

    private final WildernessBoundPlugin plugin;
    private final ChestGuardManager chestGuard;
    private final HoneypotChestManager honeypotManager;

    public ChestGuardListener(WildernessBoundPlugin plugin,
                              ChestGuardManager chestGuard,
                              HoneypotChestManager honeypotManager) {
        this.plugin = plugin;
        this.chestGuard = chestGuard;
        this.honeypotManager = honeypotManager;
    }

    public static boolean isContainerMaterial(org.bukkit.Material mat) {
        String name = mat.name();
        return name.endsWith("CHEST")
                || name.endsWith("SHULKER_BOX")
                || mat == org.bukkit.Material.BARREL
                || mat == org.bukkit.Material.HOPPER;
    }

    private static boolean isContainerInventory(InventoryType type) {
        return type == InventoryType.CHEST
                || type == InventoryType.BARREL
                || type == InventoryType.SHULKER_BOX
                || type == InventoryType.ENDER_CHEST
                || type == InventoryType.HOPPER;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onContainerInteract(PlayerInteractEvent event) {
        if (!plugin.getConfig().getBoolean("chest-guard.enabled", true)) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null || !isContainerMaterial(block.getType())) {
            return;
        }
        Player player = event.getPlayer();

        // Allow staff to register honeypot decoy chests
        if (honeypotManager.isInPlacementMode(player) && player.hasPermission("wildernessbound.chestguard.admin")) {
            event.setCancelled(true);
            honeypotManager.addHoneypot(block, player);
            honeypotManager.disablePlacementMode(player);
            return;
        }

        if (chestGuard.hasBypass(player) || block.getWorld() == null || !chestGuard.isProtectedWorld(block.getWorld().getName())) {
            return;
        }

        // 1. Check Hidden ChestESP / X-Ray Honeypot Decoy!
        if (plugin.getConfig().getBoolean("chest-guard.honeypot-traps.enabled", true)
                && honeypotManager.isHoneypotBlock(block)) {
            event.setCancelled(true);
            Location loc = block.getLocation();
            chestGuard.triggerHoneypotCatch(
                    player,
                    block.getWorld().getName(),
                    loc.getBlockX(),
                    loc.getBlockY(),
                    loc.getBlockZ(),
                    "OPEN_CHEST"
            );
            return;
        }

        // 2. Check Illegal Chest Reach & Through-Wall Chest Opening (ChestAura / ChestReach)
        if (plugin.getConfig().getBoolean("chest-guard.illegal-reach-check.enabled", true)) {
            double maxReach = plugin.getConfig().getDouble("chest-guard.illegal-reach-check.max-reach-blocks", 4.6);
            boolean requireLos = plugin.getConfig().getBoolean("chest-guard.illegal-reach-check.require-line-of-sight", true);

            Location eye = player.getEyeLocation();
            Location center = block.getLocation().add(0.5, 0.5, 0.5);
            double distSq = eye.distanceSquared(center);
            double maxReachSq = maxReach * maxReach;

            boolean tooFar = distSq > maxReachSq;
            boolean throughWall = false;
            if (requireLos) {
                var dir = center.toVector().subtract(eye.toVector());
                double losDist = dir.length();
                if (losDist > 1.0E-4) {
                    var hit = eye.getWorld().rayTraceBlocks(eye, dir.normalize(), losDist,
                            org.bukkit.FluidCollisionMode.NEVER, true);
                    Block hitBlock = hit == null ? null : hit.getHitBlock();
                    throughWall = hitBlock != null && !hitBlock.equals(block);
                }
            }

            if (tooFar || throughWall) {
                if (plugin.getConfig().getBoolean("chest-guard.illegal-reach-check.cancel-open", true)) {
                    event.setCancelled(true);
                    chestGuard.incrementBlocked();
                }
                int vl = plugin.getConfig().getInt("chest-guard.illegal-reach-check.vl-per-flag", 5);
                String reason = tooFar
                        ? String.format("distance=%.2f > max %.2f", Math.sqrt(distSq), maxReach)
                        : "opened container through solid wall (no line of sight)";
                chestGuard.flagViolation(player, "IllegalChestOpen", vl, reason);

                if (plugin.getConfig().getBoolean("chest-guard.illegal-reach-check.notify-player", true)) {
                    player.sendMessage(Component.text("Anti-Cheat » ", NamedTextColor.RED)
                            .append(Component.text("Blocked illegal container access (through-wall / reach).", NamedTextColor.GRAY)));
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onHoneypotBreak(BlockBreakEvent event) {
        if (!plugin.getConfig().getBoolean("chest-guard.enabled", true)
                || !plugin.getConfig().getBoolean("chest-guard.honeypot-traps.enabled", true)) {
            return;
        }
        Block block = event.getBlock();
        if (!isContainerMaterial(block.getType())) {
            return;
        }
        Player player = event.getPlayer();
        if (chestGuard.hasBypass(player) || block.getWorld() == null || !chestGuard.isProtectedWorld(block.getWorld().getName())) {
            return;
        }
        if (honeypotManager.isHoneypotBlock(block)) {
            event.setCancelled(true);
            Location loc = block.getLocation();
            chestGuard.triggerHoneypotCatch(
                    player,
                    block.getWorld().getName(),
                    loc.getBlockX(),
                    loc.getBlockY(),
                    loc.getBlockZ(),
                    "BREAK_CHEST"
            );
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onContainerOpen(InventoryOpenEvent event) {
        if (!plugin.getConfig().getBoolean("chest-guard.enabled", true)
                || !(event.getPlayer() instanceof Player player)) {
            return;
        }
        if (!isContainerInventory(event.getInventory().getType()) || chestGuard.hasBypass(player)) {
            return;
        }
        if (!chestGuard.isProtectedWorld(player.getWorld().getName())) {
            return;
        }

        if (plugin.getConfig().getBoolean("chest-guard.open-spam-guard.enabled", true)) {
            long now = System.currentTimeMillis();
            ChestGuardManager.LootProfile profile = chestGuard.getProfile(player.getUniqueId());
            Deque<Long> opens = profile.recentOpenTimestamps;
            opens.addLast(now);
            while (!opens.isEmpty() && now - opens.peekFirst() > 1000L) {
                opens.removeFirst();
            }
            int maxPerSec = plugin.getConfig().getInt("chest-guard.open-spam-guard.max-opens-per-second", 6);
            if (opens.size() > maxPerSec) {
                int vl = plugin.getConfig().getInt("chest-guard.open-spam-guard.vl-per-flag", 2);
                chestGuard.flagViolation(player, "ChestOpenSpam", vl, opens.size() + " container opens in 1s");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onContainerClick(InventoryClickEvent event) {
        if (!plugin.getConfig().getBoolean("chest-guard.enabled", true)
                || !plugin.getConfig().getBoolean("chest-guard.chest-stealer.enabled", true)) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!isContainerInventory(event.getInventory().getType()) || chestGuard.hasBypass(player)) {
            return;
        }
        if (!chestGuard.isProtectedWorld(player.getWorld().getName())) {
            return;
        }

        // Only inspect actual item extractions from the top container inventory
        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }
        if (event.getCurrentItem() == null || event.getCurrentItem().getType().isAir()) {
            return;
        }
        int rawSlot = event.getRawSlot();
        if (rawSlot < 0 || rawSlot >= event.getView().getTopInventory().getSize()) {
            return;
        }

        long now = System.currentTimeMillis();
        ChestGuardManager.LootProfile profile = chestGuard.getProfile(player.getUniqueId());

        long delta = profile.lastClickMs > 0 ? (now - profile.lastClickMs) : 200L;
        profile.lastClickMs = now;

        int minSafeMs = plugin.getConfig().getInt("chest-guard.chest-stealer.min-safe-interval-ms", 45);
        int roboticThreshold = plugin.getConfig().getInt("chest-guard.chest-stealer.robotic-streak-threshold", 6);
        int burstThreshold = plugin.getConfig().getInt("chest-guard.chest-stealer.burst-item-threshold", 8);
        int burstWindowMs = plugin.getConfig().getInt("chest-guard.chest-stealer.burst-window-ms", 450);

        if (delta < minSafeMs && !event.isShiftClick()) {
            profile.roboticStreak++;
        } else {
            profile.roboticStreak = Math.max(0, profile.roboticStreak - 1);
        }

        profile.recentClickTimestamps.addLast(now);
        while (!profile.recentClickTimestamps.isEmpty() && now - profile.recentClickTimestamps.peekFirst() > burstWindowMs) {
            profile.recentClickTimestamps.removeFirst();
        }

        boolean roboticTrigger = profile.roboticStreak >= roboticThreshold;
        boolean burstTrigger = profile.recentClickTimestamps.size() >= burstThreshold && delta < (minSafeMs + 15);

        if (roboticTrigger || burstTrigger) {
            int vl = plugin.getConfig().getInt("chest-guard.chest-stealer.vl-per-flag", 3);
            String detail = roboticTrigger
                    ? "robotic click streak=" + profile.roboticStreak + " (last=" + delta + "ms)"
                    : "burst looted " + profile.recentClickTimestamps.size() + " stacks in " + burstWindowMs + "ms (delta=" + delta + "ms)";
            chestGuard.flagViolation(player, "ChestStealer", vl, detail);
            profile.roboticStreak = 0;
            profile.recentClickTimestamps.clear();

            if (plugin.getConfig().getBoolean("chest-guard.chest-stealer.cancel-suspicious-loot", false)) {
                event.setCancelled(true);
                chestGuard.incrementBlocked();
                player.sendMessage(Component.text("Anti-Cheat » ", NamedTextColor.RED)
                        .append(Component.text("Suspicious instant chest looting blocked.", NamedTextColor.GRAY)));
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        honeypotManager.disablePlacementMode(event.getPlayer());
        chestGuard.clearProfile(event.getPlayer().getUniqueId());
    }
}
