package animething.customitemsystem.TemplateItems;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class ExampleAbility2 extends Ability {
    public ExampleAbility2() {
        super(
                "Axe Throw 2",
                AbilityType.Shift,
                true,
                true,
                "second ability to make sure abilities still work correctly",
                true
        );
    }

    @Override
    public boolean ShiftAbility(PlayerToggleSneakEvent event) {
        event.getPlayer().sendMessage("Ability Used");

        return true;
    }
}
