package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class TOPPassiveAbility extends Ability {
    private final Main _main;
    private final static HashMap<UUID, Double> waterPowerCounter = new HashMap<>();
    private final static HashMap<UUID, Long> lastIncrementTime = new HashMap<>();
    private final static HashMap<UUID, Long> lastApplyEffectTime = new HashMap<>();

    public TOPPassiveAbility(Main _main) {
        super(
                "Power Of The Sea",
                AbilityType.Passive,
                false,
                false,
                "When the trident is in Travel Mode, amd player is in water, every 5 seconds they gain 1 energy. If they are in combat mode, they gain strength II and speed II."
                        + "The effects stop getting applied when they reach 0 energy",
                true
        );

        this._main = _main;
    }

    @Override
    public boolean Passive(Player player) {
        if (!TOPToggleMode.mode.containsKey(player.getUniqueId()))
            TOPToggleMode.mode.put(player.getUniqueId(), false);

        if (TOPToggleMode.mode.get(player.getUniqueId())) {
            if (waterPowerCounter.get(player.getUniqueId()) > 0) {
                if (!lastApplyEffectTime.containsKey(player.getUniqueId())) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 41, 1));
                    player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 41, 1));
                    lastApplyEffectTime.put(player.getUniqueId(), System.currentTimeMillis());
                } else {
                    if (System.currentTimeMillis() - lastApplyEffectTime.get(player.getUniqueId()) > 1000) {
                        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 41, 1));
                        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 41, 1));
                        lastApplyEffectTime.put(player.getUniqueId(), System.currentTimeMillis());
                        waterPowerCounter.put(player.getUniqueId(), waterPowerCounter.get(player.getUniqueId()) - 1);
                    }
                }
            }
        } else {
            if (player.getWorld().getBlockAt(player.getLocation()).getType() == Material.WATER) {
                if (!lastIncrementTime.containsKey(player.getUniqueId())) {
                    lastIncrementTime.put(player.getUniqueId(), System.currentTimeMillis());
                    waterPowerCounter.put(player.getUniqueId(), 0.0);
                } else {
                    if (System.currentTimeMillis() - lastIncrementTime.get(player.getUniqueId()) > 5000) {
                        lastIncrementTime.put(player.getUniqueId(), System.currentTimeMillis());
                        waterPowerCounter.put(player.getUniqueId(), waterPowerCounter.get(player.getUniqueId()) + 1);
                    }
                }
            }
        }

        if (!waterPowerCounter.containsKey(player.getUniqueId())) {
            waterPowerCounter.put(player.getUniqueId(), 0.0);
        }

        AddLoreToItem(player);

        return true;
    }

    private void AddLoreToItem(Player player) {
        CustomItem customItem = GetCustomItem(player.getInventory().getItemInMainHand());
        assert customItem != null;

        ItemStack item = player.getInventory().getItemInMainHand();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        List<Component> lore = meta.lore();
        if (lore == null) lore = new ArrayList<>();

        boolean loreUpdated = false;
        Component updatedLine = Component.text("Trident Energy : ")
                .color(TextColor.fromHexString(customItem.getFirstLoreColor()))
                .decorate(TextDecoration.BOLD)
                .append(Component.text(waterPowerCounter.get(player.getUniqueId()).toString()));

        for (int i = 0; i < lore.size(); i++) {
            if (PlainTextComponentSerializer.plainText().serialize(lore.get(i)).startsWith("Trident Energy :")) {
                lore.set(i, updatedLine);
                loreUpdated = true;
                break;
            }
        }

        if (!loreUpdated) {
            lore.add(Component.text(""));
            lore.add(updatedLine);
        }

        meta.lore(lore);
        item.setItemMeta(meta);
    }

    private CustomItem GetCustomItem(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return null;

        List<CustomItem> customItems = _main.registry.getCustomItems();

        for (CustomItem items : customItems){
            NamespacedKey key = new NamespacedKey(_main, items.getItemName().replace(" ", "_"));

            if (item.getItemMeta().getPersistentDataContainer().has(key)) {
                return items;
            }
        }

        return null;
    }
}
