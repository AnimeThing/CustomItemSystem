package animething.customitemsystem.EmpericalSeasonSeven.MoonLightBlade;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.MoonLightBlade.AbilityCode.MoonlightPassive;
import animething.customitemsystem.EmpericalSeasonSeven.MoonLightBlade.AbilityCode.MoonlightStrikeAbility;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class MoonLightBlade extends CustomItem {
    public MoonLightBlade(Main main) {
        super(
                "Moonlight Blade",
                Material.NETHERITE_SWORD,
                Rarity.Mythic,
                25,
                "#b78aff",
                main,
                8
        );

        AddAbility(new MoonlightPassive(main));
        AddAbility(new MoonlightStrikeAbility(main));
    }
}
