package animething.customitemsystem.EmpericalItemCode.TridentOfPower;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class TridentOfPower extends CustomItem {
    public TridentOfPower(Main main) {
        super(
                "Trident Of Power",
                Material.BOW,
                Rarity.Mythic,
                25,
                "#FFC6FF",
                main,
                8
        );
    }
}
