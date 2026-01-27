package animething.customitemsystem.EmpericalSeasonSeven.JungleMechete.AbilityCode;

import animething.customitemsystem.BaseCustomItemCode.Ability;
import animething.customitemsystem.BaseCustomItemCode.AbilityType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

public class JungleMachetePassive extends Ability {
    private static final Map<UUID, Location> lastLocations = new HashMap<>();
    private static final Map<UUID, Boolean> hasHitPerson = new HashMap<>();

    public JungleMachetePassive() {
        super(
                "Entangle",
                AbilityType.Passive,
                false,
                false,
                "After dashing, deal damage to anything near you as you speed past",
                true
        );
    }

    @Override
    public boolean Passive(Player player) {
        UUID uuid = player.getUniqueId();
        double playerSpeed = JungleMacheteTrackSpeed.speed.getOrDefault(uuid, 0.0);
        boolean hasHit = hasHitPerson.getOrDefault(uuid, false);

        if (playerSpeed > 25) {
            if (!hasHit && DashAbility.hasDashed.getOrDefault(uuid, false)) {
                for (Entity entity : player.getNearbyEntities(5, 5, 5)) {
                    if (entity instanceof LivingEntity livingEntity && !entity.equals(player)) {
                        livingEntity.damage(20, player); // attribute damage source to player
                        hasHit = true;
                        player.getWorld().playSound(player.getLocation(), "entity.player.attack.crit", 1f, 1f);
                        CreateAmbientAroundEntity(livingEntity, Color.fromRGB(70, 143, 60), 50);
                        CreateAmbientAroundEntity(livingEntity, Color.fromRGB(141, 235, 148), 50);
                    }
                }
            }
        } else {
            hasHit = false; // reset when slowing down
        }

        hasHitPerson.put(uuid, hasHit);
        return true;
    }

    public void CreateAmbientAroundEntity(LivingEntity entity, Color colorHex, int particleCount){
        Location location = entity.getLocation();
        Random random = new Random();

        Particle.DustOptions dustOptions;

        double minMaxOffsetX = 1.25;
        double minMaxOffsetY = 1.25;
        double minMaxOffsetZ = 1.25;

        for (int i = 0; i < particleCount; i++) {
            dustOptions = new Particle.DustOptions(colorHex, 1.0f);

            double offsetX = random.nextDouble(-minMaxOffsetX, minMaxOffsetX);
            double offsetY = random.nextDouble(-minMaxOffsetY, minMaxOffsetY);
            double offsetZ = random.nextDouble(-minMaxOffsetZ, minMaxOffsetZ);

            Location particleLocation = location.clone().add(offsetX, .9 + offsetY, offsetZ);

            assert location.getWorld() != null;
            entity.getLocation().getWorld().spawnParticle(Particle.DUST, particleLocation, 1, 0, 0, 0, 0, dustOptions);
        }
    }
}
