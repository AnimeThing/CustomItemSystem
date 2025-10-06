package animething.customitemsystem.EmpericalSeasonSeven.TridentOfPowerCode.AbilityCode;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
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
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;
import java.util.UUID;
import java.util.logging.Level;

public class TOPSlamAbility extends Ability {

    private final Main _main;

    public TOPSlamAbility(Main _main) {
        super(
                "Trident Slam",
                AbilityType.ShiftJump,
                true,
                true,
                "Propels the user into the air, and makes them slowly glide down. When the player makes contact with the ground, the area they landed will explode. The Ability will be canceled if the player enters water or throws their trident.",
                true
        );

        this._main = _main;
    }

    @Override
    public boolean ShiftJumpAbility(PlayerJumpEvent event) {

        Player player = event.getPlayer();

        if (!TOPToggleMode.mode.get(player.getUniqueId()))
            return false;

        double launchForce = 20;
        Vector launchDirection = new Vector(player.getVelocity().getX(), launchForce, player.getVelocity().getZ());

        Location location = player.getLocation();
        double lightningSpawnRadius = 6.0;

        new BukkitRunnable() {

        @Override
            public void run() {
                for (int i = 0; i < 5; i++) {
                    double offsetX = (Math.random() * (lightningSpawnRadius * 2)) - lightningSpawnRadius;
                    double offsetZ = (Math.random() * (lightningSpawnRadius * 2)) - lightningSpawnRadius;
                    Location strikeLocation = location.clone().add(offsetX, 0, offsetZ);
                    player.getWorld().strikeLightning(strikeLocation);
                }
        }
        }.runTaskLater(_main, 15L);

        new BukkitRunnable() {
            @Override
            public void run() {
                player.setVelocity(new Vector(player.getVelocity().getX(), 2.5, player.getVelocity().getZ()));
            }
        }.runTaskLater(_main, 1L);

        new BukkitRunnable() {
            @Override
            public void run() {
                new BukkitRunnable() {
                    @Override
                    public void run() {
                        if (!player.isOnline() || player.isOnGround()) {
                            player.setGliding(false);

                            GameProfile gameProfile = new GameProfile(UUID.randomUUID(), "a");

                            MinecraftServer minecraftServer = ((CraftServer) Bukkit.getServer()).getServer();
                            ServerLevel serverWorld = ((CraftWorld) player.getWorld()).getHandle();
                            ServerPlayer serverPlayer = new ServerPlayer(minecraftServer, serverWorld, gameProfile, ClientInformation.createDefault());

                            SynchedEntityData synchedEntityData = serverPlayer.getEntityData();
                            synchedEntityData.set(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE), (byte) 127);

                            if (Bukkit.getPlayer("a") == null) {
                                Bukkit.getLogger().log(Level.SEVERE, "Player a is null");
                            }

                            player.getWorld().createExplosion(Bukkit.getPlayer("a"), player.getLocation(), 4f, false, true);

                            float damage = 9.5f;
                            for (Entity entity : player.getWorld().getEntities()) {
                                LivingEntity livingEntity;

                                if (entity instanceof LivingEntity) {
                                    livingEntity = (LivingEntity) entity;

                                    if (livingEntity.getUniqueId().equals(player.getUniqueId())) continue;

                                    double distance = livingEntity.getLocation().distance(player.getLocation());

                                    if (distance > 6) continue;

                                    double playerDamage = (1 - (distance / 6)) * damage;
                                    double newHealth = livingEntity.getHealth() - playerDamage;
                                    if (newHealth < 0) newHealth = 0.5;

                                    livingEntity.setHealth(newHealth);
                                    livingEntity.damage(0.001, player);
                                }
                            }

                            this.cancel();
                        } else {
                            player.setGliding(true);
                        }

                        if (!TOPToggleMode.mode.get(player.getUniqueId())) {
                            player.setGliding(false);
                            this.cancel();
                        }
                    }
                }.runTaskTimer(_main, 0L, 1L);

                cancel();
            }
        }.runTaskLater(_main, 10L);

        return true;
    }

}

/*

 */