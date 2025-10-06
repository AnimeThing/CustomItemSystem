package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.AbilityCode.DropGemstoneAbility;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.AbilityCode.HandleGemstones;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.AbilityCode.OpenGemstoneGui;
import animething.customitemsystem.Main;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;

public class GemstonePickaxe extends CustomItem {
    public GemstonePickaxe(Main _main) {
        super(
                "Gemstone Pickaxe",
                Material.DIAMOND_PICKAXE,
                Rarity.Rare,
                32,
                "#4a947a",
                _main,
                1
        );

        AddAbility(new OpenGemstoneGui(_main));
        AddAbility(new DropGemstoneAbility(_main));
        AddAbility(new HandleGemstones(_main));

        AddEnchantment(Enchantment.EFFICIENCY, 5);
        AddEnchantment(Enchantment.FORTUNE, 3);
    }
}
