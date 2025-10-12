package animething.customitemsystem.EmpericalSeasonSeven.SunriseBlade.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SunrisePassive extends Ability {
    public SunrisePassive(Main main) {
        super(
                "THE SUN?",
                AbilityType.Passive,
                false,
                false,
                "During the day, the player get's saturation 1",
                true
        );
    }

    @Override
    public boolean Passive(Player player) {
        World world = player.getWorld();

        if (world.isDayTime()) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SATURATION, 20, 0, false, false, false));
        }

        return true;
    }
}
