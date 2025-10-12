package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.Recipe;


import animething.customitemsystem.BaseCustomItemCode.CreateItem;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstonePickaxe;
import animething.customitemsystem.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;

public class GemstonePickaxeCraftListener implements Listener {
    private final Main main;
    private final CreateItem createItem;

    public GemstonePickaxeCraftListener(Main main) {
        this.main = main;
        this.createItem = new CreateItem(main);

        main.getServer().getPluginManager().registerEvents(this, main);
    }

    @EventHandler
    public void OnCraftGemstonePickaxe(CraftItemEvent event) {
        ItemStack result = event.getRecipe().getResult();
        if (result == null) return;

        if (result.getItemMeta() == null || !result.getItemMeta().hasDisplayName()) return;
        if (!result.getItemMeta().displayName().toString().contains("Gemstone Pickaxe")) return;

        GemstonePickaxe gemstonePickaxe = new GemstonePickaxe(main);
        ItemStack newItem = createItem.CreateCustomItem(gemstonePickaxe);

        event.getInventory().setResult(newItem);
    }
}
