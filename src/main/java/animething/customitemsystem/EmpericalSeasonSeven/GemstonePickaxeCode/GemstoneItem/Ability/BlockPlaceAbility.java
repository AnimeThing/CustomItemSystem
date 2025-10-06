package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.Ability;

import org.bukkit.event.block.BlockPlaceEvent;
import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;

public class BlockPlaceAbility extends Ability {

    private final Main _main;

    public BlockPlaceAbility(Main _main) {
        super(
                "BlockPlaceAbility",
                AbilityType.Place,
                false,
                false,
                "",
                false
        );

        this._main = _main;
    }

    @Override
    public boolean BlockPlacedAbility(BlockPlaceEvent event) {
        event.setCancelled(true);
        return true;
    }
}
