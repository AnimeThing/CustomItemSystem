package animething.customitemsystem.TemplateItems;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import org.bukkit.event.player.PlayerInteractEvent;

public class ExampleAbility2 extends Ability {
    public ExampleAbility2() {
        super(
                "Axe Throw 2",
                AbilityType.LeftClick,
                true,
                true,
                "second ability to make sure abilities still work correctly",
                true
        );
    }

    @Override
    public boolean ClickAbility(PlayerInteractEvent event) {
        event.getPlayer().sendMessage("Ability Used");

        return true;
    }
}
