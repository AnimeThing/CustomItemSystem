package animething.customitemsystem.EmpericalSeasonSeven.LifeStealBladeCode.AbilityCode;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.joml.Math;
import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import animething.customitemsystem.Main;

import java.util.Collection;
import java.util.Random;

public class LifeStealAreaOfEffectAbility extends Ability {
    private final Main main;

    public LifeStealAreaOfEffectAbility(Main _main) {
        super(
                "Life Steal AOE Effect",
                AbilityType.ShiftLeftClick,
                true,
                true,
                "For 5 seconds, steal a heart from each surrounding player.",
                true
        );

        this.main = _main;
    }

    @Override
    public boolean ShiftClickAbility(PlayerInteractEvent event) {

        Location location = event.getPlayer().getLocation().add(0, 0.2, 0);
        Player user = event.getPlayer();

        new BukkitRunnable() {
            int tick = 0;
            @Override
            public void run() {
                if (tick >= 5 * 20) {
                    this.cancel();
                    return;
                }

                if (tick % 5 == 0) {
                    SpawnParticleCircleShape(location, Color.RED, Color.BLACK, 5, .2);
                }

                tick++;
            }
        }.runTaskTimer(main, 0L, 1L);

        new BukkitRunnable() {

            int seconds = 0;

            @Override
            public void run() {
                if (seconds >= 5) {
                    this.cancel();
                    return;
                }

                Collection<Entity> entities = location.getNearbyEntities(5, 5, 5);

                for (Entity entity : entities) {
                    if (entity instanceof Player player) {
                        if (user == player) continue;
                        double victimHealth = player.getHealth();
                        victimHealth -= 2f;
                        if (victimHealth <= 0) {
                            player.damage(1000, user);
                        } else {
                            player.setHealth(victimHealth);
                            player.damage(0.01f, user);
                            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 25, 0));
                        }

                        SpawnParticleCircleShape(player.getLocation().add(new Vector(0, 0.2, 0)), Color.RED, Color.BLACK, 1.5, .2);

                        double userHealth = user.getHealth();
                        userHealth += 2;
                        if (userHealth > 20) userHealth = 20;
                        user.setHealth(userHealth);
                    }
                }

                user.playSound(user, Sound.ENTITY_WITHER_HURT, 1, 1);

                seconds++;
            }
        }.runTaskTimer(main, 0L, 20L);

        return true;
    }

    private void SpawnParticleCircleShape(Location location, Color color1, Color color2, double radius, double density) {
        Particle.DustOptions dustOptions;

        for (double angle = 0; angle < 2 * Math.PI; angle += density) {

            if (new Random().nextBoolean()){
                dustOptions = new Particle.DustOptions(color1, 1.0f);
            } else {
                dustOptions = new Particle.DustOptions(color2, 1.0f);
            }

            double x = radius * Math.cos(angle);
            double z = radius * Math.sin(angle);

            Location particleLocation = location.clone().add(x, 0, z);

            assert location.getWorld() != null;
            location.getWorld().spawnParticle(Particle.DUST, particleLocation, 1, 0, 0, 0, 0, dustOptions);
        }
    }
}
