package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem;

import org.bukkit.Material;
import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability.BlockPlaceAbility;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability.GemstoneDescription;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class JadeGemstone extends CustomItem {
    public JadeGemstone(Main _main) {
        super(
                "Jade Gemstone",
                Material.PLAYER_HEAD,
                Rarity.Epic,
                32,
                "#43ab3f",
                _main,
                4
        );

        AddAbility(new GemstoneDescription(_main, "When in a Gemstone Pickaxe, increases the fortune level by 1"));
        AddAbility(new BlockPlaceAbility(_main));

        SetSkullTexture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2ZjZWQ3OTc3MzgyYmY3MWQ0ZWUxN2ZmNWI5MTllMGViNzk3MjA4M2M0Y2NjZmExNzVjODc1M2FlNDBiYTAwNiJ9fX0=");
    }
}
