package animething.customitemsystem.TemplateItems.ExampleOne;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.TemplateItems.ExampleAbility;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class CustomItemOne extends CustomItem {

    public CustomItemOne(Main main) {
        super(
                "Test Item One",
                Material.NETHERITE_AXE,
                Rarity.Common,
                25,
                "#4a947a",
                main,
                1
        );

        AddAbility(new ExampleAbility());
    }
}
