package animething.customitemsystem.TemplateItems.ExampleTwo;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.TemplateItems.ExampleAbility;
import animething.customitemsystem.TemplateItems.ExampleAbility2;
import animething.customitemsystem.Main;
import org.bukkit.Material;

public class CustomItemTwo extends CustomItem {
    public CustomItemTwo(Main main) {
        super(
                "Test Item Two",
                Material.NETHERITE_AXE,
                Rarity.Epic,
                25,
                "#4a947a",
                main,
                1
        );

        SetSecondColour("#94032C");

        AddAbility(new ExampleAbility());
        AddAbility(new ExampleAbility2());
    }
}
