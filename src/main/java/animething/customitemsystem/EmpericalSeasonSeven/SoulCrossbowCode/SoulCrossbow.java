package animething.customitemsystem.EmpericalSeasonSeven.SoulCrossbowCode;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.SoulCrossbowCode.AbilityCode.SoulCrossbowOnShoot;
import animething.customitemsystem.Main;
import org.bukkit.Material;
import org.bukkit.inventory.ItemType;

public class SoulCrossbow extends CustomItem {
    public SoulCrossbow(Main _main) {
        super(
                "Soul Crossbow",
                Material.CROSSBOW,
                Rarity.Mythic,
                15,
                "#35354a",
                _main,
                1
        );

        AddAbility(new SoulCrossbowOnShoot(_main));
    }
}
