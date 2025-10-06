package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability.BlockPlaceAbility;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability.GemstoneDescription;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class RubyGemstone extends CustomItem {
    public RubyGemstone(Main _main) {
        super(
                "Ruby Gemstone",
                Material.PLAYER_HEAD,
                Rarity.Epic,
                32,
                "#8f2121",
                _main,
                4
        );

        AddAbility(new GemstoneDescription(_main, "When in a Gemstone Pickaxe, increases the chance of finding a gemstone while mining"));
        AddAbility(new BlockPlaceAbility(_main));

        SetSkullTexture("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzliNmUwNDdkM2IyYmNhODVlOGNjNDllNTQ4MGY5Nzc0ZDhhMGVhZmU2ZGZhOTU1OTUzMDU5MDI4MzcxNTE0MiJ9fX0=");
    }
}
