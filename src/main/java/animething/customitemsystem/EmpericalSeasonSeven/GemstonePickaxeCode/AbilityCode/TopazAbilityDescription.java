package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;

public class TopazAbilityDescription extends Ability {
    public TopazAbilityDescription() {
        super(
                "Topaz Gemstone",
                AbilityType.BlockBroken,
                false,
                false,
                "When a ore is broken, it has a 5% chance to drop the block variant instead",
                true
        );
    }
}
