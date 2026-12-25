package com.wildernessbound.core;

import com.wildernessbound.core.anticheat.ChestGuardListener;
import com.wildernessbound.core.anticheat.ChestGuardManager;
import com.wildernessbound.core.anticheat.HoneypotChestManager;
import com.wildernessbound.core.commands.WildernessBoundCommand;
import com.wildernessbound.core.lobby.LobbyListener;
import com.wildernessbound.core.lobby.LobbyManager;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public final class WildernessBoundPlugin extends JavaPlugin {

    private ChestGuardManager chestGuardManager;
    private HoneypotChestManager honeypotChestManager;
    private LobbyManager lobbyManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        Logger log = getLogger();
        log.info("======================================================");
        log.info("  WildernessBoundCore v" + getPluginMeta().getVersion() + " (Paper 26.3 / Java 25)");
        log.info("  Server Name: " + getConfig().getString("server-name", "Wilderness Bound"));
        log.info("======================================================");

        // Initialize subsystems
        this.honeypotChestManager = new HoneypotChestManager(this);
        this.chestGuardManager = new ChestGuardManager(this, honeypotChestManager);
        this.lobbyManager = new LobbyManager(this);

        // Register event listeners
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new ChestGuardListener(this, chestGuardManager, honeypotChestManager), this);
        pm.registerEvents(new LobbyListener(this, lobbyManager), this);

        // Schedule periodic ChestGuard VL decay (every 60 seconds)
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (getConfig().getBoolean("chest-guard.enabled", true)) {
                chestGuardManager.decayViolationLevels();
            }
        }, 20L * 60L, 20L * 60L);

        // Register commands
        WildernessBoundCommand cmd = new WildernessBoundCommand(this, chestGuardManager, honeypotChestManager, lobbyManager);
        PluginCommand wbCmd = getCommand("wildernessbound");
        if (wbCmd != null) {
            wbCmd.setExecutor(cmd);
            wbCmd.setTabCompleter(cmd);
        }
        PluginCommand lobbyCmd = getCommand("lobby");
        if (lobbyCmd != null) {
            lobbyCmd.setExecutor(cmd);
            lobbyCmd.setTabCompleter(cmd);
        }

        logIntegrationStatus(log);
    }

    @Override
    public void onDisable() {
        if (honeypotChestManager != null) {
            honeypotChestManager.saveHoneypots();
        }
        if (lobbyManager != null) {
            lobbyManager.saveSavedInventories();
        }
        getLogger().info("WildernessBoundCore disabled cleanly.");
    }

    public void reloadAll() {
        reloadConfig();
        if (honeypotChestManager != null) {
            honeypotChestManager.loadHoneypots();
        }
        if (lobbyManager != null) {
            lobbyManager.applyWorldRules();
        }
    }

    private void logIntegrationStatus(Logger log) {
        String[] expected = {
                "LuckPerms", "Vault", "VaultUnlocked", "OpenEco", "PlaceholderAPI",
                "TAB", "LPC", "SupremeTags", "FancyNpcs", "HLobbySpawn",
                "DeluxeMenus", "EconomyShopGUI", "Essentials", "LibertyBans", "CoreProtect",
                "GrimAC", "PacketEvents", "ProtocolLib", "RaycastedAntiESP", "StopESP", "AntiXRAY",
                "AuthMe", "BlueMap", "Geyser", "Floodgate", "GriefPrevention", "SkinsRestorer", "Chunky"
        };
        int loaded = 0;
        for (String name : expected) {
            if (Bukkit.getPluginManager().getPlugin(name) != null) {
                loaded++;
            }
        }
        log.info("Integrated Wilderness Bound plugins detected: " + loaded + "/" + expected.length);
        log.info("ChestGuard Anti-Chesting-Hacker Engine: " + (getConfig().getBoolean("chest-guard.enabled", true) ? "ACTIVE" : "DISABLED"));
        log.info("Loaded hidden ChestESP honeypot traps: " + honeypotChestManager.getCount());
        log.info("Lobby Hub World: " + getConfig().getString("lobby.lobby-world", "world_lobby"));
    }

    public ChestGuardManager getChestGuardManager() {
        return chestGuardManager;
    }

    public HoneypotChestManager getHoneypotChestManager() {
        return honeypotChestManager;
    }

    public LobbyManager getLobbyManager() {
        return lobbyManager;
    }
}
