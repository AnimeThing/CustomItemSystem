package animething.customitemsystem;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityListener;
import animething.customitemsystem.BaseCustomItemCode.AbilityRegistry;
import animething.customitemsystem.BaseCustomItemCode.CustomItemRegistry;
import animething.customitemsystem.CustomItemCommand.GiveCustomItemCommand;
import animething.customitemsystem.CustomItemCommand.GiveCustomItemTabCompleter;
import animething.customitemsystem.EmpericalItemCode.TridentOfPower.TridentOfPower;
import animething.customitemsystem.TemplateItems.ExampleOne.CustomItemOne;
import animething.customitemsystem.TemplateItems.ExampleTwo.CustomItemTwo;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Bukkit;

public final class Main extends JavaPlugin {

    @Override
    public void onEnable() {
        AbilityRegistry.main = this;
        CustomItemRegistry registry = new CustomItemRegistry(this);

        registry.AddItemToList(new TridentOfPower(this));

        getCommand("givecustomitem").setExecutor(new GiveCustomItemCommand(this, registry));
        getCommand("givecustomitem").setTabCompleter(new GiveCustomItemTabCompleter(registry));

        AbilityListener abilityListener = new AbilityListener(registry, this);
        abilityListener.DisplayCooldown();
        abilityListener.handlePassive();
        abilityListener.handlePassiveInInventory();
        Bukkit.getPluginManager().registerEvents(abilityListener, this);

        Bukkit.getOnlinePlayers().forEach(player -> {
            for (Ability ability : AbilityRegistry.GetAbilities()) {
                player.sendMessage(ability.getAbilityName());
            }
        });
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
