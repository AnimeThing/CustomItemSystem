package animething.customitemsystem;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityListener;
import animething.customitemsystem.BaseCustomItemCode.AbilityRegistry;
import animething.customitemsystem.BaseCustomItemCode.CustomItemRegistry;
import animething.customitemsystem.CustomItemCommand.GiveCustomItemCommand;
import animething.customitemsystem.CustomItemCommand.GiveCustomItemTabCompleter;
import animething.customitemsystem.EmpericalSeasonSeven.AxeOfTheGodsCode.AxeOfTheGods;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.AmberGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.JadeGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.RubyGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.TopazGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstonePickaxe;
import animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.LifeStealBlade;
import animething.customitemsystem.EmpericalSeasonSeven.SoulCrossbowCode.SoulCrossbow;
import animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.TridentOfPower;
import animething.customitemsystem.TemplateItems.ExampleTwo.CustomItemTwo;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    public CustomItemRegistry registry;

    @Override
    public void onEnable() {
        AbilityRegistry.main = this;
        registry = new CustomItemRegistry(this);

        registry.AddItemToList(new TridentOfPower(this));
        registry.AddItemToList(new SoulCrossbow(this));
        registry.AddItemToList(new LifeStealBlade(this, registry));
        registry.AddItemToList(new AxeOfTheGods(this));
        registry.AddItemToList(new GemstonePickaxe(this));
        registry.AddItemToList(new RubyGemstone(this));
        registry.AddItemToList(new JadeGemstone(this));
        registry.AddItemToList(new AmberGemstone(this));
        registry.AddItemToList(new TopazGemstone(this));
        registry.AddItemToList(new CustomItemTwo(this));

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
