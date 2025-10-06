package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.BaseCustomItemCode.CreateItem;
import animething.customitemsystem.BaseCustomItemCode.CustomItem;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.AmberGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.JadeGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.RubyGemstone;
import animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.GemstoneItem.TopazGemstone;
import animething.customitemsystem.Main;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Random;
import java.util.UUID;

//move topaz buff to 5%

//jade -> fortune
//amber -> efficiency
//topaz -> block variant
//ruby -> increased odds
//period -> 4x4 area broken (w/ cooldown)

public class DropGemstoneAbility extends Ability {

    private final Main _main;

    private final static HashMap<UUID, Double> stoneMined = new HashMap<>();
    private final static HashMap<UUID, Double> netherrackMined = new HashMap<>();

    private final double stoneMinedRequirement = 1;
    private final double netherrackMinedRequirement = 1;

    public DropGemstoneAbility(Main _main) {
        super(
                "Lucky Mine Man",
                AbilityType.BlockBroken,
                false,
                false,
                "When a stone block is broken, there is a chance a gemstone is dropped",
                true
        );

        this._main = _main;
    }

    @Override
    public boolean BlockBrokenAbility(BlockBreakEvent event) {

        UUID playerUUID = event.getPlayer().getUniqueId();
        Block block = event.getBlock();

        int rubyCount = OpenGemstoneGui.rubyCountMap.getOrDefault(GetItemUUID(event.getPlayer().getInventory().getItemInMainHand()), 0);

        //optomise
        if (block.getType() == Material.DEEPSLATE || block.getType() == Material.STONE) {
            if (stoneMined.containsKey(playerUUID))
                stoneMined.put(playerUUID, stoneMined.get(playerUUID) + 1);
            else
                stoneMined.put(playerUUID, 0.0);
        } else if (block.getType() == Material.NETHERRACK) {
            if (netherrackMined.containsKey(playerUUID))
                netherrackMined.put(playerUUID, netherrackMined.get(playerUUID) + 1 + rubyCount);
            else
                netherrackMined.put(playerUUID, 0.0);
        }

        if (stoneMined.getOrDefault(playerUUID, 0.0) >= stoneMinedRequirement) {
            Random random = new Random();

            int randomGemstone = random.nextInt(100);

            if (randomGemstone <= 47) {
                DropGemstone(block.getWorld(), block.getLocation(), Gemstone.Jade);
            } else if (randomGemstone <= 95) {
                DropGemstone(block.getWorld(), block.getLocation(), Gemstone.Amber);
            } else {
                DropGemstone(block.getWorld(), block.getLocation(), Gemstone.Topaz);
            }

            stoneMined.put(playerUUID, 0.0);
        }
        if (netherrackMined.getOrDefault(playerUUID, 0.0) >= netherrackMinedRequirement) {
            DropGemstone(block.getWorld(), block.getLocation(), Gemstone.Ruby);

            netherrackMined.put(playerUUID, 0.0);
        }

        return true;
    }

    //String itemName, Material itemMaterial, List<Ability> abilities, List<AttributeModifier> attributes, String loreColor, ItemType itemType, int itemCustomModelData, String skullTexture
    private void DropGemstone(World world, Location location, Gemstone gemstone) {
        CustomItem item;

        switch (gemstone) {
            case Amber -> item = new AmberGemstone(_main);
            case Topaz -> item = new TopazGemstone(_main);
            case Ruby -> item = new RubyGemstone(_main);
            default -> item = new JadeGemstone(_main);
        }

        CreateItem createItem = new CreateItem(_main);

        ItemStack itemStack = createItem.CreateCustomItem(item);

        world.dropItemNaturally(location, itemStack);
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
