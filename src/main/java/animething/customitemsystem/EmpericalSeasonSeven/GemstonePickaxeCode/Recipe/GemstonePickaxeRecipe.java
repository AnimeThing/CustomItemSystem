package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.Recipe;

import animething.customitemsystem.BaseCustomItemCode.CreateItem;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstonePickaxe;
import animething.customitemsystem.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;

public class GemstonePickaxeRecipe {
    private final Main main;
    private final CreateItem createItem;

    public GemstonePickaxeRecipe(Main main) {
        this.main = main;
        this.createItem = new CreateItem(main);
        RegisterRecipe();
    }

    public void RegisterRecipe() {
        GemstonePickaxe gemstonePickaxe = new GemstonePickaxe(main);
        ItemStack result = createItem.CreateCustomItem(gemstonePickaxe);

        NamespacedKey key = new NamespacedKey(main, "GemstonePickaxeRecipe");

        ShapedRecipe recipe = new  ShapedRecipe(key, result);
        recipe.shape(
                "NDN",
                "DPD",
                "NDN"
        );

        recipe.setIngredient('N', Material.NETHERITE_INGOT);
        recipe.setIngredient('D', Material.DIAMOND_BLOCK);
        recipe.setIngredient('P', Material.DIAMOND_PICKAXE);

        Bukkit.addRecipe(recipe);
    }
}
