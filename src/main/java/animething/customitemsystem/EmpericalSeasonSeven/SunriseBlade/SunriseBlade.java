package animething.customitemsystem.EmpericalSeasonSeven.SunriseBlade;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.MoonLightBlade.AbilityCode.MoonlightStrikeAbility;
import animething.customitemsystem.EmpericalSeasonSeven.SunriseBlade.AbilityCode.SunrisePassive;
import animething.customitemsystem.EmpericalSeasonSeven.SunriseBlade.AbilityCode.SunriseStrikeAbility;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class SunriseBlade extends CustomItem {
    public SunriseBlade(Main main) {
        super(
                "Sunrise Blade",
                Material.NETHERITE_SWORD,
                Rarity.Mythic,
                5,
                "#f9ff8a",
                main,
                8
        );

        AddAbility(new SunrisePassive(main));
        AddAbility(new SunriseStrikeAbility(main));
        AddAbility(new MoonlightStrikeAbility(main));
    }
}
