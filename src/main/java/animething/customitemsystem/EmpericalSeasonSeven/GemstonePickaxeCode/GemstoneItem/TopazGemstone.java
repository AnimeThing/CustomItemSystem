package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability.BlockPlaceAbility;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability.GemstoneDescription;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class TopazGemstone extends CustomItem {
    public TopazGemstone(Main _main) {
        super(
                "Topaz Gemstone",
                Material.PLAYER_HEAD,
                Rarity.Epic,
                32,
                "#e3b13b",
                _main,
                4
        );

        AddAbility(new GemstoneDescription(_main, "When in a Gemstone Pickaxe, sets the chance of a block of that ore dropping to 15% (Not Stackable)"));
        AddAbility(new BlockPlaceAbility(_main));

        SetSkullTexture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2RhNmVjZGNiYzNmZTM1NWNhMDYxMTE5MmEzZmJkMzVkZDU2MzVkNWZjZGYzZmJjNzllZDJiYzFmNGEwMTdmZSJ9fX0=");
    }
}
