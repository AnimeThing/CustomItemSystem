package animething.customitemsystem.BaseCustomItemCode;

import org.bukkit.enchantments.Enchantment;

public class EnchantmentInstance {
    public EnchantmentInstance(Enchantment enchantment, int level) {
        this.enchantment = enchantment;
        this.level = level;
    }

    public Enchantment enchantment;
    public int level;
}
