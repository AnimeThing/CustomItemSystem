package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode;

import org.bukkit.entity.Player;
import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;

public class TOPCheckForArrow extends Ability {

    private final Main _main;

    public TOPCheckForArrow(Main _main) {
        super(
                "Power Of The Sea",
                AbilityType.Passive,
                false,
                false,
                "When the trident is in Travel Mode, amd player is in water, every 5 seconds they gain 1 energy. If they are in combat mode, they gain strength II and speed II."
                        + "The effects stop getting applied when they reach 0 energy",
                true
        );

        this._main = _main;
    }

    @Override
    public boolean Passive(Player player) {

        //17

        return true;
    }
}
