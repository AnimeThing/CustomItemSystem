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
        Location startLocation = player.getLocation().clone(); // Record starting position

        double lightningSpawnRadius = 6.0;

        // ⚡ Lightning after delay
        new BukkitRunnable() {
            @Override
            public void run() {
                for (int i = 0; i < 5; i++) {
                    double offsetX = (Math.random() * (lightningSpawnRadius * 2)) - lightningSpawnRadius;
                    double offsetZ = (Math.random() * (lightningSpawnRadius * 2)) - lightningSpawnRadius;
                    Location strikeLocation = startLocation.clone().add(offsetX, 0, offsetZ);
                    player.getWorld().strikeLightning(strikeLocation);
                }
            }
        }.runTaskLater(_main, 15L);

        // 🌀 Initial upward launch
        new BukkitRunnable() {
            @Override
            public void run() {
                player.setVelocity(new Vector(player.getVelocity().getX(), 2.5, player.getVelocity().getZ()));
            }
        }.runTaskLater(_main, 1L);

        // 🌪 Begin slam logic after small delay
        new BukkitRunnable() {
            @Override
            public void run() {

                player.setInvulnerable(true); // 🛡 Make player immortal

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        // Cancel conditions
                        if (!player.isOnline()
                                || player.isOnGround()
                                || !TOPToggleMode.mode.get(player.getUniqueId())) {

                            endSlam(player);
                            this.cancel();
                            return;
                        }

                        // Distance check (20 blocks from start)
                        double dx = player.getLocation().getX() - startLocation.getX();
                        double dz = player.getLocation().getZ() - startLocation.getZ();
                        if (Math.abs(dx) > 50 || Math.abs(dz) > 50) {
                            player.sendMessage("§cSlam canceled — you moved too far!");
                            endSlam(player);
                            this.cancel();
                            return;
                        }

                        player.setGliding(true); // Keep gliding

                    }
                }.runTaskTimer(_main, 0L, 1L);

                cancel();
            }
        }.runTaskLater(_main, 10L);

        return true;
    }

    /**
     * Ends the slam safely — removes immortality, triggers explosion & damage.
     */
    private void endSlam(Player player) {
        player.setInvulnerable(false);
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

        // 💥 Explosion
        player.getWorld().createExplosion(Bukkit.getPlayer("a"), player.getLocation(), 4f, false, true);

        // ⚔️ Damage nearby entities
        float damage = 15.5f;
        for (Entity entity : player.getWorld().getEntities()) {
            if (!(entity instanceof LivingEntity livingEntity)) continue;
            if (livingEntity.getUniqueId().equals(player.getUniqueId())) continue;

            double distance = livingEntity.getLocation().distance(player.getLocation());
            if (distance > 9) continue;

            double playerDamage = (1 - (distance / 9)) * damage;
            double newHealth = Math.max(0, livingEntity.getHealth() - playerDamage);

            livingEntity.setHealth(newHealth);
            livingEntity.damage(0.001, player);
        }
    }

}