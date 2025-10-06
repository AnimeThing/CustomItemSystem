package animething.customitemsystem.InventoryBaseCode;

import animething.customitemsystem.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class CustomInventory implements Listener {

    //settings
    private final int rows;
    private final String inventoryName;
    private final String inventoryNameColor;
    private ItemStack[] content;
    private final List<Material> blockedItems = new ArrayList<>();

    public static final HashMap<UUID, Boolean> isInGui = new HashMap<>();

    public CustomInventory(String inventoryName, String inventoryNameColor, int rows, Main main) {
        this.rows = rows;
        this.inventoryName = inventoryName;
        this.inventoryNameColor = inventoryNameColor;
        this.content = new ItemStack[9 * rows];

        Bukkit.getPluginManager().registerEvents(this, main);
    }

    public Inventory OpenCustomInventory(Player player) {
        Inventory inventory = Bukkit.createInventory(
                player,
                9 * rows,
                Component
                        .text(inventoryName)
                        .color(TextColor.fromHexString(inventoryNameColor))
        );

        inventory.setContents(content);

        isInGui.put(player.getUniqueId(), true);

        return inventory;
    }

    //adders
    public void AddBlockedItem(ItemStack item) {
        blockedItems.add(item.getType());
    }

    public void AddBlockedItem(Material material) {
        blockedItems.add(material);
    }

    //setters
    public void SetInventoryContent(ItemStack[] content) {
        this.content = content;
    }

    //listener
    @EventHandler
    public void OnInventoryClick(InventoryClickEvent event) {

        Player player = (Player) event.getWhoClicked();
        ItemStack item = event.getCurrentItem();

        if (item == null)
            return;

        Material material = item.getType();

        if (material == Material.AIR)
            return;

        if (isInGui.getOrDefault(player.getUniqueId(), false) && blockedItems.contains(material))
            event.setCancelled(true);
    }

    @EventHandler
    public void OnInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();

        if (isInGui.containsKey(player.getUniqueId()))
            isInGui.put(player.getUniqueId(), false);
    }

    public ItemStack[] GetInventoryContent() {
        return content;
    }
}
