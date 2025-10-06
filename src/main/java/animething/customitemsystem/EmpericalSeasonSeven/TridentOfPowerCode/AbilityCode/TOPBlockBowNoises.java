package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.entity.Player;

public class TOPBlockBowNoises extends Ability {
    public TOPBlockBowNoises() {
        super(
                "TOPBlockBowNoises",
                AbilityType.Passive,
                false,
                false,
                "",
                false
        );
    }

    @Override
    public boolean Passive(Player player) {
        player.stopSound(Sound.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS);

        return true;
    }
}
