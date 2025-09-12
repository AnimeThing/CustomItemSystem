package animething.customitemsystem.TemplateItems;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import org.bukkit.event.player.PlayerInteractEvent;

public class ExampleAbility extends Ability {

    public ExampleAbility() {
        super(
                "Axe Throw",
                AbilityType.RightClick,
                true,
                true,
                "The user can throw a copy of the axe in any direction, and when it lands it will strike the surrounding area with light",
                true
        );
    }

    @Override
    public boolean ClickAbility(PlayerInteractEvent event) {
        event.getPlayer().sendMessage("Ability Used");

        return true;
    }
}
