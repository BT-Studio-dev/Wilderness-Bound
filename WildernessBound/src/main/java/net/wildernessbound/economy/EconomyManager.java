package net.wildernessbound.economy;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.wildernessbound.WildernessBoundPlugin;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * Money for the shop.
 *
 * <p>Uses Vault (EssentialsX economy) when it is installed, otherwise a
 * built-in balance file. Vault is hooked through reflection so this plugin
 * compiles and runs with or without Vault.</p>
 */
public final class EconomyManager {

    private final WildernessBoundPlugin plugin;
    private final Map<UUID, Double> balances = new HashMap<>();

    private Object vaultEconomy;
    private Method vaultGetBalance;
    private Method vaultDeposit;
    private Method vaultWithdraw;

    private File dataFile;

    public EconomyManager(WildernessBoundPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        dataFile = new File(plugin.getDataFolder(), "economy.yml");
        balances.clear();
        if (dataFile.exists()) {
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(dataFile);
            for (String key : yaml.getKeys(false)) {
                try {
                    balances.put(UUID.fromString(key), yaml.getDouble(key));
                } catch (IllegalArgumentException ignored) {
                    // skip broken entries
                }
            }
        }
        hookVault();
    }

    public void save() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder.");
        }
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, Double> e : balances.entrySet()) {
            yaml.set(e.getKey().toString(), e.getValue());
        }
        try {
            yaml.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Could not save economy: " + e.getMessage());
        }
    }

    /** Try to find a Vault economy provider (EssentialsX, CMI, ...). */
    private void hookVault() {
        vaultEconomy = null;
        Plugin vault = Bukkit.getPluginManager().getPlugin("Vault");
        if (vault == null) {
            return;
        }
        try {
            Class<?> ecoClass = Class.forName("net.milkbowl.vault.economy.Economy", false,
                vault.getClass().getClassLoader());
            Object registration = Bukkit.getServicesManager().getRegistration(ecoClass);
            if (registration == null) {
                return;
            }
            Object provider = registration.getClass().getMethod("getProvider").invoke(registration);
            vaultEconomy = provider;
            vaultGetBalance = ecoClass.getMethod("getBalance", String.class);
            vaultDeposit = ecoClass.getMethod("depositPlayer", String.class, double.class);
            vaultWithdraw = ecoClass.getMethod("withdrawPlayer", String.class, double.class);
            plugin.getLogger().info("Vault economy hooked: " + provider.getClass().getSimpleName());
        } catch (ReflectiveOperationException | RuntimeException e) {
            vaultEconomy = null;
            plugin.getLogger().info("No Vault economy found, using built-in balances.");
        }
    }

    public boolean usingVault() {
        return vaultEconomy != null;
    }

    public String symbol() {
        return plugin.getConfig().getString("economy.currency-symbol", "$");
    }

    public String format(double amount) {
        return symbol() + String.format("%.2f", amount);
    }

    public double getBalance(Player player) {
        if (vaultEconomy != null) {
            try {
                return (Double) vaultGetBalance.invoke(vaultEconomy, player.getName());
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // fall through to built-in balance
            }
        }
        return balances.getOrDefault(player.getUniqueId(), startingBalance());
    }

    public boolean has(Player player, double amount) {
        return getBalance(player) >= amount - 0.0001D;
    }

    public void deposit(Player player, double amount) {
        if (vaultEconomy != null) {
            try {
                vaultDeposit.invoke(vaultEconomy, player.getName(), amount);
                return;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // fall through
            }
        }
        balances.put(player.getUniqueId(), getBalance(player) + amount);
        save();
    }

    /** @return true when the player had enough money and it was removed. */
    public boolean withdraw(Player player, double amount) {
        if (!has(player, amount)) {
            return false;
        }
        if (vaultEconomy != null) {
            try {
                vaultWithdraw.invoke(vaultEconomy, player.getName(), amount);
                return true;
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // fall through
            }
        }
        balances.put(player.getUniqueId(), getBalance(player) - amount);
        save();
        return true;
    }

    public boolean pay(Player from, Player to, double amount) {
        if (amount <= 0 || !has(from, amount)) {
            return false;
        }
        withdraw(from, amount);
        deposit(to, amount);
        return true;
    }

    private double startingBalance() {
        return plugin.getConfig().getDouble("economy.starting-balance", 100.0D);
    }
}
