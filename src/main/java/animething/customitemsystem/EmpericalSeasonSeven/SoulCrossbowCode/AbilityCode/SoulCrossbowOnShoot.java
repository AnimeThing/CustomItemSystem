package animething.customitemsystem.EmpericalSeasonSeven.SoulCrossbowCode.AbilityCode;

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
import org.bukkit.*;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Random;
import java.util.UUID;
import java.util.logging.Level;

//might be beneficial to re-write some of this class
public class SoulCrossbowOnShoot extends Ability implements Listener {
    private final Main _main;

    public SoulCrossbowOnShoot(Main _main) {
        super(
                "Soul Shot",
                AbilityType.ProjectileShot,
                true,
                true,
                "Shoots a beam of souls, exploding on impact and corrupting the corrupting area with souls",
                true
        );

        this._main = _main;

        Bukkit.getPluginManager().registerEvents(this, _main);
    }

    @Override
    public boolean ProjectileLaunchAbility(ProjectileLaunchEvent event) {

        Player player = (Player) event.getEntity().getShooter();
        Arrow arrow = (Arrow) event.getEntity();

        if (player == null)
            return false;

        World world = player.getWorld();

        new BukkitRunnable() {
            final Particle.DustOptions dustOptions = new Particle.DustOptions(Color.fromRGB(69, 85, 150), 1.0f);

            @Override
            public void run() {
                if (arrow.isDead() || arrow.isInBlock()) {
                    this.cancel();
                    return;
                }
                world.spawnParticle(Particle.DUST, arrow.getLocation(), 1, 0, 0, 0, 0, dustOptions);
            }
        }.runTaskTimer(_main, 0L, 1L);

        new BukkitRunnable() {
            final Particle.DustOptions circleDust = new Particle.DustOptions(Color.fromRGB(66, 135, 245), 1.0f);
            final int circlePoints = 16;
            final float circleRadius = 1.5f;

            @Override
            public void run() {
                if (arrow.isDead() || arrow.isInBlock()) {
                    this.cancel();
                    return;
                }

                Location center = arrow.getLocation();
                Vector direction = arrow.getVelocity().normalize();
                if (direction.lengthSquared() == 0) return;

                Vector arbitrary = Math.abs(direction.getX()) > 0.9 ? new Vector(0, 1, 0) : new Vector(1, 0, 0);
                Vector v1 = direction.getCrossProduct(arbitrary).normalize().multiply(circleRadius);
                Vector v2 = direction.getCrossProduct(v1).normalize().multiply(circleRadius);

                for (int i = 0; i < circlePoints; i++) {
                    double angle = 2 * Math.PI * i / circlePoints;
                    Vector offset = v1.clone().multiply(Math.cos(angle)).add(v2.clone().multiply(Math.sin(angle)));
                    Location loc = center.clone().add(offset);
                    center.getWorld().spawnParticle(Particle.SOUL, loc, 1, 0, 0, 0, 0);
                }
            }
        }.runTaskTimer(_main, 0L, 1L);

        new BukkitRunnable() {
            final int flamePoints = 4;
            final float flameRadius = 0.8f;

            @Override
            public void run() {
                if (arrow.isDead() || arrow.isInBlock()) {
                    this.cancel();
                    return;
                }

                Location center = arrow.getLocation();
                Vector direction = arrow.getVelocity().normalize();
                if (direction.lengthSquared() == 0) return;

                Vector arbitrary = Math.abs(direction.getX()) > 0.9 ? new Vector(0, 1, 0) : new Vector(1, 0, 0);
                Vector v1 = direction.getCrossProduct(arbitrary).normalize().multiply(flameRadius);
                Vector v2 = direction.getCrossProduct(v1).normalize().multiply(flameRadius);

                for (int i = 0; i < flamePoints; i++) {
                    double angle = 2 * Math.PI * i / flamePoints;
                    Vector offset = v1.clone().multiply(Math.cos(angle)).add(v2.clone().multiply(Math.sin(angle)));
                    Location loc = center.clone().add(offset);
                    center.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, loc, 1, 0, 0, 0, 0);
                }
            }
        }.runTaskTimer(_main, 0L, 1L);

        new BukkitRunnable() {
            @Override
            public void run() {
                if (arrow.isDead() || arrow.isInBlock()) {
                    SoulExplosion(arrow.getWorld(), arrow.getLocation(), player);
                    arrow.remove();
                    this.cancel();
                }
            }
        }.runTaskTimer(_main, 0L, 1L);

        return true;
    }

    private void SoulExplosion(World world, Location location, Player cause) {

        GameProfile gameProfile = new GameProfile(UUID.randomUUID(), "a");

        MinecraftServer minecraftServer = ((CraftServer) Bukkit.getServer()).getServer();
        ServerLevel serverWorld = ((CraftWorld) world).getHandle();
        ServerPlayer serverPlayer = new ServerPlayer(minecraftServer, serverWorld, gameProfile, ClientInformation.createDefault());

        SynchedEntityData synchedEntityData = serverPlayer.getEntityData();
        synchedEntityData.set(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE), (byte) 127);

        if (Bukkit.getPlayer("a") == null) {
            Bukkit.getLogger().log(Level.SEVERE, "Player a is null");
        }

        world.createExplosion(Bukkit.getPlayer("a"), location, 4f, false, true);

        float damage = 13.5f;
        for (Entity entity : world.getEntities()) {
            LivingEntity livingEntity;

            if (entity instanceof LivingEntity) {
                livingEntity = (LivingEntity) entity;

                double distance = livingEntity.getLocation().distance(location);

                if (distance > 9) continue;

                double playerDamage = (1 - (distance / 9)) * damage;
                double newHealth = livingEntity.getHealth() - playerDamage;
                if (newHealth < 0) newHealth = 0.5;

                livingEntity.setHealth(newHealth);
                livingEntity.damage(0.001, cause);
            }
        }

        final int radius = 5;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Location blockLocation = location.clone().add(x, y, z);
                    if (blockLocation.distance(location) > radius)
                        continue;

                    Material block = world.getBlockAt(blockLocation).getType();

                    if (block == Material.AIR || block == Material.BEDROCK)
                        continue;

                    blockLocation.getBlock().setType(new Random().nextBoolean() ? Material.SOUL_SAND : Material.SOUL_SOIL);
                }
            }
        }
    }

    @EventHandler
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Entity entity = event.getDamager();
        boolean explosion = event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION ||
                event.getCause() == EntityDamageEvent.DamageCause.BLOCK_EXPLOSION;
        event.getEntity().sendMessage(entity.name());

        if (entity instanceof Player && explosion) {
            event.setCancelled(true);
        }
    }
}
