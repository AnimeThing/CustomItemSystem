package animething.customitemsystem.EmpericalSeasonSeven.GemstonePickaxeCode.AbilityCode;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;

import java.util.Random;
import java.util.UUID;

public class HandleGemstones extends Ability {

    private final Main _main;

    public HandleGemstones(Main _main) {
        super(
                "HandleGemstones",
                AbilityType.BlockBroken,
                false,
                false,
                "When a ore is broken, it has a 15% chance to drop the block variant instead",
                false
        );

        this._main = _main;
    }

    @Override
    public boolean BlockBrokenAbility(BlockBreakEvent event) {

        if (new Random().nextInt(100) > 5) return false;

        boolean hasTopaz = OpenGemstoneGui.hasTopazMap.getOrDefault(GetItemUUID(event.getPlayer().getInventory().getItemInMainHand()), false);

        if (!hasTopaz) return false;

        event.setDropItems(false);

        switch (event.getBlock().getType()) {
            case COAL_ORE, DEEPSLATE_COAL_ORE -> SpawnItem(Material.COAL_BLOCK, event.getBlock().getWorld(), event.getBlock().getLocation());
            case IRON_ORE, DEEPSLATE_IRON_ORE -> SpawnItem(Material.IRON_BLOCK, event.getBlock().getWorld(), event.getBlock().getLocation());
            case GOLD_ORE, DEEPSLATE_GOLD_ORE -> SpawnItem(Material.GOLD_BLOCK, event.getBlock().getWorld(), event.getBlock().getLocation());
            case REDSTONE_ORE, DEEPSLATE_REDSTONE_ORE -> SpawnItem(Material.REDSTONE_BLOCK, event.getBlock().getWorld(), event.getBlock().getLocation());
            case LAPIS_ORE, DEEPSLATE_LAPIS_ORE -> SpawnItem(Material.LAPIS_BLOCK, event.getBlock().getWorld(), event.getBlock().getLocation());
            case COPPER_ORE, DEEPSLATE_COPPER_ORE -> SpawnItem(Material.COPPER_BLOCK, event.getBlock().getWorld(), event.getBlock().getLocation());
            case EMERALD_ORE, DEEPSLATE_EMERALD_ORE -> SpawnItem(Material.EMERALD_BLOCK, event.getBlock().getWorld(), event.getBlock().getLocation());
            case DIAMOND_ORE, DEEPSLATE_DIAMOND_ORE -> SpawnItem(Material.DIAMOND_BLOCK, event.getBlock().getWorld(), event.getBlock().getLocation());
        }

        return true;
    }

    private void SpawnItem(Material material, World world, Location location) {
        world.dropItemNaturally(location, new ItemStack(material));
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
