package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;

public class RubyAbilityDescription extends Ability {
    public RubyAbilityDescription() {
        super(
                "Ruby Gemstone",
                AbilityType.BlockBroken,
                false,
                false,
                "When mining stone/netherrack, the odds of finding a gemstone is boosted by 2% per ruby gemstone",
                true
        );
    }
}
