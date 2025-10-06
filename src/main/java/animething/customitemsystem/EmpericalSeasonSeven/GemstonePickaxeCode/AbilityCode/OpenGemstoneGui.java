package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.BaseCustomItemCode.CreateItem;
import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.AmberGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.JadeGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.RubyGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.TopazGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstonePickaxe;
import animething.customitemsystem.InventoryBaseCode.CustomInventory;
import animething.customitemsystem.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

public class OpenGemstoneGui extends Ability implements Listener {

    private final Main _main;
    private static CustomInventory customInventory = null;
    private UUID customItemUUID = null;

    private static final HashMap<UUID, UUID> customItemUUIDMap = new HashMap<>(); //PlayerUUID, ItemUUID
    private static final HashMap<UUID, Inventory> playerInventoryMap = new HashMap<>();

    public static final HashMap<UUID, Integer> rubyCountMap = new HashMap<>();
    public static final HashMap<UUID, Boolean> hasTopazMap = new HashMap<>();

    public OpenGemstoneGui(Main _main) {
        super(
                "Gemstone Applicator",
                AbilityType.ShiftRightClick,
                false,
                false,
                "Opens the GUI where you can put in and take out gemstones",
                true
        );
        this._main = _main;

        Bukkit.getPluginManager().registerEvents(this, _main);
    }

    @Override
    public boolean ShiftClickAbility(PlayerInteractEvent event) throws IOException {
        Player player = event.getPlayer();
        player.sendMessage(Component.text("1"));

        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);

        customInventory = new CustomInventory("Gemstone Pickaxe Storage", "#5d6187", 3, _main);
        customInventory.AddBlockedItem(BlankItem());
        customInventory.AddBlockedItem(Material.DIAMOND_PICKAXE);

        customItemUUID = GetItemUUID(player.getInventory().getItemInMainHand());
        customItemUUIDMap.put(player.getUniqueId(), customItemUUID);

        UUID uuid = GetItemUUID(player.getInventory().getItemInMainHand());

        File dir = new File(_main.getDataFolder(), "GemstonePickaxeStorage");
        if (!dir.exists()) dir.mkdirs(); // create parent directories

        File file = new File(dir, uuid + ".txt");
        if (!file.exists()) file.createNewFile();


        player.sendMessage(Component.text("2"));

        String[] gemstones = new String[5];
        ItemStack[] content = new ItemStack[27];

        Arrays.fill(content, 0, 9, BlankItem());
        Arrays.fill(content, 18, 27, BlankItem());
        content[9] = BlankItem();
        content[10] = BlankItem();
        content[16] = BlankItem();
        content[17] = BlankItem();

        List<String> lines = Files.readAllLines(file.toPath());
        for (int i = 0; i < lines.size() && i < 5; i++) {
            String line = lines.get(i);
            if (line != null && !line.trim().isEmpty()) {
                gemstones[i] = line.trim().toUpperCase(); // Ensure no leading/trailing spaces
            } else {
                gemstones[i] = "EMPTY"; // Mark as empty if the line is null or empty
            }
        }

        player.sendMessage(Component.text("3"));

        for (int i = 0; i < gemstones.length; i++) {
            if (gemstones[i] == null) {
                content[11 + i] = new ItemStack(Material.AIR);
                continue;
            }

            switch (gemstones[i]) {
                case "EMPTY" -> content[11 + i] = new ItemStack(Material.AIR);
                case "JADE" -> content[11 + i] = CreateGemstone(Gemstone.Jade);
                case "AMBER" -> content[11 + i] = CreateGemstone(Gemstone.Amber);
                case "TOPAZ" -> content[11 + i] = CreateGemstone(Gemstone.Topaz);
                case "RUBY" -> content[11 + i] = CreateGemstone(Gemstone.Ruby);
            }
        }

        player.sendMessage(Component.text("4"));

        Inventory inv = customInventory.OpenCustomInventory(player);
        inv.setContents(content);
        player.openInventory(inv);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (CustomInventory.isInGui.getOrDefault(player.getUniqueId(), false) == false) {
                    this.cancel();
                } else {

                    playerInventoryMap.put(player.getUniqueId(), player.getOpenInventory().getTopInventory());

                    UUID itemUUID = GetItemUUID(event.getPlayer().getInventory().getItemInMainHand());
                    if (itemUUID == null) {
                        event.getPlayer().closeInventory();
                    }
                }
            }
        }.runTaskTimer(_main, 0L, 1L);

        CustomInventory.isInGui.put(player.getUniqueId(), true);
        player.sendMessage(Component.text("5"));

        return true;
    }

    @EventHandler
    public void OnInventoryClick(InventoryClickEvent event) {

        UUID itemCustomUUID = customItemUUIDMap.getOrDefault(event.getWhoClicked().getUniqueId(), null);

        if (customInventory == null) return;

        if (!CustomInventory.isInGui.getOrDefault(event.getWhoClicked().getUniqueId(), false)) return;

        UUID itemUUID = GetItemUUID(event.getWhoClicked().getInventory().getItemInMainHand());
        if (itemUUID == null) {
            event.getWhoClicked().closeInventory();
        }
    }

    @EventHandler
    public void OnInventoryClose(InventoryCloseEvent event) {

        Player player = (Player) event.getPlayer();

        if (!playerInventoryMap.containsKey(player.getUniqueId())) return;

        saveInventory(player);

        HandlerList.unregisterAll(this);
    }

    private void saveInventory(Player player) {
        UUID itemUUID = customItemUUIDMap.getOrDefault(player.getUniqueId(), null);
        if (itemUUID == null) {
            player.sendMessage(ChatColor.RED + "Error: Could not find item UUID");
            return;
        }

        player.playSound(player.getLocation(), Sound.BLOCK_ENCHANTMENT_TABLE_USE, 1.0f, 1.0f);

        try {
            File dir = new File(_main.getDataFolder(), "GemstonePickaxeStorage");
            if (!dir.exists()) dir.mkdirs();

            File file = new File(dir, itemUUID + ".txt");
            if (!file.exists()) file.createNewFile();

            List<String> gemstones = new ArrayList<>();

            Inventory inv = playerInventoryMap.getOrDefault(player.getUniqueId(), null);
            if (inv == null) {
                player.sendMessage(ChatColor.RED + "Error: Could not access inventory");
                return;
            }

            ItemStack[] contents = inv.getContents();
            if (contents == null) {
                player.sendMessage(ChatColor.RED + "Error: Inventory contents are null");
                return;
            }

            player.sendMessage(ChatColor.YELLOW + "" + contents.length);

            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
                for (int i = 11; i < 16; i++) {
                    ItemStack item = contents[i];
                    if (item != null) player.sendMessage(item.toString());
                    String gemstone = "EMPTY";
                    if (item != null && item.getType() != Material.AIR && item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                        gemstone = PlainTextComponentSerializer.plainText().serialize(item.displayName());
                        gemstone = switch (gemstone) {
                            case "[Amber Gemstone]" -> "AMBER";
                            case "[Topaz Gemstone]" -> "TOPAZ";
                            case "[Ruby Gemstone]" -> "RUBY";
                            case "[Jade Gemstone]" -> "JADE";
                            default -> "EMPTY";
                        };

                        if (!gemstone.equals("EMPTY")) {
                            gemstones.add(gemstone);
                        }
                    }
                    writer.write(gemstone);
                    writer.newLine();
                }
                writer.flush();

                UpdateLore(gemstones, player);
                UpdateEnchantments(gemstones, player);

                player.sendMessage(ChatColor.GREEN + "Gemstone inventory saved successfully!");

                playerInventoryMap.remove(player.getUniqueId());
            }
        } catch (Exception e) {
            player.sendMessage(ChatColor.RED + "An error occurred while saving: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void UpdateEnchantments(List<String> gemstones, Player player) {
        ItemStack targetItem = null;
        UUID itemUUID;
        UUID itemCustomUUID = customItemUUIDMap.getOrDefault(player.getUniqueId(), null);

        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                itemUUID = GetItemUUID(item);
                if (itemCustomUUID != null && itemCustomUUID.equals(itemUUID)) {
                    targetItem = item;
                    break;
                }
            }
        }

        if (targetItem == null) return;

        int efficiency = 5;
        int fortune = 3;

        for (String gemstone : gemstones) {
            if (gemstone.equals("JADE")) fortune++;
            if (gemstone.equals("AMBER")) efficiency++;
        }

        ItemMeta meta = targetItem.getItemMeta();
        meta.addEnchant(Enchantment.EFFICIENCY, efficiency, true);
        meta.addEnchant(Enchantment.FORTUNE, fortune, true);
        targetItem.setItemMeta(meta);
    }

    private void UpdateLore(List<String> gemstones, Player player) {
        ItemStack targetItem = null;
        UUID itemUUID;
        UUID itemCustomUUID = customItemUUIDMap.getOrDefault(player.getUniqueId(), null);

        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                itemUUID = GetItemUUID(item);
                if (itemCustomUUID != null && itemCustomUUID.equals(itemUUID)) {
                    targetItem = item;
                    break;
                }
            }
        }

        if (targetItem == null) return;

        CustomItem baseGemstonePickaxe = new GemstonePickaxe(_main);
        List<Ability> abilities = baseGemstonePickaxe.getAbilityList();

        boolean hasTopaz = false;
        boolean hasRuby = false;
        int rubyCount = 0;
        for (String gemstone : gemstones) {
            if (gemstone.equals("TOPAZ")) {
                hasTopaz = true;
            } else if (gemstone.equals("RUBY")) {
                hasRuby = true;
                rubyCount++;
            }
        }

        if (hasTopaz)
            abilities.add(new TopazAbilityDescription());
        if (hasRuby)
            abilities.add(new RubyAbilityDescription());

        rubyCountMap.put(customItemUUID, rubyCount);
        hasTopazMap.put(customItemUUID, hasTopaz);

        CreateItem createItem = new CreateItem(_main);
        ItemStack newItem = createItem.RecreateItemDescription(targetItem, abilities, baseGemstonePickaxe.getFirstLoreColor(), baseGemstonePickaxe.getFirstLoreColor());

        int slot = player.getInventory().first(targetItem);
        if (slot >= 0) {
            player.getInventory().setItem(slot, newItem);
        }
    }

    private ItemStack BlankItem() {
        ItemStack item = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(Component.text(""));
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack CreateGemstone(Gemstone gemstone) {
        CustomItem item = switch (gemstone) {
            case Amber -> new AmberGemstone(_main);
            case Topaz -> new TopazGemstone(_main);
            case Ruby -> new RubyGemstone(_main);
            default -> new JadeGemstone(_main);
        };
        return new CreateItem(_main).CreateCustomItem(
                item
        );
    }

    public UUID GetItemUUID(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;

        NamespacedKey key = new NamespacedKey(_main, "uuid");
        if (meta.getPersistentDataContainer().has(key, PersistentDataType.STRING)) {
            String uuidString = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
            return uuidString != null ? UUID.fromString(uuidString) : null;
        }
        return UUID.randomUUID();
    }
}

