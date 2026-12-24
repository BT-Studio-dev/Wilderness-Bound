package net.wildernessbound.shop;

import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.wildernessbound.WildernessBoundPlugin;
import net.wildernessbound.economy.EconomyManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * GUI shop bought with money (/shop) and a sell command (/sell).
 * Clicks are treated the same for left and right button so Bedrock
 * players (Geyser cannot tell the buttons apart) can shop too.
 */
public final class ShopManager implements Listener {

    private final WildernessBoundPlugin plugin;
    private final EconomyManager economy;
    private final MiniMessage mini = MiniMessage.miniMessage();

    public ShopManager(WildernessBoundPlugin plugin, EconomyManager economy) {
        this.plugin = plugin;
        this.economy = economy;
    }

    /** Marker holder so we recognise our shop inventory in clicks. */
    public static final class ShopHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }

        void bind(Inventory inventory) {
            this.inventory = inventory;
        }
    }

    public void open(Player player) {
        ShopHolder holder = new ShopHolder();
        Component title = mini.deserialize(plugin.getConfig().getString("shop.title", "<bold>Shop</bold>"));
        Inventory inv = plugin.getServer().createInventory(holder, 54, title);
        holder.bind(inv);

        List<MapItem> items = readItems();
        for (MapItem item : items) {
            if (item.slot < 0 || item.slot >= inv.getSize()) {
                continue;
            }
            inv.setItem(item.slot, buildIcon(item));
        }
        // filler for empty slots
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        if (fillerMeta != null) {
            fillerMeta.displayName(Component.text(" "));
            filler.setItemMeta(fillerMeta);
        }
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) {
                inv.setItem(i, filler);
            }
        }

        player.openInventory(inv);
        player.sendMessage(Component.text("Shop: left click (or any tap on Bedrock) to buy. Use /sell to sell.",
            NamedTextColor.GRAY));
    }

    private ItemStack buildIcon(MapItem item) {
        ItemStack stack = new ItemStack(item.material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(mini.deserialize(item.name));
            List<Component> lore = new ArrayList<>();
            lore.add(mini.deserialize("<gray>Price: " + economy.symbol() + item.price));
            lore.add(mini.deserialize("<green>Click to buy"));
            meta.lore(lore);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShopHolder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) {
            return;
        }
        // top inventory only (holder inventory)
        if (event.getClickedInventory() == null
            || event.getClickedInventory().getHolder() instanceof ShopHolder) {
            // fall through to lookup below only for shop slots
        } else {
            return;
        }

        MapItem item = findItem(clicked);
        if (item == null) {
            return;
        }
        buy(player, item);
    }

    private void buy(Player player, MapItem item) {
        if (!economy.withdraw(player, item.price)) {
            player.sendMessage(mini.deserialize("<red>You need " + economy.format(item.price)
                + " but only have " + economy.format(economy.getBalance(player)) + "."));
            return;
        }
        ItemStack stack = new ItemStack(item.material);
        var leftovers = player.getInventory().addItem(stack);
        if (!leftovers.isEmpty()) {
            // inventory full - refund
            economy.deposit(player, item.price);
            player.sendMessage(mini.deserialize("<red>Your inventory is full."));
            return;
        }
        player.sendMessage(mini.deserialize("<green>Bought <white>" + item.material.name()
            + "</white> for " + economy.format(item.price)
            + " <gray>(balance: " + economy.format(economy.getBalance(player)) + ")</gray>"));
    }

    /** Sell the item held in the main hand at config sell prices. */
    public void sellHand(Player player) {
        ItemStack inHand = player.getInventory().getItemInMainHand();
        if (inHand == null || inHand.getType().isAir()) {
            player.sendMessage(mini.deserialize("<red>Hold an item in your hand first."));
            return;
        }
        double pricePer = plugin.getConfig().getDouble("shop.sell." + inHand.getType().name(), -1);
        if (pricePer <= 0) {
            player.sendMessage(mini.deserialize("<red>This item cannot be sold here."));
            return;
        }
        int amount = inHand.getAmount();
        double total = pricePer * amount;
        inHand.setAmount(0);
        player.getInventory().setItemInMainHand(inHand);
        economy.deposit(player, total);
        player.sendMessage(mini.deserialize("<green>Sold <white>" + amount + "x " + inHand.getType().name()
            + "</white> for " + economy.format(total)
            + " <gray>(balance: " + economy.format(economy.getBalance(player)) + ")</gray>"));
    }

    // ---------------------------------------------------------
    // config helpers
    // ---------------------------------------------------------

    private static final class MapItem {
        final int slot;
        final Material material;
        final double price;
        final String name;

        MapItem(int slot, Material material, double price, String name) {
            this.slot = slot;
            this.material = material;
            this.price = price;
            this.name = name;
        }
    }

    private List<MapItem> readItems() {
        List<MapItem> result = new ArrayList<>();
        var list = plugin.getConfig().getMapList("shop.items");
        for (var raw : list) {
            try {
                int slot = ((Number) raw.get("slot")).intValue();
                Material material = Material.valueOf(String.valueOf(raw.get("material")));
                double price = ((Number) raw.get("price")).doubleValue();
                Object rawName = raw.get("name");
                String name = rawName != null ? String.valueOf(rawName) : material.name();
                result.add(new MapItem(slot, material, price, name));
            } catch (RuntimeException e) {
                plugin.getLogger().warning("Bad shop item in config.yml: " + raw);
            }
        }
        return result;
    }

    private MapItem findItem(ItemStack clicked) {
        for (MapItem item : readItems()) {
            if (item.material == clicked.getType()) {
                return item;
            }
        }
        return null;
    }
}
