package animething.customitemsystem.AdditionalCode;

import animething.customitemsystem.Main;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MaceCooldown implements Listener {

    private final Main _main;

    private final Map<UUID, Long> maceCooldown = new HashMap<>();

    public MaceCooldown(Main _main) {
        this._main = _main;
    }

    @EventHandler
    public void onEntityDamageEntityMace(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        ItemStack itemUsed = player.getInventory().getItemInMainHand();

        if (!isMace(itemUsed)) return;

        UUID uuid = player.getUniqueId();
        long currentTime = System.currentTimeMillis();

        long cooldownTime = 40_000;

        if (maceCooldown.containsKey(uuid)) {
            long expireTime = maceCooldown.get(uuid);
            if (currentTime < expireTime) {
                long remaining = expireTime - currentTime;
                double seconds = remaining / 1000.0;
                player.sendMessage("§cYour mace is on cooldown for " + String.format("%.1f", seconds) + "s.");
                event.setCancelled(true);
                return;
            }
        }

        // Put player on cooldown
        maceCooldown.put(uuid, currentTime + cooldownTime);
        updateMaceCooldownVisual(player, cooldownTime);
    }

    private void updateMaceCooldownVisual(Player player, long durationMillis) {
        int ticks = (int) (durationMillis / 50);
        player.setCooldown(Material.MACE, ticks);
    }


    private boolean isMace(ItemStack item) {
        return item != null && item.getType() == Material.MACE;
    }

}
