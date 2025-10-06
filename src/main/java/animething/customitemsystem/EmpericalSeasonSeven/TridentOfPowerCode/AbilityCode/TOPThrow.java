package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Transformation;

import java.util.Objects;

public class TOPThrow extends Ability implements Listener {

    private final Main _main;

    public TOPThrow(Main _main) {
        super(
                "Trident Throw",
                AbilityType.BowShot,
                false,
                false,
                "",
                false
        );

        this._main = _main;

        Bukkit.getPluginManager().registerEvents(this, _main);
    }

    @Override
    public boolean BowShootAbility(EntityShootBowEvent event) {

        event.setCancelled(true);
        event.setConsumeItem(false);

        if (!(event.getEntity() instanceof Player player)) return false;

        if (!TOPToggleMode.mode.getOrDefault(player.getUniqueId(), false)) return false;

        ItemStack item = player.getInventory().getItemInMainHand();

        player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));

        Location launchLocation = player.getEyeLocation();

        Trident trident = player.getWorld().spawn(launchLocation, Trident.class);
        trident.setShooter(player);
        trident.setPersistent(false);
        trident.setVelocity(launchLocation.getDirection().normalize().multiply(2.0));
        trident.customName(Component.text("Trident Of Power"));

        ItemDisplay visuals = player.getWorld().spawn(player.getLocation(), ItemDisplay.class);
        visuals.setItemStack(item);
        trident.addPassenger(visuals);

        PlayTridentThrowSound(player, 15);

        Transformation transformation = visuals.getTransformation();
        transformation.getTranslation().set(0, -0.5, -0.25);
        transformation.getLeftRotation().setAngleAxis(Math.toRadians(90), 1, 0, 0);
        visuals.setTransformation(transformation);

        float playerYaw = player.getYaw();

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!trident.isValid() || trident.isDead() || trident.isInBlock()) {
                    trident.remove();
                    visuals.remove();
                    player.getInventory().addItem(item);
                    player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
                    cancel();
                    return;
                }

                if (trident.getLocation().distanceSquared(player.getLocation()) > 3600) {
                    trident.remove();
                    visuals.remove();
                    player.getInventory().addItem(item);
                    player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 1f, 1f);
                    cancel();
                    return;
                }

                visuals.setRotation(playerYaw, trident.getPitch() * -1);
            }
        }.runTaskTimer(_main, 0L, 1L);

        return true;
    }

    @EventHandler
    public void OnTridentHit(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Trident trident) {
            if (event.getEntity() instanceof ArmorStand armorStand) {
                event.setCancelled(true);
                return;
            }
            if (Objects.equals(trident.customName(), Component.text("Trident Of Power"))) {
                event.getEntity().getWorld().strikeLightningEffect(event.getEntity().getLocation());
            }
        }
    }

    public void PlayTridentThrowSound(Player player, int range) {
        Location location = player.getLocation();

        Bukkit.getOnlinePlayers().forEach(onlinePlayer -> {
            if (player.getWorld().equals(onlinePlayer.getWorld()))
                if (player.getLocation().distance(onlinePlayer.getLocation()) <= range)
                    onlinePlayer.playSound(location, Sound.ITEM_TRIDENT_THROW, 1f, 1f);
        });
    }
}
