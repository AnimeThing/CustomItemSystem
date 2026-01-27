package animething.customitemsystem;

import animething.customitemsystem.AdditionalCode.MaceCooldown;
import animething.customitemsystem.BaseCustomItemCode.AbilityListener;
import animething.customitemsystem.BaseCustomItemCode.AbilityRegistry;
import animething.customitemsystem.BaseCustomItemCode.CustomItemRegistry;
import animething.customitemsystem.BlackFlash.BlackFlashListener;
import animething.customitemsystem.CombatLogSystem.CombatLogManager;
import animething.customitemsystem.CustomItemCommand.GiveCustomItemCommand;
import animething.customitemsystem.CustomItemCommand.GiveCustomItemTabCompleter;
import animething.customitemsystem.EmpericalSeasonSeven.AxeOfTheGodsCode.AxeOfTheGods;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.AmberGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.JadeGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.RubyGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.TopazGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstonePickaxe;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.Recipe.GemstonePickaxeCraftListener;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.Recipe.GemstonePickaxeRecipe;
import animething.customitemsystem.EmpericalSeasonSeven.JungleMechete.JungleMachete;
import animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.LifeStealBlade;
import animething.customitemsystem.EmpericalSeasonSeven.MoonLightBlade.MoonLightBlade;
import animething.customitemsystem.EmpericalSeasonSeven.SoulCrossbowCode.SoulCrossbow;
import animething.customitemsystem.EmpericalSeasonSeven.SunriseBlade.SunriseBlade;
import animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.TridentOfPower;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class Main extends JavaPlugin {

    public CustomItemRegistry registry;
    private CombatLogManager combatLogManager;

    @Override
    public void onEnable() {
        AbilityRegistry.main = this;
        registry = new CustomItemRegistry(this);
        combatLogManager = new CombatLogManager(this);

        registry.AddItemToList(new TridentOfPower(this));
        registry.AddItemToList(new SoulCrossbow(this));
        registry.AddItemToList(new LifeStealBlade(this));
        registry.AddItemToList(new AxeOfTheGods(this));
        registry.AddItemToList(new GemstonePickaxe(this));
        registry.AddItemToList(new RubyGemstone(this));
        registry.AddItemToList(new JadeGemstone(this));
        registry.AddItemToList(new AmberGemstone(this));
        registry.AddItemToList(new TopazGemstone(this));
        registry.AddItemToList(new JungleMachete(this));
        registry.AddItemToList(new SunriseBlade(this));
        registry.AddItemToList(new MoonLightBlade(this));

        Objects.requireNonNull(getCommand("givecustomitem")).setExecutor(new GiveCustomItemCommand(this, registry));
        Objects.requireNonNull(getCommand("givecustomitem")).setTabCompleter(new GiveCustomItemTabCompleter(registry));

        AbilityListener abilityListener = new AbilityListener(registry, this);
        abilityListener.DisplayCooldown();
        abilityListener.handlePassive();
        abilityListener.handlePassiveInInventory();
        Bukkit.getPluginManager().registerEvents(abilityListener, this);

        Bukkit.getPluginManager().registerEvents(new MaceCooldown(this), this);

        //recipes
        new GemstonePickaxeRecipe(this);
        new GemstonePickaxeCraftListener(this);

        getServer().getPluginManager().registerEvents(new BlackFlashListener(), this);
        getServer().getPluginManager().registerEvents(combatLogManager, this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
