package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;

public class GemstoneDescription extends Ability {
    private final Main _main;

    public GemstoneDescription(Main _main, String description) {
        super(
                "Gemstone",
                AbilityType.BlockBroken,
                false,
                false,
                description,
                true
        );

        this._main = _main;
    }

}
