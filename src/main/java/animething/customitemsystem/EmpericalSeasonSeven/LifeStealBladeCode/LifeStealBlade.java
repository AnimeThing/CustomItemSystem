package animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.CustomItemRegistry;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.AbilityCode.LifeStealAreaOfEffectAbility;
import animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.AbilityCode.LifeStealKillAbility;
import animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.AbilityCode.LifeStealPassiveInInventory;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class LifeStealBlade extends CustomItem {
    public LifeStealBlade(Main _main, CustomItemRegistry _registry) {
        super(
                "Life Steal Blade",
                Material.NETHERITE_SWORD,
                Rarity.Mythic,
                100,
                "#bf1b06",
                _main,
                1
        );

        AddAbility(new LifeStealKillAbility(_main));
        AddAbility(new LifeStealAreaOfEffectAbility(_main));
        AddAbility(new LifeStealPassiveInInventory(_main, _registry));
    }
}
