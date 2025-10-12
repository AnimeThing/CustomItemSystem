package animething.customitemsystem;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityListener;
import animething.customitemsystem.BaseCustomItemCode.AbilityRegistry;
import animething.customitemsystem.BaseCustomItemCode.CustomItemRegistry;
import animething.customitemsystem.BlackFlash.BlackFlashListener;
import animething.customitemsystem.CustomItemCommand.GiveCustomItemCommand;
import animething.customitemsystem.CustomItemCommand.GiveCustomItemTabCompleter;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.Recipe.GemstonePickaxeCraftListener;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.Recipe.GemstonePickaxeRecipe;
import animething.customitemsystem.EmpericalSeasonSeven.MoonLightBlade.MoonLightBlade;
import animething.customitemsystem.EmpericalSeasonSeven.SunriseBlade.SunriseBlade;
import animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.TridentOfPower;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

    public CustomItemRegistry registry;

    @Override
    public void onEnable() {
        AbilityRegistry.main = this;
        registry = new CustomItemRegistry(this);

        registry.AddItemToList(new TridentOfPower(this));
        //registry.AddItemToList(new SoulCrossbow(this));
        //registry.AddItemToList(new LifeStealBlade(this, registry));
        //registry.AddItemToList(new AxeOfTheGods(this));
        //registry.AddItemToList(new GemstonePickaxe(this));
        //registry.AddItemToList(new RubyGemstone(this));
        //registry.AddItemToList(new JadeGemstone(this));
        //registry.AddItemToList(new AmberGemstone(this));
        //registry.AddItemToList(new TopazGemstone(this));
        //registry.AddItemToList(new CustomItemTwo(this));
        //registry.AddItemToList(new JungleMachete(this));
        registry.AddItemToList(new SunriseBlade(this));
        registry.AddItemToList(new MoonLightBlade(this));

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

        //recipies
        new GemstonePickaxeRecipe(this);
        new GemstonePickaxeCraftListener(this);

        getServer().getPluginManager().registerEvents(new BlackFlashListener(), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
