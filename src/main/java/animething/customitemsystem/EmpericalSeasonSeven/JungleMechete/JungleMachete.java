package animething.customitemsystem.EmpericalSeasonSeven.JungleMechete;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.JungleMechete.AbilityCode.DashAbility;
import animething.customitemsystem.EmpericalSeasonSeven.JungleMechete.AbilityCode.JungleMachetePassive;
import animething.customitemsystem.EmpericalSeasonSeven.JungleMechete.AbilityCode.JungleMacheteTrackSpeed;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class JungleMachete extends CustomItem {
    public JungleMachete(Main main) {
        super(
                "Jungle Machete",
                Material.NETHERITE_SWORD,
                Rarity.Mythic,
                35,
                "#319138",
                main,
                1
        );

        AddAbility(new DashAbility(main));
        AddAbility(new JungleMachetePassive());
        AddAbility(new JungleMacheteTrackSpeed());
    }
}
