package com.wildernessbound.core.lobby;

import com.wildernessbound.core.WildernessBoundPlugin;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Enforces Wilderness Bound Lobby Hub protections, void rescue, hotbar navigation,
 * and lobby item-movement protection for Paper 26.3.
 */
public final class LobbyListener implements Listener {

    private final WildernessBoundPlugin plugin;
    private final LobbyManager lobbyManager;

    public LobbyListener(WildernessBoundPlugin plugin, LobbyManager lobbyManager) {
        this.plugin = plugin;
        this.lobbyManager = lobbyManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        // Only auto-send to lobby if HLobbySpawn is not installed (prevents double-teleport conflicts!)
        if (plugin.getServer().getPluginManager().getPlugin("HLobbySpawn") == null
                && !player.hasPlayedBefore()
                && plugin.getConfig().getBoolean("lobby.enabled", true)) {
            lobbyManager.sendToLobby(player, true);
        } else if (lobbyManager.isLobbyWorld(player)
                && plugin.getConfig().getBoolean("lobby.hotbar.enabled", true)) {
            lobbyManager.giveLobbyHotbar(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onRespawn(PlayerRespawnEvent event) {
        if (plugin.getServer().getPluginManager().getPlugin("HLobbySpawn") == null
                && plugin.getConfig().getBoolean("lobby.enabled", true)) {
            Location loc = lobbyManager.getLobbySpawnLocation();
            if (loc != null) {
                event.setRespawnLocation(loc);
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lobbyManager.handleQuit(event.getPlayer());
    }

    @EventHandler
    public void onChangedWorld(PlayerChangedWorldEvent event) {
        Player player = event.getPlayer();
        if (lobbyManager.isLobbyWorld(player)
                && plugin.getConfig().getBoolean("lobby.enabled", true)
                && plugin.getConfig().getBoolean("lobby.hotbar.enabled", true)) {
            lobbyManager.giveLobbyHotbar(player);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !lobbyManager.isLobbyWorld(player)) {
            return;
        }
        if (event.getCause() == EntityDamageEvent.DamageCause.VOID
                && plugin.getConfig().getBoolean("lobby.protections.prevent-void-fall-rescue", true)) {
            event.setCancelled(true);
            lobbyManager.sendToLobby(player, false);
            return;
        }
        if (plugin.getConfig().getBoolean("lobby.protections.prevent-damage", true)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onHunger(FoodLevelChangeEvent event) {
        if (event.getEntity() instanceof Player player
                && lobbyManager.isLobbyWorld(player)
                && plugin.getConfig().getBoolean("lobby.protections.prevent-hunger", true)) {
            event.setCancelled(true);
            player.setFoodLevel(20);
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        if (lobbyManager.isLobbyWorld(event.getPlayer())
                && !event.getPlayer().hasPermission("wildernessbound.lobby.build")
                && plugin.getConfig().getBoolean("lobby.protections.prevent-item-drop", true)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player
                && lobbyManager.shouldProtectHotbarMovement(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getWhoClicked() instanceof Player player
                && lobbyManager.shouldProtectHotbarMovement(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (lobbyManager.isLobbyWorld(event.getPlayer())
                && !event.getPlayer().hasPermission("wildernessbound.lobby.build")
                && plugin.getConfig().getBoolean("lobby.protections.prevent-block-break", true)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (lobbyManager.isLobbyWorld(event.getPlayer())
                && !event.getPlayer().hasPermission("wildernessbound.lobby.build")
                && plugin.getConfig().getBoolean("lobby.protections.prevent-block-place", true)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onHotbarClick(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!lobbyManager.isLobbyWorld(player) || !plugin.getConfig().getBoolean("lobby.hotbar.enabled", true)) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.getClickedBlock() != null && player.hasPermission("wildernessbound.lobby.build")) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null) {
            return;
        }
        event.setCancelled(true);
        int slot = player.getInventory().getHeldItemSlot();
        if (slot == lobbyManager.getNavigatorSlot()) {
            player.performCommand("navigator");
        } else if (slot == lobbyManager.getShopSlot()) {
            player.performCommand("shop");
        } else if (slot == lobbyManager.getTagsSlot()) {
            player.performCommand("tags");
        } else if (slot == lobbyManager.getHideSlot()) {
            lobbyManager.toggleHidePlayers(player);
        } else if (slot == lobbyManager.getSurvivalSlot()) {
            lobbyManager.sendToSurvival(player);
        }
    }
}
