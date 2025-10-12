package animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.CustomItemRegistry;
import animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.LifeStealBlade;
import animething.customitemsystem.Main;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class LifeStealPassiveInInventory extends Ability {

    private final Main _main;
    private final CustomItemRegistry _customItemRegistry;

    public LifeStealPassiveInInventory(Main _main, CustomItemRegistry _customItemRegistry) {
        super(
                "Passive In Inventory",
                AbilityType.PassiveInInventory,
                false,
                false,
                "When the user kills a player, their max health is increased by 1 when they are holding the weapon. This caps at 5 extra hearts",
                false
        );

        this._main = _main;
        this._customItemRegistry = _customItemRegistry;
    }

    @Override
    public boolean PassiveInInventory(Player player) {
        final ItemStack[] items = player.getInventory().getContents();
        boolean hasLifeStealBlade = false;

        for (ItemStack item : items) {
            if (item == null || item.getType() == Material.AIR) continue;
            CustomItem customItem = getCustomItem(item);
            if (customItem instanceof LifeStealBlade) { hasLifeStealBlade = true; break; }
        }

        // Per-player kills (1 heart == 2 health). cap already enforced in getKills()
        float kills = LifeStealKillAbility.kills;
        double playerMaxHealth = 20.0 + (kills);

        AttributeInstance healthAttribute = player.getAttribute(Attribute.GENERIC_MAX_HEALTH);
        if (healthAttribute == null) return true;

        healthAttribute.setBaseValue(playerMaxHealth);
        player.setHealth(Math.min(player.getHealth(), healthAttribute.getBaseValue()));

        return true;
    }


    private CustomItem getCustomItem(ItemStack item) {
        if (item == null || item.getItemMeta() == null) return null;
        return _customItemRegistry.getCustomItems().stream()
                .filter(customItem -> {
                    NamespacedKey key = new NamespacedKey(_main, customItem.getItemName().replace(" ", "_"));
                    return item.getItemMeta().getPersistentDataContainer().has(key);
                })
                .findFirst()
                .orElse(null);
    }
}
