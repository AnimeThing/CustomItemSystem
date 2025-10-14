package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode;

import org.bukkit.entity.Player;
import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;

public class TOPCheckForArrow extends Ability {

    private final Main _main;

    //https://bukkit.org/threads/bow-without-arrows.167944/ check this link for fake arrow implementation
    public TOPCheckForArrow(Main _main) {
        super(
                "ARROW CHECK",
                AbilityType.Passive,
                false,
                false,
                "Checking for arrow",
                true
        );

        this._main = _main;
    }

    @Override
    public boolean Passive(Player player) {

        ItemStack[] items = player.getInventory().contents();

        boolean hasArrow = false;        
        for (ItemStack item : items) {
            if (item.getType() == Material.ARROW) {
                hasArrow = true;
                break;
            }
        }

        if (!hasArrow) {
            //fake arrow code here
        }

        return true;
    }
}
