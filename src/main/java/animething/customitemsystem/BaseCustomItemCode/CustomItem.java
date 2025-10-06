package animething.customitemsystem.BaseCustomItemCode;

import animething.customitemsystem.Main;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;

import java.util.ArrayList;
import java.util.List;

public abstract class CustomItem {
    private final String _itemName;
    private final Material _itemMaterial;
    private final int _cooldownDuration;
    private final List<EnchantmentInstance> _enchantments = new ArrayList<>();
    private final List<Ability> _abilityList = new ArrayList<>();
    private final List<AttributeInstance> _attributes = new ArrayList<>();
    private final String _firstLoreColor;
    private final Rarity _rarity;
    private String _secondLoreColor = "";
    private final int _customModelData;
    private String _skullTexture = null;

    public CustomItem(String _itemName, Material _itemMaterial, Rarity _rarity, int _cooldownDuration, String _firstLoreColor, Main _main, int _customModelData) {
        this._itemName = _itemName;
        this._itemMaterial = _itemMaterial;
        this._rarity = _rarity;
        this._cooldownDuration = _cooldownDuration;
        this._firstLoreColor = _firstLoreColor;
        this._customModelData = _customModelData;
        this._secondLoreColor = _firstLoreColor;
    }

    //getters
    public String getItemName() { return _itemName; }
    public Material getItemMaterial() { return _itemMaterial; }
    public Rarity getRarity() { return _rarity; }
    public List<Ability> getAbilityList () { return _abilityList; }
    public Ability getAbility (int abilityItemIndex) { return _abilityList.get(abilityItemIndex); }
    public List<AttributeInstance> getAttributes () { return _attributes; }
    public AttributeInstance getAttribute (int attributeIndex) { return _attributes.get(attributeIndex); }
    public List<EnchantmentInstance> getEnchantments() { return _enchantments; }
    public int getCooldownDuration () { return _cooldownDuration; }
    public String getFirstLoreColor () { return _firstLoreColor; }
    public String getSecondLoreColor () { return _secondLoreColor; }
    public int getCustomModelData() { return _customModelData; }
    public String getSkullTexture() { return _skullTexture; }

    //adders
    public void AddAbility(Ability ability) { _abilityList.add(ability); }
    public void AddAttributeModifier(Attribute attribute, AttributeModifier attributeModifier) { _attributes.add(new AttributeInstance(attribute, attributeModifier)); }
    public void AddEnchantment(Enchantment enchantment, int level) { _enchantments.add(new EnchantmentInstance(enchantment, level)); }

    //setters
    public void SetSkullTexture(String _skullTexture) {
        this._skullTexture = _skullTexture;
    }

    public void SetSecondColour(String _secondLoreColor) {
        this._secondLoreColor = _secondLoreColor;
    }
}
