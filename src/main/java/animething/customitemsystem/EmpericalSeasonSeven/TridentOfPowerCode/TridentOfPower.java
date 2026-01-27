package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode;

import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.BaseCustomItemCode.Rarity;
import animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode.*;
import animething.customitemsystem.Main;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;

public class TridentOfPower extends CustomItem {
    public TridentOfPower(Main _main) {
        super(
                "Trident Of Power",
                Material.BOW,
                Rarity.Mythic,
                25,
                "#FFC6FF",
                _main,
                8
        );

        AddAbility(new TOPToggleMode(_main));
        AddAbility(new TOPRiptide(_main));
        AddAbility(new TOPBlockBowNoises());
        AddAbility(new TOPCheckForArrow(_main));
        AddAbility(new TOPThrow(_main));
        AddAbility(new TOPSlamAbility(_main));
        AddAbility(new TOPPassiveAbility(_main));

        NamespacedKey damageKey = new NamespacedKey(_main, "attack_damage_modifier");
        NamespacedKey speedKey = new NamespacedKey(_main, "attack_speed_modifier");

        AttributeModifier attackDamageModifier = new AttributeModifier(
                damageKey,
                11.0,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlotGroup.HAND
        );

        AttributeModifier attackSpeedModifier = new AttributeModifier(
                speedKey,
                -2.4,
                AttributeModifier.Operation.ADD_NUMBER,
                EquipmentSlotGroup.HAND
        );

        AddAttributeModifier(Attribute.GENERIC_ATTACK_DAMAGE, attackDamageModifier);
        AddAttributeModifier(Attribute.GENERIC_ATTACK_SPEED, attackSpeedModifier);

        AddEnchantment(Enchantment.INFINITY, 1);
    }
}
