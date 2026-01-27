package animething.customitemsystem.EmpericalSeasonSeven.AxeOfTheGodsCode.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;
import java.util.logging.Level;

public class AxeThrowAbility extends Ability implements Listener {

    private static final Logger log = LoggerFactory.getLogger(AxeThrowAbility.class);
    private final Main _main;

    public AxeThrowAbility(Main _main) {
        super(
                "Axe Throw",
                AbilityType.RightClick,
                true,
                true,
                "The user can throw a copy of the axe in any direction, and when it lands it will strike the surrounding area with light",
                true
        );

        this._main = _main;

        Bukkit.getPluginManager().registerEvents(this, _main);
    }

    @Override
    public boolean ClickAbility(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        event.setCancelled(true);

        Location launchLocation = player.getEyeLocation();
        ArmorStand armorStand = player.getWorld().spawn(launchLocation, ArmorStand.class);
        armorStand.setInvisible(true);
        armorStand.setInvulnerable(true);
        armorStand.setMarker(true);
        armorStand.setItemInHand(item);
        armorStand.setRightArmPose(new EulerAngle(Math.toRadians(0), Math.toRadians(0), Math.toRadians(0)));

        Vector direction = launchLocation.getDirection().normalize();
        direction.multiply(3);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!armorStand.isValid()) {
                    this.cancel();
                    return;
                }

                for (Entity entity : armorStand.getNearbyEntities(1, 1, 1)) {
                    if (entity instanceof Player && entity != player) {
                        Beam(event, armorStand.getLocation());
                        armorStand.remove();
                        this.cancel();
                        return;
                    }
                }

                Location newLocation = armorStand.getLocation().add(direction);
                if (newLocation.getBlock().getType().isSolid() || armorStand.isOnGround() || armorStand.isInWater()) {

                    Beam(event, armorStand.getLocation());
                    armorStand.remove();
                    this.cancel();
                    return;
                }

                armorStand.teleport(newLocation);
            }
        }.runTaskTimer(_main, 1L, 1L);

        return true;
    }

    public void Beam(PlayerInteractEvent event, Location location) {
        Player player = event.getPlayer();
        location.setDirection(new Vector(90, 0, 0));

        ItemStack item = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta = item.getItemMeta();
        meta.setCustomModelData(1);
        item.setItemMeta(meta);

        ItemStack item2 = new ItemStack(Material.DIAMOND_SWORD);
        ItemMeta meta2 = item2.getItemMeta();
        meta2.setCustomModelData(2);
        item2.setItemMeta(meta2);

        ItemDisplay visuals = player.getWorld().spawn(location, ItemDisplay.class);
        visuals.setItemStack(item);

        ItemDisplay visuals2 = player.getWorld().spawn(location, ItemDisplay.class);
        visuals2.setItemStack(item2);

        Transformation transformation = visuals.getTransformation();
        transformation.getTranslation().set(0, 23 - 7, 0);
        transformation.getScale().set(0.1, 15, 0.1);
        visuals.setTransformation(transformation);

        Transformation transformation2 = visuals.getTransformation();
        transformation2.getTranslation().set(0, 47 - 7, 0);
        transformation2.getScale().set(3, 15, 3);
        visuals2.setTransformation(transformation2);

        new BukkitRunnable() {
            @Override
            public void run() {
                GameProfile gameProfile = new GameProfile(UUID.randomUUID(), "a");

                MinecraftServer minecraftServer = ((CraftServer) Bukkit.getServer()).getServer();
                ServerLevel serverWorld = ((CraftWorld) event.getPlayer().getWorld()).getHandle();
                ServerPlayer serverPlayer = new ServerPlayer(minecraftServer, serverWorld, gameProfile, ClientInformation.createDefault());

                SynchedEntityData synchedEntityData = serverPlayer.getEntityData();
                synchedEntityData.set(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE), (byte) 127);

                if (Bukkit.getPlayer("a") == null) {
                    Bukkit.getLogger().log(Level.SEVERE, "Player a is null");
                }

                event.getPlayer().getWorld().createExplosion(Bukkit.getPlayer("a"), location, 3f, false, true);

                float damage = 15f;
                for (Entity entity : event.getPlayer().getWorld().getEntities()) {
                    if (entity instanceof LivingEntity livingEntity) {
                        double distance = livingEntity.getLocation().distance(location);

                        if (distance > 9) continue;

                        double playerDamage = (1 - (distance / 9)) * damage;
                        double newHealth = livingEntity.getHealth() - playerDamage;
                        if (newHealth < 0) newHealth = 0.5;

                        livingEntity.setHealth(newHealth);
                        livingEntity.damage(0.001, event.getPlayer());
                    }
                }
            }
        }.runTaskLater(_main, 3L);

        new BukkitRunnable() {
            private int tick = 0;
            private final int maxTicks = 20;

            @Override
            public void run() {
                if (visuals.isDead() || tick > maxTicks) {
                    visuals.remove();
                    visuals2.remove();
                    this.cancel();
                    return;
                }

                float scaleValue;

                if (tick <= 5) {
                    scaleValue = interpolate(0.1f, 3.0f, tick / 5f); // Linear scale-up
                } else if (tick <= 15) {
                    scaleValue = 3.0f;
                } else {
                    float outProgress = (tick - 15f) / 5f;
                    float outSmooth = outProgress * outProgress * (3 - 2 * outProgress); // Ease-out
                    scaleValue = interpolate(3.0f, 0.1f, outSmooth);
                }

                Transformation transformation = visuals.getTransformation();
                transformation.getScale().set(scaleValue, 15, scaleValue);
                visuals.setTransformation(transformation);

                tick++;
            }

            private float interpolate(float start, float end, float fraction) {
                return start + (end - start) * fraction;
            }
        }.runTaskTimer(_main, 0L, 1L);
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity entity = event.getDamager();
        boolean explosion = event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION ||
                event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION;
        event.getEntity().sendMessage(entity.name());

        if (explosion) {
            event.setCancelled(true);
        }
    }
}
