package animething.customitemsystem.EmpericalSeasonSeven.AxeOfTheGodsCode;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.AxeOfTheGodsCode.AbilityCode.AxeCounterAbility;
import animething.customitemsystem.EmpericalSeasonSeven.AxeOfTheGodsCode.AbilityCode.AxeThrowAbility;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class AxeOfTheGods extends CustomItem {
    public AxeOfTheGods(Main _main) {
        super(
                "Axe of the Gods",
                Material.NETHERITE_AXE,
                Rarity.Mythic,
                25,
                "#4a947a",
                _main,
                1
        );

        AddAbility(new AxeThrowAbility(_main));
        AddAbility(new AxeCounterAbility(_main));
    }
}
