package animething.customitemsystem.BaseCustomItemCode;

import animething.customitemsystem.Main;
import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.awt.*;
import java.util.*;
import java.util.List;

public class CreateItem {
    private final Main main;
    private final HashMap<AbilityType, String> abilityTypeStringHashMap = new HashMap<>();

    public CreateItem(Main main) {
        this.main = main;
        CreateTypeStringMap();
    }

    private void CreateTypeStringMap() {
        abilityTypeStringHashMap.put(AbilityType.Passive, "[Passive]");
        abilityTypeStringHashMap.put(AbilityType.PassiveInInventory, "[In Inventory]");
        abilityTypeStringHashMap.put(AbilityType.LeftClick, "[Left Click]");
        abilityTypeStringHashMap.put(AbilityType.RightClick, "[Right Click]");
        abilityTypeStringHashMap.put(AbilityType.ShiftLeftClick, "[Shift + Left Click]");
        abilityTypeStringHashMap.put(AbilityType.ShiftRightClick, "[Shift + Right Click]");
        abilityTypeStringHashMap.put(AbilityType.Shift, "[Shift]");
        abilityTypeStringHashMap.put(AbilityType.ProjectileLand, "[Projectile Land]");
        abilityTypeStringHashMap.put(AbilityType.ProjectileShot, "[Projectile Shot]");
        abilityTypeStringHashMap.put(AbilityType.BowShot, "[Projectile Shot]");
        abilityTypeStringHashMap.put(AbilityType.BlockBroken, "[Block Break]");
        abilityTypeStringHashMap.put(AbilityType.Place, "[Place]");
        abilityTypeStringHashMap.put(AbilityType.ShiftJump, "[Shift + Jump]");
        abilityTypeStringHashMap.put(AbilityType.OnHit, "[On Hit]");
        abilityTypeStringHashMap.put(AbilityType.OnKill, "[On Kill]");
    }

    private String GetEnchantmentName(Enchantment enchantment) {
        if (enchantment == Enchantment.BINDING_CURSE) {
            return "Curse of Binding";
        } else if (enchantment == Enchantment.VANISHING_CURSE) {
            return "Curse of Vanishing";
        }

        String name = enchantment.displayName(1).toString();
        name.replace("_", " ");
        name.toLowerCase();
        return ToTitleCase(name);
    }

    private String ToTitleCase(String givenString) {
        String[] words = givenString.split(" ");
        StringBuffer sb = new StringBuffer();

        for (String word : words) {
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1)).append(" ");
        }

        return sb.toString().trim();
    }

    public ItemStack CreateCustomItem(CustomItem customItem) {

        ItemStack item = new ItemStack(customItem.getItemMaterial());

        CreateName(item, customItem);
        CreateAbilityLore(item, customItem);
        CreatePersistentData(item, customItem);
        CreateEnchantments(item, customItem);
        CreateAttributes(item, customItem);
        if (customItem.getItemMaterial() == Material.PLAYER_HEAD && !customItem.getSkullTexture().isEmpty()) CreateSkullTexture(item, customItem);

        return item;
    }

    private void CreateName(ItemStack item, CustomItem customItem) {
        ItemMeta itemMeta = item.getItemMeta();

        if (Objects.equals(customItem.getFirstLoreColor(), customItem.getSecondLoreColor())) {
            itemMeta.displayName(Component.text(customItem.getItemName()).color(TextColor.fromHexString(customItem.getFirstLoreColor())).decorate(TextDecoration.BOLD));
        } else {
            Component name = CreateGradient(customItem.getItemName(), customItem.getFirstLoreColor(), customItem.getSecondLoreColor()).decorate(TextDecoration.BOLD);
            itemMeta.displayName(name);
        }

        item.setItemMeta(itemMeta);
    }

    public void CreateAbilityLore(ItemStack item, CustomItem customItem) {
        if (item == null || customItem == null) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        List<Component> lore = new ArrayList<>();

        String firstColorHex = customItem.getFirstLoreColor();
        String secondColorHex = customItem.getSecondLoreColor();

        TextColor firstColor = safeTextColor(firstColorHex);
        TextColor secondColor = safeTextColor(secondColorHex);
        boolean gradient = firstColor != null && secondColor != null && !firstColor.equals(secondColor);

        for (Ability ability : customItem.getAbilityList()) {
            if (ability == null || !ability.shouldShowDescription()) continue;

            lore.add(Component.text(" "));

            String abilityName = ability.getAbilityName();
            String abilityType = abilityTypeStringHashMap.getOrDefault(ability.getAbilityType(), "[Unknown]");
            Component titleText;

            if (gradient) {
                Component gradientTitle = CreateGradient(abilityName + ": ", firstColorHex, secondColorHex)
                        .decorate(TextDecoration.BOLD);
                titleText = gradientTitle.append(
                        Component.text(abilityType, NamedTextColor.WHITE).decorate(TextDecoration.BOLD)
                );
            } else if (firstColor != null) {
                titleText = Component.text(abilityName + ": ", firstColor)
                        .decorate(TextDecoration.BOLD)
                        .append(Component.text(abilityType).color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD));
            } else {
                titleText = Component.text(abilityName + ": ", NamedTextColor.GRAY)
                        .decorate(TextDecoration.BOLD)
                        .append(Component.text(abilityType).color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD));
            }

            lore.add(titleText);

            List<String> descriptionLines = SeparateIntoLines(ability.getAbilityDescription());
            for (String line : descriptionLines) {
                lore.add(Component.text(line).color(TextColor.color(0x626262)));
            }
        }

        meta.lore(lore);
        item.setItemMeta(meta);
    }

    public ItemStack RecreateItemDescription(ItemStack item, List<Ability> abilities, String firstLoreColor, String secondLoreColor) {
        if (item == null || abilities == null) return item;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        List<Component> lore = new ArrayList<>();

        TextColor firstColor = safeTextColor(firstLoreColor);
        TextColor secondColor = safeTextColor(secondLoreColor);
        boolean gradient = firstColor != null && secondColor != null && !firstColor.equals(secondColor);

        for (Ability ability : abilities) {
            if (ability == null || !ability.shouldShowDescription()) continue;

            String abilityName = ability.getAbilityName();
            String abilityType = abilityTypeStringHashMap.getOrDefault(ability.getAbilityType(), "[Unknown]");
            Component titleText;

            if (gradient) {
                Component gradientTitle = CreateGradient(abilityName + ": ", firstLoreColor, secondLoreColor)
                        .decorate(TextDecoration.BOLD);
                titleText = gradientTitle.append(
                        Component.text(abilityType, NamedTextColor.WHITE).decorate(TextDecoration.BOLD)
                );
            } else if (firstColor != null) {
                titleText = Component.text(abilityName + ": ", firstColor)
                        .decorate(TextDecoration.BOLD)
                        .append(Component.text(abilityType).color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD));
            } else {
                titleText = Component.text(abilityName + ": ", NamedTextColor.GRAY)
                        .decorate(TextDecoration.BOLD)
                        .append(Component.text(abilityType).color(NamedTextColor.WHITE).decorate(TextDecoration.BOLD));
            }

            lore.add(titleText);

            List<String> descriptionLines = SeparateIntoLines(ability.getAbilityDescription());
            for (String line : descriptionLines) {
                lore.add(Component.text(line).color(TextColor.color(0x626262)));
            }
        }

        meta.lore(lore);
        item.setItemMeta(meta);

        return item;
    }


    private TextColor safeTextColor(String hex) {
        try {
            return TextColor.fromHexString(hex);
        } catch (Exception e) {
            return null;
        }
    }

    private void CreatePersistentData(ItemStack item, CustomItem customItem) {
        ItemMeta meta = item.getItemMeta();

        NamespacedKey key = new NamespacedKey(main, customItem.getItemName().replace(" ", "_")); //replace from name to "Legendary" later, don't feel like fixing code
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, customItem.getItemName().replace(" ", "_"));

        key = new NamespacedKey(JavaPlugin.getPlugin(Main.class), "uuid");
        meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, UUID.randomUUID().toString());

        for (Ability ability : customItem.getAbilityList()) {
            try {
                String sanitizedKey = ability.getAbilityName().replaceAll("[^a-zA-Z0-9/_\\.-]", "_").toLowerCase();
                NamespacedKey abilityKey = new NamespacedKey(main, sanitizedKey);
                meta.getPersistentDataContainer().set(abilityKey, PersistentDataType.STRING, ability.getAbilityName().replaceAll("[^a-zA-Z0-9_]", "_"));
            } catch (IllegalArgumentException iae) {
                Bukkit.getOnlinePlayers().forEach(player -> {
                    player.sendMessage("Ability must have a unique name to work properly");
                });
            }
        }

        item.setItemMeta(meta);
    }

    private void CreateEnchantments(ItemStack item, CustomItem customItem) {
        ItemMeta meta = item.getItemMeta();

        for (EnchantmentInstance enchantmentInstance : customItem.getEnchantments()) {
            meta.addEnchant(enchantmentInstance.enchantment, enchantmentInstance.level, true);
        }

        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);

        item.setItemMeta(meta);
    }

    private void CreateAttributes(ItemStack item, CustomItem customItem) {
        //attributes are going through a re-work, until then attributes won't be added to custom items :D
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        for (AttributeInstance  attributeInstance : customItem.getAttributes()) {
            try {
                meta.addAttributeModifier(attributeInstance.attribute(), attributeInstance.attributeModifier());
            } catch (IllegalArgumentException e) {
                Bukkit.getLogger().warning("Could not apply modifier: " + e.getMessage());
            }
        }

        item.setItemMeta(meta);
    }

    private void CreateSkullTexture(ItemStack item, CustomItem customItem) {
        SkullMeta meta = (SkullMeta) item.getItemMeta();

        String validName = customItem.getItemName().replaceAll("[^a-zA-Z0-9_]", "_");

        PlayerProfile profile = Bukkit.createProfile(UUID.randomUUID(), validName);
        profile.setProperty(new ProfileProperty("textures", customItem.getSkullTexture()));

        meta.setPlayerProfile(profile);

        item.setItemMeta(meta);
    }

    private void CreateItemEnchantmentLore(ItemStack item, CustomItem customItem) {
        ItemMeta meta = item.getItemMeta();
        
        Map<Enchantment, Integer> enchants = meta.getEnchants();
        Set<Enchantment> keys = enchants.keySet();

        List<Component> lore = meta.lore();

        assert lore != null;
        lore.add(Component.text(" "));
        TextColor firstColor = safeTextColor(customItem.getFirstLoreColor());

        for (Enchantment enchant : keys) {
            //skip for now
        }
    }

    private Component CreateGradient(String text, String startHex, String endHex) {
        Color startColor;
        Color endColor;

        try {
            startColor = Color.decode(startHex);
            endColor = Color.decode(endHex);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid color hex code.");
        }

        int length = text.length();
        Component result = Component.empty();

        for (int i = 0; i < length; i++) {
            float ratio = length > 1 ? (float) i / (length - 1) : 0f;

            int red = (int) (startColor.getRed() * (1 - ratio) + endColor.getRed() * ratio);
            int green = (int) (startColor.getGreen() * (1 - ratio) + endColor.getGreen() * ratio);
            int blue = (int) (startColor.getBlue() * (1 - ratio) + endColor.getBlue() * ratio);

            TextColor color = TextColor.color(red, green, blue);
            result = result.append(Component.text(text.charAt(i)).color(color));
        }

        return result;
    }

    //Separates a single string into multiple lines; the words per line are decided based on a parameter called wordsPerLine
    private List<String> SeparateIntoLines(String line) {
        String[] words = line.split(" ");
        List<String> lines = new ArrayList<>();

        StringBuilder lineBuilder = new StringBuilder();
        int wordCount = 0;

        for (String word : words) {
            //if the word count is bigger than 0, and if the remainder of the wordCount when divided by 6 is 0, then we add the current line from the line builder into the list, and then we empty the lineBuilder
            if (wordCount > 0 && wordCount % 6 == 0) {
                lines.add(lineBuilder.toString().trim());
                lineBuilder.setLength(0);
            }

            lineBuilder.append(word).append(" ");
            wordCount++;
        }

        //if the line builder isn't empty, those lines have not been added so we add them here
        if (!lineBuilder.isEmpty())
            lines.add(lineBuilder.toString().trim());

        return lines;
    }
}
