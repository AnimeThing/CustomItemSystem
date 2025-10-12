package animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.AbilityCode;

import org.bukkit.event.entity.PlayerDeathEvent;
import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
public class LifeStealKillAbility extends Ability {

    private final Main main;

    public static float kills = 0;

    public LifeStealKillAbility(Main main) {
        super(
                "Kill Ability",
                AbilityType.OnKill,
                false,
                false,
                "When the user kills a player, their max health is increased by 1 when they are holding the weapon. This caps at 5 extra hearts",
                true
        );

        this.main = main;
    }

    @Override
    public boolean OnKillAbility(PlayerDeathEvent event) {

        kills += 0.5F;

        if (kills > 5) kills = 10;

        event.getDamageSource().getCausingEntity().sendMessage(String.valueOf(kills));

        return true;
    }
}
