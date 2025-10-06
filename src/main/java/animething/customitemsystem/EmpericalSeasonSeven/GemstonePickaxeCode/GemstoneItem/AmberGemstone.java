package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability.BlockPlaceAbility;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability.GemstoneDescription;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class AmberGemstone extends CustomItem {
    public AmberGemstone(Main _main) {
        super(
                "Amber Gemstone",
                Material.PLAYER_HEAD,
                Rarity.Epic,
                32,
                "#ab683f",
                _main,
                4
        );

        AddAbility(new GemstoneDescription(_main, "When in a Gemstone Pickaxe, increases the efficient level by 1"));
        AddAbility(new BlockPlaceAbility(_main));

        SetSkullTexture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzdhZTIzNmNkZWMzZjJhNmY1MWVhZTE1ZTJjOGY2MjI4YjM0ZjEzN2RhMTU2OWZlYzllODAzZjljZDgxNzU5ZCJ9fX0=");
    }
}
