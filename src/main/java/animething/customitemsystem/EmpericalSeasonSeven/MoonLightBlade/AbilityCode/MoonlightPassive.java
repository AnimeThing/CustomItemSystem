package animething.customitemsystem.EmpericalSeasonSeven.MoonLightBlade.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class MoonlightPassive extends Ability {
    public MoonlightPassive(Main main) {
        super(
                "THE MOON?",
                AbilityType.Passive,
                false,
                false,
                "During the day, the player get's speed 1",
                true
        );
    }

    @Override
    public boolean Passive(Player player) {
        World world = player.getWorld();

        if (!world.isDayTime()) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20, 0, false, false, false));
        }

        return true;
    }
}
